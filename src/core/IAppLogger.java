package core;

import model.ErrorLog;

/**
 * Uygulama hatalarını kaydeder. Uygulaması altyapı katmanındadır (Infrastructure.AppLogger);
 * core ve view yalnızca bu arayüzü bilir. Yeni bir hata türü için aşağıya bir durum kodu eklemek yeterlidir.
 */
public interface IAppLogger {

    //ERRORS

    //Window Capture Errors
    /** Oyun penceresi bulunamadı, öne getirilemedi ya da ekran yakalanamadı */
    int CAPTURE_ERROR = 1;

    /**
     * Hatayı kaydeder.
     *
     * @param title  hatanın kısa adı
     * @param detail ayrıntı (ör. istisna mesajı); boş olabilir
     * @param status hata durum kodu (bu arayüzdeki sabitlerden)
     * @return oluşturulan kayıt
     */
    ErrorLog error(String title, String detail, int status);
}
