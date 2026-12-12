package Infrastructure;

import Exception.GameException;
import config.StorageConfig;
import core.ApiPublisher;
import core.IAppLogger;
import model.ApiRecord;
import model.ErrorLog;
import model.ErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.concurrent.atomic.AtomicLong;

/**
 * {@link IAppLogger}'ın SLF4J ile çalışan uygulaması; her hata kaydı sırayla numaralanır.
 * Log seviyesi hata türünün ciddiyetinden gelir: WARNING → WARN, ERROR → ERROR.
 * <p>
 * Karakter belirlendikten sonra ({@link #useCharacter}) tüm loglar o karakterin log dosyasına yazılır
 * ({@link StorageConfig#logFile}); öncesinde genel log dosyasına. Dosya seçimi resources/logback.xml'dedir.
 * <p>
 * Yayıncı verilmişse ({@link #publishTo}) her log satırı ve hata kaydı REST API'ye de gönderilir.
 */
public class AppLogger implements IAppLogger {

    /** logback.xml'de log dosyasını seçen anahtar */
    private static final String LOG_FILE_KEY = "logFile";
    /** Logların yazıldığı karakterin log dosyası; karakter henüz belirlenmediyse null (genel dosya) */
    private static volatile String characterLogFile;
    /** Logların ait olduğu karakter; henüz belirlenmediyse null */
    private static volatile String character;
    /** Logların REST API'ye gönderildiği yayıncı; verilmediyse gönderilmez */
    private static volatile ApiPublisher publisher;

    //ERROR SPECIFYING
    private final Logger logger;
    /** Kayıt numarası; her hatada bir artar */
    private final AtomicLong nextId = new AtomicLong(1);

    /** @param source kaydın geldiği sınıf (log satırında bu adla görünür) */
    public AppLogger(Class<?> source) {
        this.logger = LoggerFactory.getLogger(source);
    }

    /** Log kütüphanesini ve ayarını (logback.xml) önceden yükler; yüklenmezse ilk kullanımda yüklenir */
    public static void prepare() {
        LoggerFactory.getILoggerFactory();
    }

    /** Bundan sonraki tüm loglar (her sınıftan) bu karakterin log dosyasına yazılır */
    public static void useCharacter(String nickname) {
        characterLogFile = StorageConfig.logFile(nickname);
        character = nickname;
    }

    /** Bundan sonraki tüm loglar (her sınıftan) bu yayıncıyla REST API'ye de gönderilir */
    public static void publishTo(ApiPublisher apiPublisher) {
        publisher = apiPublisher;
    }

    @Override
    public void info(String message) {
        try (MDC.MDCCloseable file = selectFile()) {
            logger.info(message);
        }
        publish(ApiRecord.info(character, message));
    }

    @Override
    public ErrorLog error(ErrorType type, String detail) {
        return log(type, detail, null);
    }

    @Override
    public ErrorLog error(Throwable error) {
        if (error instanceof GameException gameError) {
            // Altta yatan bir neden varsa (ör. dosya okuma hatası) onun izi de yazılır
            return log(gameError.getType(), gameError.getMessage(), gameError.getCause());
        }
        return log(ErrorType.UNEXPECTED, String.valueOf(error), error);
    }

    /**
     * Kaydı oluşturup türünün ciddiyetine göre seviyeyle yazar.
     *
     * @param trace hata izi yazılacak istisna; yoksa null
     */
    private ErrorLog log(ErrorType type, String detail, Throwable trace) {
        ErrorLog log = ErrorLog.builder().id(nextId.getAndIncrement())
                .title(type.getTitle())
                .detail(detail)
                .status(type.getCode())
                .build();
        try (MDC.MDCCloseable file = selectFile()) {
            switch (type.getSeverity()) {
                case WARNING -> logger.warn("{}", log.toMap(), trace);
                case ERROR -> logger.error("{}", log.toMap(), trace);
            }
        }
        publish(ApiRecord.error(character, type, log));
        return log;
    }

    /** Yayıncı verilmişse kaydı REST API'ye gönderir */
    private static void publish(ApiRecord record) {
        ApiPublisher target = publisher;
        if (target != null) {
            target.publish(record);
        }
    }

    /**
     * Logun yazılacağı dosyayı bu thread için seçer; kapatılınca seçim kalkar.
     * Karakter yoksa null döner ve log genel dosyaya gider.
     */
    private static MDC.MDCCloseable selectFile() {
        String file = characterLogFile;
        return file == null ? null : MDC.putCloseable(LOG_FILE_KEY, file);
    }
}
