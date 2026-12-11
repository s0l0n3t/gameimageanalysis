package model;

/** Bir kaydın REST API'ye gönderim durumu; gönderim tablosunun Status sütununda görünür */
public enum SendStatus {

    /** Sırada, henüz gönderilmedi */
    PENDING("Pending"),
    /** Gönderildi, sunucu 2xx döndü */
    SENT("Sent"),
    /** Gönderilemedi: bağlantı hatası ya da sunucu 2xx dışında bir kod döndü */
    FAILED("Failed"),
    /** API adresi ayarlanmadığı için gönderilmedi (config.ApiConfig); veri yine görüntülenebilir */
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
