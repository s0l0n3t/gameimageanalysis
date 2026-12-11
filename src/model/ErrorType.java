package model;

/**
 * Uygulamada oluşabilen hata türleri; her biri log kaydında kendi kodu ve başlığıyla görünür.
 * Kodlar gruplara ayrılır: 1xx oyun penceresi / yakalama, 2xx kaynak dosyaları, 3xx oyun içi durum, 9xx beklenmeyen.
 * Yeni bir hata türü için ilgili gruba bir satır eklemek yeterlidir.
 */
public enum ErrorType {

    //Window Capture Errors
    /** Başlığı oyunun adıyla başlayan görünür pencere yok (oyun kapalı ya da başlık farklı) */
    GAME_WINDOW_NOT_FOUND(101, "Oyun penceresi bulunamadı"),
    /** Oyun simge durumundaydı ve açılamadı */
    GAME_WINDOW_NOT_RESTORED(102, "Oyun penceresi simge durumundan açılamadı"),
    /** Oyun yönetici olarak çalıştığı için bu uygulama pencereyi açamıyor */
    GAME_WINDOW_ACCESS_DENIED(103, "Oyun penceresine erişim reddedildi"),
    /** Oyun penceresi öne getirilemedi */
    GAME_WINDOW_NOT_FOCUSED(104, "Oyun penceresi öne getirilemedi"),
    /** Okunacak bölge oyun ekranına sığmıyor (çözünürlük beklenenden küçük) */
    REGION_OUT_OF_SCREEN(105, "Bölge oyun ekranına sığmıyor"),

    //Resource Errors
    /** resources altındaki bir görüntü bulunamadı */
    RESOURCE_NOT_FOUND(201, "Kaynak dosyası bulunamadı"),
    /** resources altındaki bir görüntü okunamadı */
    RESOURCE_UNREADABLE(202, "Kaynak dosyası okunamadı"),

    //Game State Errors
    /** Okunması gereken oyun paneli (ör. envanter) kapalı */
    PANEL_CLOSED(301, "Oyun paneli kapalı"),

    //Unexpected Errors
    /** Türü tanımlanmamış hata */
    UNEXPECTED(900, "Beklenmeyen hata");

    private final int code;
    private final String title;

    ErrorType(int code, String title) {
        this.code = code;
        this.title = title;
    }

    /** Log kaydındaki durum kodu */
    public int getCode() {
        return code;
    }

    /** Log kaydındaki kısa başlık */
    public String getTitle() {
        return title;
    }
}
