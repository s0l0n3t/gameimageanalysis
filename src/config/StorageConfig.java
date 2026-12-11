package config;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Kayıtların yeri tek yerde tutulur. Her karakterin verisi kendi klasöründedir:
 * <pre>
 * data/MALZEMECI/malzemeci.db                 veritabanı
 * data/MALZEMECI/logs/malzemeci.YYYY-MM-DD.log  günlük log dosyaları
 * </pre>
 * Klasör nickin kendisi, dosya adları nickin küçük harflisidir. Nick okunmadan önceki loglar
 * genel log klasörüne yazılır (resources/logback.xml).
 */
public final class StorageConfig {

    /** Tüm karakter klasörlerinin bulunduğu klasör (uygulamanın çalıştığı klasörde) */
    public static final Path DATA_FOLDER = Path.of("data");

    private StorageConfig() {
    }

    /** Karakterin klasörü: data/NICK */
    public static Path characterFolder(String nickname) {
        return DATA_FOLDER.resolve(nickname);
    }

    /** Karakterin veritabanı dosyası: data/NICK/nick.db */
    public static Path databaseFile(String nickname) {
        return characterFolder(nickname).resolve(fileName(nickname) + ".db");
    }

    /** Karakterin SQLite bağlantı adresi */
    public static String jdbcUrl(String nickname) {
        return "jdbc:sqlite:" + databaseFile(nickname);
    }

    /**
     * Karakterin log dosyalarının ortak adı: data/NICK/logs/nick (tarihi ve .log uzantısını logback ekler).
     * Logback ters bölüyü kaçış karakteri saydığı için klasörler / ile ayrılır.
     */
    public static String logFile(String nickname) {
        return characterFolder(nickname).resolve("logs").resolve(fileName(nickname)).toString().replace('\\', '/');
    }

    /** Dosya adı: nickin küçük harflisi (Türkçe ayardan bağımsız; I → ı olmaz) */
    private static String fileName(String nickname) {
        return nickname.toLowerCase(Locale.ROOT);
    }
}
