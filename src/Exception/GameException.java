package Exception;

import lombok.Getter;
import model.ErrorType;

/**
 * Uygulamanın kendi hatası: türü ({@link ErrorType}) sayesinde log kaydına kendi kodu ve başlığıyla yazılır.
 * Mesajı kullanıcıya gösterilen ayrıntıdır.
 */
@Getter
public class GameException extends RuntimeException {

    private final ErrorType type;

    public GameException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }

    public GameException(ErrorType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }
}
