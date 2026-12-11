package config;

import java.nio.file.Path;

/**
 * Veritabanı ayarları: dosyanın yeri ve bağlantı adresi tek yerde tutulur.
 * Dosya, uygulamanın çalıştığı klasörde {@code data/} altındadır (log dosyaları gibi).
 */
public final class DatabaseConfig {

    /** Veritabanı dosyasının bulunduğu klasör */
    public static final Path DATA_FOLDER = Path.of("data");
    /** Veritabanı dosyası */
    public static final Path DATABASE_FILE = DATA_FOLDER.resolve("gameimageanalysis.db");
    /** SQLite bağlantı adresi */
    public static final String JDBC_URL = "jdbc:sqlite:" + DATABASE_FILE;

    private DatabaseConfig() {
    }
}
