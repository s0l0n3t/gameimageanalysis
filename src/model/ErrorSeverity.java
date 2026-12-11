package model;

/**
 * Bir hata türünün ciddiyeti; log kaydının seviyesini belirler.
 * Log kütüphanesinden bağımsızdır, altyapı katmanı bunu kendi seviyesine çevirir.
 */
public enum ErrorSeverity {

    /** Kullanıcının düzeltebileceği, beklenen durum (oyun kapalı, envanter kapalı vb.); WARN olarak loglanır */
    WARNING,

    /** Kurulum ya da uygulama hatası; ERROR olarak loglanır */
    ERROR
}
