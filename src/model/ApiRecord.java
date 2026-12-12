package model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST API'ye gönderilen tek kayıt: tabloda görünen özet (tür, zaman, karakter, kod, ayrıntı),
 * gönderilen verinin alanları ({@link #getFields()}) ve gönderim sonucu.
 * Alanlar her türde aynıdır: {@code type}, {@code occurredAt}, {@code character} ve türe özgü {@code payload};
 * API tanımadığı alanı kabul etmez.
 * Kayıtlar türlerine göre üretici metotlarla oluşturulur; gönderim sonucu gönderen tarafından yazılır.
 */
@Getter
public class ApiRecord {

    /** Gönderilen verideki zaman biçimi: ISO-8601, saat dilimiyle ("2026-12-12T18:30:00+03:00") */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
    /** Hata ayrıntısının gönderilen en uzun hali; uzun ayrıntı Telegram mesajına sığmaz */
    private static final int MAX_DETAIL = 1500;

    /** Kaydın tekil anahtarı; yeniden denemelerde aynı kalır, böylece sunucu kaydı iki kez iletmez */
    private final String idempotencyKey = UUID.randomUUID().toString();
    private final ApiCategory category;
    private final LocalDateTime time;
    /** Kaydın ait olduğu karakter; nick okunmadan önce null */
    private final String character;
    /** Hata kodu ({@link ErrorType}); hata kaydı değilse null */
    private final Integer code;
    /** Tabloda görünen kısa açıklama */
    private final String detail;
    /** Gönderilen verinin alanları, gönderim sırasıyla */
    private final Map<String, Object> fields = new LinkedHashMap<>();
    /** Gönderilen veri, gönderildiği biçimde (ör. JSON); gönderen tarafından yazılır */
    private volatile String payload;
    private volatile SendStatus status = SendStatus.PENDING;
    /** Gönderim sonucunun açıklaması (ör. "HTTP 201", bağlantı hatası); henüz gönderilmediyse null */
    private volatile String response;

    /**
     * @param type    API'deki mesaj türü
     * @param payload mesaj türüne özgü alanlar, gönderim sırasıyla
     */
    private ApiRecord(ApiCategory category, LocalDateTime time, String character, Integer code, String detail,
                      String type, Map<String, Object> payload) {
        this.category = category;
        this.time = time;
        this.character = character;
        this.code = code;
        this.detail = detail;
        fields.put("type", type);
        fields.put("occurredAt", time.atZone(ZoneId.systemDefault()).format(TIME_FORMAT));
        fields.put("character", character);
        fields.put("payload", payload);
    }

    /** Kontrol başladı */
    public static ApiRecord started(String character, int intervalSeconds) {
        return new ApiRecord(ApiCategory.INFO, LocalDateTime.now(), character, null,
                "Kontrol başladı (her " + intervalSeconds + " saniyede bir)",
                "service_started", Map.of("intervalSeconds", intervalSeconds));
    }

    /** Kontrol durdu */
    public static ApiRecord stopped(String character, StopReason reason) {
        return new ApiRecord(ApiCategory.INFO, LocalDateTime.now(), character, null,
                "Kontrol durdu: " + reason.getText(),
                "service_stopped", Map.of("reason", reason.name()));
    }

    /** Hata kaydı; türü ciddiyetine göre {@link ApiCategory#ERROR} ya da {@link ApiCategory#WARNING} olur */
    public static ApiRecord error(String character, ErrorType type, ErrorLog log) {
        // API boş ayrıntı kabul etmez; ayrıntı yoksa başlık yazılır
        String detail = log.getDetail() == null || log.getDetail().isBlank() ? log.getTitle() : log.getDetail();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("severity", type.getSeverity().name());
        payload.put("code", type.getCode());
        payload.put("title", log.getTitle());
        payload.put("detail", detail.length() > MAX_DETAIL ? detail.substring(0, MAX_DETAIL) : detail);
        ApiCategory category = type.getSeverity() == ErrorSeverity.WARNING ? ApiCategory.WARNING : ApiCategory.ERROR;
        return new ApiRecord(category, LocalDateTime.now(), character, type.getCode(),
                log.getTitle() + ": " + log.getDetail(), "alert", payload);
    }

    /**
     * Düşen eşya.
     *
     * @param inventoryTotal eşyanın drop'tan sonra envanterdeki toplamı
     */
    public static ApiRecord drop(String character, Drop drop, int inventoryTotal) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("item", drop.getType().name());
        payload.put("count", drop.getCount());
        payload.put("inventoryTotal", inventoryTotal);
        return new ApiRecord(ApiCategory.DROP, drop.getTime(), character, null,
                drop.getType().getDisplayName() + " +" + drop.getCount(), "drop", payload);
    }

    /**
     * Günün toplamı.
     *
     * @param drops eşya başına günün drop adedi
     * @param text  tabloda görünecek drop özeti ("1 MS 2 BUS")
     */
    public static ApiRecord daily(String character, LocalDate day, long coin,
                                  Map<InventoryObject.STATUS, Integer> drops, String text) {
        Map<String, Object> items = new LinkedHashMap<>();
        drops.forEach((item, count) -> items.put(item.name(), count));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("coin", coin);
        payload.put("drops", items);
        return new ApiRecord(ApiCategory.DAILY, LocalDateTime.now(), character, null,
                day + ": " + text + ", " + String.format("%,d", coin) + " coin", "daily_summary", payload);
    }

    /** Gönderilecek veriyi yazar; gönderim durumu buna göre Pending ya da Off olur */
    public void prepare(String payload, boolean willSend) {
        this.payload = payload;
        this.status = willSend ? SendStatus.PENDING : SendStatus.OFF;
    }

    /** Gönderim sonucunu yazar */
    public void finish(SendStatus status, String response) {
        this.status = status;
        this.response = response;
    }
}
