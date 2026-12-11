package config;

import java.time.Duration;

/**
 * REST API ayarları. Adres boşken hiçbir şey gönderilmez; kayıtlar yine gönderim tablosunda "Off" olarak görünür.
 * Her kayıt bu adrese ayrı bir JSON POST isteğiyle gönderilir.
 */
public final class ApiConfig {

    /** Kayıtların gönderildiği adres (ör. "https://example.com/api/logs"); boşsa gönderim kapalı */
    public static final String URL = "";
    /** İsteğe "Authorization: Bearer ..." olarak eklenen anahtar; boşsa eklenmez */
    public static final String TOKEN = "";
    /** Bağlantı ve yanıt için en uzun bekleme */
    public static final Duration TIMEOUT = Duration.ofSeconds(5);
    /** Gönderim tablosunda tutulan en fazla kayıt (en eskiler silinir) */
    public static final int HISTORY_LIMIT = 500;

    private ApiConfig() {
    }
}
