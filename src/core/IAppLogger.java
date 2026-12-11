package core;

import model.ErrorLog;
import model.ErrorType;

/**
 * Uygulamanın olaylarını ve hatalarını kaydeder. Uygulaması altyapı katmanındadır (Infrastructure.AppLogger);
 * core ve view yalnızca bu arayüzü bilir. Hata türleri {@link ErrorType}'ta tanımlıdır;
 * log seviyesi türün ciddiyetinden gelir (WARN / ERROR).
 */
public interface IAppLogger {

    /** Olağan bir olayı kaydeder (ör. kontrol başladı / durdu) */
    void info(String message);

    /**
     * İstisna fırlamadan fark edilen bir hatayı kaydeder (ör. envanter kapalı).
     *
     * @param type   hatanın türü; kayıttaki kod, başlık ve log seviyesi buradan gelir
     * @param detail ayrıntı; boş olabilir
     * @return oluşturulan kayıt
     */
    ErrorLog error(ErrorType type, String detail);

    /**
     * Yakalanan bir istisnayı kaydeder. Uygulamanın kendi hatası (Exception.GameException) kendi türüyle,
     * diğerleri {@link ErrorType#UNEXPECTED} olarak ve hata izleriyle (stack trace) loglanır.
     *
     * @param error yakalanan istisna
     * @return oluşturulan kayıt
     */
    ErrorLog error(Throwable error);
}
