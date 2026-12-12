package config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

/**
 * REST API ayarları. İstemci kimliği ve anahtarı koda yazılmaz; git'e girmeyen data/api.properties dosyasından okunur:
 * <pre>
 * CLIENT_ID=...
 * CLIENT_SECRET=...
 * </pre>
 * Dosya yoksa hiçbir şey gönderilmez; kayıtlar yine gönderim tablosunda "Off" olarak görünür.
 */
public final class ApiConfig {

    /** API'nin temel adresi; aşağıdaki yollar buna eklenir */
    public static final String URL = "https://api.halkarzbilgi.com";
    /** Bağlantı denetimi (HEAD) */
    public static final String HEALTH_PATH = "/health";
    /** Kimlik ve anahtarla oturum açma */
    public static final String TOKEN_PATH = "/auth/token";
    /** Süresi dolan oturumu yenileme */
    public static final String REFRESH_PATH = "/auth/refresh";
    /** Kayıtların gönderildiği yol */
    public static final String MESSAGES_PATH = "/v1/messages";

    /** Kayıt gönderirken yanıt için en uzun bekleme */
    public static final Duration TIMEOUT = Duration.ofSeconds(15);
    /** Bağlantı denetiminde en uzun bekleme; Start bu yanıtı beklediği için kısadır */
    public static final Duration HEALTH_TIMEOUT = Duration.ofSeconds(5);
    /** Geçici hatalarda yeniden denemeden önceki beklemeler; liste bitince kayıt Failed olur */
    public static final List<Duration> RETRY_DELAYS =
            List.of(Duration.ofSeconds(2), Duration.ofSeconds(5), Duration.ofSeconds(15));
    /** Gönderim tablosunda tutulan en fazla kayıt (en eskiler silinir) */
    public static final int HISTORY_LIMIT = 500;

    /** Kimlik ve anahtarın okunduğu dosya */
    private static final Path CREDENTIALS_FILE = StorageConfig.DATA_FOLDER.resolve("api.properties");
    /** İstemci kimliği ve anahtarı; dosya yoksa boş */
    public static final String CLIENT_ID;
    public static final String CLIENT_SECRET;

    static {
        Properties credentials = new Properties();
        try (Reader reader = Files.newBufferedReader(CREDENTIALS_FILE)) {
            credentials.load(reader);
        } catch (IOException e) {
            // Dosya yok ya da okunamıyor: kimlik boş kalır, gönderim kapalı olur
        }
        CLIENT_ID = credentials.getProperty("CLIENT_ID", "").strip();
        CLIENT_SECRET = credentials.getProperty("CLIENT_SECRET", "").strip();
    }

    private ApiConfig() {
    }
}
