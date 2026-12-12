package model;

/**
 * Kontrolün durma nedeni. Adı REST API'ye gönderilir ({@code reason}), metni log satırına yazılır.
 * Yeni bir neden için buraya bir satır eklemek yeterlidir; API'nin de o adı tanıması gerekir.
 */
public enum StopReason {

    STOP_BUTTON("Stop'a basıldı"),
    RELOAD_BUTTON("Reload'a basıldı"),
    PANEL_CLOSED("envanter kapalı"),
    GENIE_NOT_ACTIVE("Genie çalışmıyor"),
    ERROR("hata");

    private final String text;

    StopReason(String text) {
        this.text = text;
    }

    /** Log satırında ve gönderim tablosunda görünen metin */
    public String getText() {
        return text;
    }
}
