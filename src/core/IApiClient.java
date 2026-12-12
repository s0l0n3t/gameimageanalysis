package core;

import model.ApiResponse;

import java.util.Map;

/**
 * Kayıtları REST API'ye gönderen istemci. Uygulaması altyapı katmanındadır (Infrastructure.HttpApiClient);
 * core yalnızca bu arayüzü bilir.
 */
public interface IApiClient {

    /** Gönderim açık mı (istemci kimliği ve anahtarı ayarlanmış mı) */
    boolean isEnabled();

    /**
     * Sunucuyla iletişim kurulabiliyor mu. Gönderim kapalıysa false döner.
     * Bekleme içerdiği için arka planda çağrılmalıdır.
     */
    boolean isReachable();

    /** Kaydın alanlarını gönderileceği biçime (ör. JSON) çevirir; tabloda da bu metin gösterilir */
    String format(Map<String, Object> fields);

    /**
     * Veriyi gönderir; gerekirse önce oturum açar ya da yeniler. Bekleme içerdiği için arka planda,
     * aynı anda tek thread'den çağrılmalıdır.
     *
     * @param idempotencyKey kaydın tekil anahtarı; aynı kayıt yeniden gönderilirken değişmemelidir
     * @return sunucunun yanıtı
     * @throws Exception bağlantı kurulamazsa ya da zaman aşımında
     */
    ApiResponse send(String idempotencyKey, String payload) throws Exception;
}
