package model;


import lombok.*;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Uygulamada oluşan bir hatanın kaydı. Zaman damgası oluşturulduğu anda verilir.
 * Builder yalnızca yapıcıdan üretilir: timestamp builder'dan verilmez.
 */
@Getter
@Setter
public class ErrorLog {
    /** Kayıtta zamanın yazılış biçimi: saniyeye kadar, milisaniye ve saat dilimi olmadan */
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ZonedDateTime timestamp;
    private long id;
    private String title;
    private int status;
    private String detail;

    @Builder
    public ErrorLog(long id, String title, int status, String detail) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.detail = detail;
        this.timestamp = ZonedDateTime.now();
    }

    /** Kaydı alan adı - değer olarak verir; boş (null) alanlar "null" yazılır (Map.of null kabul etmez) */
    public Map<String, String> toMap() {
        return Map.of(
                "timestamp", timestamp.format(TIMESTAMP_FORMAT),
                "id", String.valueOf(id),
                "status", String.valueOf(status),
                "title", String.valueOf(title),
                "detail", String.valueOf(detail)
        );
    }
}
