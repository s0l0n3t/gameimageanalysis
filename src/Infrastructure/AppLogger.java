package Infrastructure;

import Exception.GameException;
import core.IAppLogger;
import model.ErrorLog;
import model.ErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/**
 * {@link IAppLogger}'ın SLF4J ile çalışan uygulaması; her hata kaydı sırayla numaralanır.
 * Log seviyesi hata türünün ciddiyetinden gelir: WARNING → WARN, ERROR → ERROR.
 */
public class AppLogger implements IAppLogger {

    //ERROR SPECIFYING
    private final Logger logger;
    /** Kayıt numarası; her hatada bir artar */
    private final AtomicLong nextId = new AtomicLong(1);

    /** @param source kaydın geldiği sınıf (log satırında bu adla görünür) */
    public AppLogger(Class<?> source) {
        this.logger = LoggerFactory.getLogger(source);
    }

    @Override
    public void info(String message) {
        logger.info(message);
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
        switch (type.getSeverity()) {
            case WARNING -> logger.warn("{}", log.toMap(), trace);
            case ERROR -> logger.error("{}", log.toMap(), trace);
        }
        return log;
    }
}
