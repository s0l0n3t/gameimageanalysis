package model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API'ye gönderilen tek kayıt: tabloda görünen özet (tür, zaman, karakter, kod, ayrıntı),
 * gönderilen verinin alanları ({@link #getFields()}) ve gönderim sonucu.
 * Kayıtlar türlerine göre üretici metotlarla oluşturulur; gönderim sonucu gönderen tarafından yazılır.
 */
@Getter
public class ApiRecord {

    /** Gönderilen verideki zaman biçimi */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
    /** Gönderim sonucunun açıklaması (ör. "HTTP 200", bağlantı hatası); henüz gönderilmediyse null */
    private volatile String response;

    private ApiRecord(ApiCategory category, LocalDateTime time, String character, Integer code, String detail) {
        this.category = category;
        this.time = time;
        this.character = character;
        this.code = code;
        this.detail = detail;
        fields.put("category", category.name());
        fields.put("time", time.format(TIME_FORMAT));
        fields.put("character", character);
    }

    /** Olağan log satırı */
    public static ApiRecord info(String character, String message) {
        ApiRecord record = new ApiRecord(ApiCategory.INFO, LocalDateTime.now(), character, null, message);
        record.fields.put("message", message);
        return record;
    }

    /** Hata kaydı; türü ciddiyetine göre {@link ApiCategory#ERROR} ya da {@link ApiCategory#WARNING} olur */
    public static ApiRecord error(String character, ErrorType type, ErrorLog log) {
        ApiCategory category = type.getSeverity() == ErrorSeverity.WARNING ? ApiCategory.WARNING : ApiCategory.ERROR;
        ApiRecord record = new ApiRecord(category, LocalDateTime.now(), character, type.getCode(),
                log.getTitle() + ": " + log.getDetail());
        record.fields.put("code", type.getCode());
        record.fields.put("title", log.getTitle());
        record.fields.put("detail", log.getDetail());
        return record;
    }

    /** Düşen eşya */
    public static ApiRecord drop(String character, Drop drop) {
        ApiRecord record = new ApiRecord(ApiCategory.DROP, drop.getTime(), character, null,
                drop.getType().getDisplayName() + " +" + drop.getCount());
        record.fields.put("item", drop.getType().name());
        record.fields.put("count", drop.getCount());
        return record;
    }

    /**
     * Günün toplamı.
     *
     * @param drops eşya başına günün drop adedi
     * @param text  tabloda görünecek drop özeti ("1 MS 2 BUS")
     */
    public static ApiRecord daily(String character, LocalDate day, long coin,
                                  Map<InventoryObject.STATUS, Integer> drops, String text) {
        ApiRecord record = new ApiRecord(ApiCategory.DAILY, LocalDateTime.now(), character, null,
                day + ": " + text + ", " + String.format("%,d", coin) + " coin");
        record.fields.put("coin", coin);
        Map<String, Object> items = new LinkedHashMap<>();
        drops.forEach((item, count) -> items.put(item.name(), count));
        record.fields.put("drops", items);
        return record;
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
