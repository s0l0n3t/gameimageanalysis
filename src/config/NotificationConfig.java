package config;

/** Sağ alttaki bildirimin ayarları */
public final class NotificationConfig {

    /**
     * Uyarı bildiriminin ekranda kalma süresi (milisaniye). Kontrol aralığından kısa olmalıdır: ekran görüntüsü
     * alınırken açık kalan bildirim oyunun üstünü kapatıp okumayı bozabilir.
     */
    public static final int WARNING_DURATION_MS = 10_000;

    private NotificationConfig() {
    }
}
