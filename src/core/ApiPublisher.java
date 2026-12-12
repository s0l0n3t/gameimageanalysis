package core;

import model.ApiRecord;
import model.ApiResponse;
import model.SendStatus;

import java.time.Duration;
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
 * yayınlayan beklemez. Sunucu 2xx dönerse kayıt Sent olur. Geçici hatalarda (bağlantı, yoğunluk, sunucu hatası)
 * aynı kayıt aynı anahtarla beklemeli olarak yeniden denenir, denemeler bitince Failed olur; kaydı reddeden yanıtlarda
 * hemen Failed olur. Gönderim kapalıysa (kimlik yok) Off kalır. Liste her değiştiğinde dinleyici çağrılır.
 * <p>
 * Gönderim hataları loglanmaz: log satırları da buradan gönderildiği için bu bir döngü yaratırdı;
 * sonuç tablodaki Status ve yanıt açıklamasında görünür.
 */
public class ApiPublisher {

    private final IApiClient client;
    /** Tutulan en fazla kayıt */
    private final int limit;
    /** Yeniden denemelerden önceki beklemeler, sırayla */
    private final List<Duration> retryDelays;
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
     * @param client      kayıtları gönderen istemci
     * @param limit       tutulan en fazla kayıt; aşılınca en eskiler silinir
     * @param retryDelays geçici hatalarda yeniden denemeden önceki beklemeler, sırayla
     */
    public ApiPublisher(IApiClient client, int limit, List<Duration> retryDelays) {
        this.client = client;
        this.limit = limit;
        this.retryDelays = retryDelays;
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

    /** Kaydı gönderir; geçici hatalarda bekleyip yeniden dener. Bu sırada kayıt Pending kalır, sonrakiler sırasını bekler */
    private void send(ApiRecord record) {
        for (int attempt = 0; ; attempt++) {
            boolean retry;
            long waitSeconds = 0;
            String result;
            try {
                ApiResponse response = client.send(record.getIdempotencyKey(), record.getPayload());
                result = response.describe();
                if (response.isSuccess()) {
                    finish(record, SendStatus.SENT, result);
                    return;
                }
                retry = response.isTemporary();
                waitSeconds = response.retryAfterSeconds();
            } catch (Exception e) { // bağlantı kurulamadı ya da yanıt gelmedi
                result = String.valueOf(e.getMessage() != null ? e.getMessage() : e);
                retry = true;
            }
            if (!retry || attempt == retryDelays.size()
                    || !pause(waitSeconds > 0 ? Duration.ofSeconds(waitSeconds) : retryDelays.get(attempt))) {
                finish(record, SendStatus.FAILED, result);
                return;
            }
        }
    }

    private void finish(ApiRecord record, SendStatus status, String result) {
        record.finish(status, result);
        listener.run();
    }

    /** Bekler; beklerken thread durdurulursa false döner */
    private static boolean pause(Duration delay) {
        try {
            Thread.sleep(delay);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
