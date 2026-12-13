package model;

/**
 * Uygulamada oluşabilen hata türleri; her biri log kaydında kendi kodu ve başlığıyla görünür.
 * Kodlar gruplara ayrılır: 1xx oyun penceresi / yakalama, 2xx kaynak dosyaları, 3xx oyun içi durum, 4xx veritabanı, 5xx klavye, 9xx beklenmeyen.
 * Her türün ciddiyeti ({@link ErrorSeverity}) log seviyesini belirler: beklenen durumlar WARN, hatalar ERROR.
 * Yeni bir hata türü için ilgili gruba bir satır eklemek yeterlidir.
 */
public enum ErrorType {

    //Window Capture Errors
    /** Başlığı oyunun adıyla başlayan görünür pencere yok (oyun kapalı ya da başlık farklı) */
    GAME_WINDOW_NOT_FOUND(101, "Oyun penceresi bulunamadı", ErrorSeverity.WARNING),
    /** Oyun simge durumundaydı ve açılamadı */
    GAME_WINDOW_NOT_RESTORED(102, "Oyun penceresi simge durumundan açılamadı", ErrorSeverity.WARNING),
    /** Oyun yönetici olarak çalıştığı için bu uygulama pencereyi açamıyor */
    GAME_WINDOW_ACCESS_DENIED(103, "Oyun penceresine erişim reddedildi", ErrorSeverity.ERROR),
    /** Oyun penceresi öne getirilemedi */
    GAME_WINDOW_NOT_FOCUSED(104, "Oyun penceresi öne getirilemedi", ErrorSeverity.WARNING),
    /** Okunacak bölge oyun ekranına sığmıyor (çözünürlük beklenenden küçük) */
    REGION_OUT_OF_SCREEN(105, "Bölge oyun ekranına sığmıyor", ErrorSeverity.ERROR),

    //Resource Errors
    /** resources altındaki bir görüntü bulunamadı */
    RESOURCE_NOT_FOUND(201, "Kaynak dosyası bulunamadı", ErrorSeverity.ERROR),
    /** resources altındaki bir görüntü okunamadı */
    RESOURCE_UNREADABLE(202, "Kaynak dosyası okunamadı", ErrorSeverity.ERROR),

    //Game State Errors
    /** Okunması gereken oyun paneli (ör. envanter) kapalı; okuma yapılamadığı için kritik hatadır */
    PANEL_CLOSED(301, "Oyun paneli kapalı", ErrorSeverity.ERROR),
    /** Genie çalışmıyor: durmuş ya da düğmesi ekranda bulunamadı (Knight Genie paneli kapalı / kapanmış); kritik hatadır */
    GENIE_NOT_ACTIVE(302, "Genie çalışmıyor", ErrorSeverity.ERROR),
    /** Envanterde sınırına inmiş eşya ya da boş slot var (sınırlar config.TroubleConfig'te) */
    INVENTORY_TROUBLE(303, "Envanterde sorun var", ErrorSeverity.WARNING),

    //Database Errors
    /** Veritabanı dosyasına yazılamadı (dosya kilitli, klasör oluşturulamadı vb.) */
    DATABASE_ERROR(401, "Veritabanına yazılamadı", ErrorSeverity.ERROR),
    /** Veritabanı dosyası okunamadı */
    DATABASE_READ_ERROR(402, "Veritabanı okunamadı", ErrorSeverity.ERROR),

    //Keyboard Errors
    /** Kısayol tuşu Windows'a kaydedilemedi (başka bir program ya da uygulamanın açık olan ikinci kopyası kullanıyor) */
    HOTKEY_UNAVAILABLE(501, "Kısayol tuşu dinlenemiyor", ErrorSeverity.WARNING),

    //Unexpected Errors
    /** Türü tanımlanmamış hata */
    UNEXPECTED(900, "Beklenmeyen hata", ErrorSeverity.ERROR);

    private final int code;
    private final String title;
    private final ErrorSeverity severity;

    ErrorType(int code, String title, ErrorSeverity severity) {
        this.code = code;
        this.title = title;
        this.severity = severity;
    }

    /** Log kaydındaki durum kodu */
    public int getCode() {
        return code;
    }

    /** Log kaydındaki kısa başlık */
    public String getTitle() {
        return title;
    }

    /** Log kaydının seviyesi (WARN / ERROR) */
    public ErrorSeverity getSeverity() {
        return severity;
    }
}
