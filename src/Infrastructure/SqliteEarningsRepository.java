package Infrastructure;

import Exception.GameException;
import config.DatabaseConfig;
import core.IEarningsRepository;
import model.ErrorType;
import model.InventoryObject;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * {@link IEarningsRepository}'nin SQLite uygulaması. Veriler tek dosyada tutulur ({@link DatabaseConfig#DATABASE_FILE}).
 * <p>
 * Tablolar ilk kullanımda oluşturulur:
 * <ul>
 *   <li>{@code daily_earnings}: gün, o günün ilk Start saati, kazanılan coin</li>
 *   <li>{@code daily_drops}: gün, eşya, düşen adet (yeni eşya izlenince tablo değişmez, satır eklenir)</li>
 * </ul>
 * Her yazım kısa ömürlü bir bağlantıyla yapılır; hata olursa {@link ErrorType#DATABASE_ERROR} fırlatılır.
 */
public class SqliteEarningsRepository implements IEarningsRepository {

    /** Kayıtlardaki saat biçimi: saniyeye kadar */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final String CREATE_EARNINGS = """
            CREATE TABLE IF NOT EXISTS daily_earnings (
                day         TEXT    PRIMARY KEY,
                first_start TEXT    NOT NULL,
                coin        INTEGER NOT NULL DEFAULT 0
            )""";
    private static final String CREATE_DROPS = """
            CREATE TABLE IF NOT EXISTS daily_drops (
                day   TEXT    NOT NULL REFERENCES daily_earnings(day),
                item  TEXT    NOT NULL,
                count INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY (day, item)
            )""";
    private static final String START_DAY =
            "INSERT OR IGNORE INTO daily_earnings (day, first_start) VALUES (?, ?)";
    private static final String ADD_COIN =
            "UPDATE daily_earnings SET coin = coin + ? WHERE day = ?";
    private static final String ADD_DROP = """
            INSERT INTO daily_drops (day, item, count) VALUES (?, ?, ?)
            ON CONFLICT (day, item) DO UPDATE SET count = count + excluded.count""";

    /** Tablolar bu çalıştırmada oluşturuldu mu */
    private boolean schemaReady;

    @Override
    public void startDay(LocalDateTime start) {
        execute(START_DAY, start.toLocalDate().toString(), start.format(TIME_FORMAT));
    }

    @Override
    public void addCoin(LocalDate day, long amount) {
        execute(ADD_COIN, amount, day.toString());
    }

    @Override
    public void addDrop(LocalDate day, InventoryObject.STATUS item, int count) {
        execute(ADD_DROP, day.toString(), item.name(), count);
    }

    /** Sorguyu verilen değerlerle çalıştırır; gerekirse önce dosyayı ve tabloları oluşturur */
    private void execute(String sql, Object... values) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new GameException(ErrorType.DATABASE_ERROR,
                    DatabaseConfig.DATABASE_FILE + " yazılamadı: " + e.getMessage(), e);
        }
    }

    /** Veritabanına bağlanır; ilk bağlantıda klasörü ve tabloları oluşturur */
    private synchronized Connection connect() throws SQLException, IOException {
        if (!schemaReady) {
            Files.createDirectories(DatabaseConfig.DATA_FOLDER);
        }
        Connection connection = DriverManager.getConnection(DatabaseConfig.JDBC_URL);
        if (!schemaReady) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(CREATE_EARNINGS);
                statement.executeUpdate(CREATE_DROPS);
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
            schemaReady = true;
        }
        return connection;
    }
}
