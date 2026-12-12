package core;

import java.util.Map;

/**
 * Kayıtları REST API'ye gönderen istemci. Uygulaması altyapı katmanındadır (Infrastructure.HttpApiClient);
 * core yalnızca bu arayüzü bilir.
 */
public interface IApiClient {

    /** Gönderim açık mı (adres ayarlanmış mı) */
    boolean isEnabled();

    /**
     * Sunucuyla iletişim kurulabiliyor mu. Sunucunun verdiği her yanıt iletişim sayılır; gönderim kapalıysa false döner.
     * Bekleme içerdiği için arka planda çağrılmalıdır.
     */
    boolean isReachable();

    /** Kaydın alanlarını gönderileceği biçime (ör. JSON) çevirir; tabloda da bu metin gösterilir */
    String format(Map<String, Object> fields);

    /**
     * Veriyi gönderir. Bekleme içerdiği için arka planda çağrılmalıdır.
     *
     * @return sunucunun HTTP durum kodu
     * @throws Exception bağlantı kurulamazsa ya da zaman aşımında
     */
    int send(String payload) throws Exception;
}
