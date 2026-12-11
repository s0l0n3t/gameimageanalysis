package model;

/**
 * REST API'ye gönderilen kaydın türü; gönderim tablosunda ve gönderilen veride ({@code category}) görünür.
 * Yeni bir kayıt türü için buraya bir satır ve {@link ApiRecord}'a bir üretici metot eklemek yeterlidir.
 */
public enum ApiCategory {

    /** Düşen eşya (MS, BUS) */
    DROP("Drop"),
    /** ERROR ciddiyetindeki hata kaydı */
    ERROR("Error"),
    /** WARNING ciddiyetindeki hata kaydı (ör. envanter kapalı, Genie çalışmıyor) */
    WARNING("Warning"),
    /** Olağan log satırı (ör. kontrol başladı / durdu) */
    INFO("Info"),
    /** Günün toplamı: coin ve droplar */
    DAILY("Daily");

    private final String displayName;

    ApiCategory(String displayName) {
        this.displayName = displayName;
    }

    /** Tabloda görünen ad */
    public String getDisplayName() {
        return displayName;
    }
}
