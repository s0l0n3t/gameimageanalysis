package core;

import model.ApiRecord;
import model.SendStatus;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Kayıtları REST API'ye gönderir ve son gönderilenleri tutar (gönderim tablosu için).
 * <p>
 * Kayıt yayınlanınca hemen listeye eklenir; gönderim tek bir arka plan thread'inde sırayla yapılır,
 * yayınlayan beklemez. Sunucu 2xx dönerse kayıt Sent, değilse ya da bağlantı kurulamazsa Failed olur;
 * gönderim kapalıysa (adres yok) Off kalır. Liste her değiştiğinde dinleyici çağrılır.
 * <p>
 * Gönderim hataları loglanmaz: log satırları da buradan gönderildiği için bu bir döngü yaratırdı;
 * sonuç tablodaki Status ve yanıt açıklamasında görünür.
 */
public class ApiPublisher {

    private final IApiClient client;
    /** Tutulan en fazla kayıt */
    private final int limit;
    /** Kayıtlar, en yenisi başta */
    private final Deque<ApiRecord> records = new ArrayDeque<>();
    /** Gönderimleri sırayla yapan arka plan thread'i; uygulamanın kapanmasını engellemez */
    private final ExecutorService sender = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "api-sender");
        thread.setDaemon(true);
        return thread;
    });
    /** Liste değişince çağrılır (herhangi bir thread'den) */
    private volatile Runnable listener = () -> { };

    /**
     * @param client kayıtları gönderen istemci
     * @param limit  tutulan en fazla kayıt; aşılınca en eskiler silinir
     */
    public ApiPublisher(IApiClient client, int limit) {
        this.client = client;
        this.limit = limit;
    }

    /** Kaydı listeye ekler ve gönderim açıksa gönderim sırasına koyar */
    public void publish(ApiRecord record) {
        boolean enabled = client.isEnabled();
        record.prepare(client.format(record.getFields()), enabled);
        synchronized (records) {
            records.addFirst(record);
            while (records.size() > limit) {
                records.removeLast();
            }
        }
        listener.run();
        if (enabled) {
            sender.execute(() -> send(record));
        }
    }

    /** Son kayıtlar, en yenisi başta */
    public List<ApiRecord> records() {
        synchronized (records) {
            return new ArrayList<>(records);
        }
    }

    /** Liste değişince (yeni kayıt, gönderim sonucu) çağrılacak dinleyici; arka plan thread'inden çağrılabilir */
    public void onChange(Runnable listener) {
        this.listener = listener;
    }

    private void send(ApiRecord record) {
        try {
            int code = client.send(record.getPayload());
            record.finish(code / 100 == 2 ? SendStatus.SENT : SendStatus.FAILED, "HTTP " + code);
        } catch (Exception e) {
            record.finish(SendStatus.FAILED, String.valueOf(e.getMessage() != null ? e.getMessage() : e));
        }
        listener.run();
    }
}
