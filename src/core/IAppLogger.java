package core;

import model.ErrorLog;
import model.ErrorType;

/**
 * Uygulamanın olaylarını ve hatalarını kaydeder. Uygulaması altyapı katmanındadır (Infrastructure.AppLogger);
 * core ve view yalnızca bu arayüzü bilir. Hata türleri {@link ErrorType}'ta tanımlıdır.
 */
public interface IAppLogger {

    /** Olağan bir olayı kaydeder (ör. kontrol başladı / durdu) */
    void info(String message);

    /**
     * Hatayı kaydeder.
     *
     * @param type   hatanın türü; kayıttaki kod ve başlık buradan gelir
     * @param detail ayrıntı (ör. istisna mesajı); boş olabilir
     * @return oluşturulan kayıt
     */
    ErrorLog error(ErrorType type, String detail);
}
