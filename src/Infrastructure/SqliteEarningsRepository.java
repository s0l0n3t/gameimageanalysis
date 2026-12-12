package Infrastructure;

import Exception.GameException;
import config.StorageConfig;
import core.IEarningsRepository;
import model.DailyEarnings;
import model.Drop;
import model.ErrorType;
import model.InventoryObject;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * {@link IEarningsRepository}'nin SQLite uygulaması. Her karakterin verisi kendi dosyasındadır
 * ({@link StorageConfig#databaseFile}: data/NICK/nick.db); dosya ilk yazımda oluşturulur.
 * <p>
 * Tablolar her dosyada ilk kullanımda oluşturulur:
 * <ul>
 *   <li>{@code daily_earnings}: gün, o günün ilk Start saati, kazanılan coin</li>
 *   <li>{@code daily_drops}: gün, eşya, düşen adet (yeni eşya izlenince tablo değişmez, satır eklenir)</li>
 *   <li>{@code drop_events}: her drop tek tek, düştüğü anla (gün içi saatlik grafik için)</li>
 * </ul>
 * Her işlem kısa ömürlü bir bağlantıyla yapılır; hata olursa yazımda {@link ErrorType#DATABASE_ERROR},
 * okumada {@link ErrorType#DATABASE_READ_ERROR} fırlatılır.
 */
public class SqliteEarningsRepository implements IEarningsRepository {

    /** Kayıtlardaki saat biçimi: saniyeye kadar */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    /** Drop anının biçimi: tarih de yazılır, çünkü gece yarısını geçen döngünün dropu başladığı güne sayılır */
    private static final DateTimeFormatter EVENT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
    private static final String CREATE_EVENTS = """
            CREATE TABLE IF NOT EXISTS drop_events (
                day   TEXT    NOT NULL REFERENCES daily_earnings(day),
                time  TEXT    NOT NULL,
                item  TEXT    NOT NULL,
                count INTEGER NOT NULL
            )""";
    private static final String START_DAY =
            "INSERT OR IGNORE INTO daily_earnings (day, first_start) VALUES (?, ?)";
    private static final String ADD_COIN =
            "UPDATE daily_earnings SET coin = coin + ? WHERE day = ?";
    private static final String ADD_DROP = """
            INSERT INTO daily_drops (day, item, count) VALUES (?, ?, ?)
            ON CONFLICT (day, item) DO UPDATE SET count = count + excluded.count""";
    private static final String ADD_EVENT =
            "INSERT INTO drop_events (day, time, item, count) VALUES (?, ?, ?, ?)";
    private static final String FIND_DAY =
            "SELECT first_start, coin FROM daily_earnings WHERE day = ?";
    private static final String FIND_DROPS =
            "SELECT item, count FROM daily_drops WHERE day = ?";
    private static final String FIND_RANGE =
            "SELECT day, item, count FROM daily_drops WHERE day BETWEEN ? AND ?";
    private static final String FIND_EVENTS =
            "SELECT time, item, count FROM drop_events WHERE day = ? ORDER BY time";

    /** Bu çalıştırmada tabloları oluşturulmuş karakterler */
    private final Set<String> schemaReady = new HashSet<>();

    @Override
    public void startDay(String character, LocalDateTime start) {
        execute(character, START_DAY, start.toLocalDate().toString(), start.format(TIME_FORMAT));
    }

    @Override
    public void addCoin(String character, LocalDate day, long amount) {
        execute(character, ADD_COIN, amount, day.toString());
    }

    @Override
    public void addDrop(String character, LocalDate day, Drop drop) {
        execute(character, ADD_DROP, day.toString(), drop.getType().name(), drop.getCount());
        execute(character, ADD_EVENT, day.toString(), drop.getTime().format(EVENT_FORMAT),
                drop.getType().name(), drop.getCount());
    }

    @Override
    public DailyEarnings findDay(String character, LocalDate day) {
        try (Connection connection = connect(character);
             PreparedStatement findDay = connection.prepareStatement(FIND_DAY);
             PreparedStatement findDrops = connection.prepareStatement(FIND_DROPS);
             PreparedStatement findEvents = connection.prepareStatement(FIND_EVENTS)) {
            findDay.setString(1, day.toString());
            ResultSet earnings = findDay.executeQuery();
            if (!earnings.next()) {
                return null;
            }
            LocalDateTime firstStart = day.atTime(LocalTime.parse(earnings.getString("first_start"), TIME_FORMAT));
            long coin = earnings.getLong("coin");

            Map<InventoryObject.STATUS, Integer> drops = new EnumMap<>(InventoryObject.STATUS.class);
            findDrops.setString(1, day.toString());
            ResultSet rows = findDrops.executeQuery();
            while (rows.next()) {
                drops.put(InventoryObject.STATUS.valueOf(rows.getString("item")), rows.getInt("count"));
            }

            List<Drop> events = new ArrayList<>();
            findEvents.setString(1, day.toString());
            rows = findEvents.executeQuery();
            while (rows.next()) {
                events.add(new Drop(InventoryObject.STATUS.valueOf(rows.getString("item")), rows.getInt("count"),
                        LocalDateTime.parse(rows.getString("time"), EVENT_FORMAT)));
            }
            return new DailyEarnings(firstStart, coin, drops, events);
        } catch (SQLException | IOException e) {
            throw new GameException(ErrorType.DATABASE_READ_ERROR,
                    StorageConfig.databaseFile(character) + " could not be read: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<LocalDate, Map<InventoryObject.STATUS, Integer>> findDrops(String character, LocalDate from, LocalDate to) {
        try (Connection connection = connect(character);
             PreparedStatement findRange = connection.prepareStatement(FIND_RANGE)) {
            findRange.setString(1, from.toString());
            findRange.setString(2, to.toString());
            ResultSet rows = findRange.executeQuery();
            Map<LocalDate, Map<InventoryObject.STATUS, Integer>> days = new TreeMap<>();
            while (rows.next()) {
                days.computeIfAbsent(LocalDate.parse(rows.getString("day")),
                                day -> new EnumMap<>(InventoryObject.STATUS.class))
                        .put(InventoryObject.STATUS.valueOf(rows.getString("item")), rows.getInt("count"));
            }
            return days;
        } catch (SQLException | IOException e) {
            throw new GameException(ErrorType.DATABASE_READ_ERROR,
                    StorageConfig.databaseFile(character) + " could not be read: " + e.getMessage(), e);
        }
    }

    /** Sorguyu karakterin dosyasında verilen değerlerle çalıştırır; gerekirse önce dosyayı ve tabloları oluşturur */
    private void execute(String character, String sql, Object... values) {
        try (Connection connection = connect(character);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new GameException(ErrorType.DATABASE_ERROR,
                    StorageConfig.databaseFile(character) + " could not be written: " + e.getMessage(), e);
        }
    }

    /** Karakterin veritabanına bağlanır; ilk bağlantıda klasörünü ve tablolarını oluşturur */
    private synchronized Connection connect(String character) throws SQLException, IOException {
        boolean ready = schemaReady.contains(character);
        if (!ready) {
            Files.createDirectories(StorageConfig.characterFolder(character));
        }
        Connection connection = DriverManager.getConnection(StorageConfig.jdbcUrl(character));
        if (!ready) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(CREATE_EARNINGS);
                statement.executeUpdate(CREATE_DROPS);
                statement.executeUpdate(CREATE_EVENTS);
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
            schemaReady.add(character);
        }
        return connection;
    }
}
