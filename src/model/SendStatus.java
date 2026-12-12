package model;

/** Bir kaydın REST API'ye gönderim durumu; gönderim tablosunun Status sütununda görünür */
public enum SendStatus {

    /** Sırada ya da yeniden deneniyor */
    PENDING("Pending"),
    /** Gönderildi, sunucu 2xx döndü */
    SENT("Sent"),
    /** Gönderilemedi: sunucu kaydı reddetti ya da yeniden denemeler de sonuç vermedi */
    FAILED("Failed"),
    /** API kimliği ayarlanmadığı için gönderilmedi (config.ApiConfig); veri yine görüntülenebilir */
    OFF("Off");

    private final String displayName;

    SendStatus(String displayName) {
        this.displayName = displayName;
    }

    /** Tabloda görünen ad */
    public String getDisplayName() {
        return displayName;
    }
}
