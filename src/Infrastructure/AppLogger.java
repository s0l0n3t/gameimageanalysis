package Infrastructure;

import core.IAppLogger;
import model.ErrorLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/** {@link IAppLogger}'ın SLF4J ile çalışan uygulaması; her hata kaydı sırayla numaralanır */
public class AppLogger implements IAppLogger {

    //ERROR SPECIFYING
    private final Logger logger;
    /** Kayıt numarası; her hatada bir artar */
    private final AtomicLong nextId = new AtomicLong(1);

    /** @param source hatanın kaydedildiği sınıf (log satırında bu adla görünür) */
    public AppLogger(Class<?> source) {
        this.logger = LoggerFactory.getLogger(source);
    }

    @Override
    public ErrorLog error(String title, String detail, int status) {
        ErrorLog log = ErrorLog.builder().id(nextId.getAndIncrement())
                .title(title)
                .detail(detail)
                .status(status)
                .build();
        logger.error("{}", log.toMap());
        return log;
    }
}
