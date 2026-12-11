package Infrastructure;

import core.IAppLogger;
import model.ErrorLog;
import model.ErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/** {@link IAppLogger}'ın SLF4J ile çalışan uygulaması; her hata kaydı sırayla numaralanır */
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
        ErrorLog log = ErrorLog.builder().id(nextId.getAndIncrement())
                .title(type.getTitle())
                .detail(detail)
                .status(type.getCode())
                .build();
        logger.error("{}", log.toMap());
        return log;
    }
}
