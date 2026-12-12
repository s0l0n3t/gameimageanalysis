package model;

/**
 * REST API'nin bir gönderime verdiği yanıt.
 *
 * @param status            HTTP durum kodu
 * @param code              hata kodu (ör. "VALIDATION_FAILED"); yoksa null
 * @param retryAfterSeconds sunucunun yeniden denemeden önce istediği bekleme; istemediyse 0
 */
public record ApiResponse(int status, String code, long retryAfterSeconds) {

    /** Kayıt iletildi mi (2xx) */
    public boolean isSuccess() {
        return status / 100 == 2;
    }

    /** Geçici hata mı: yoğunluk (429) ya da sunucu hatası (5xx); aynı kayıt yeniden denenebilir */
    public boolean isTemporary() {
        return status == 429 || status / 100 == 5;
    }

    /** Tabloda görünen açıklama: "HTTP 201", "HTTP 422 VALIDATION_FAILED" */
    public String describe() {
        return "HTTP " + status + (code == null ? "" : " " + code);
    }
}
