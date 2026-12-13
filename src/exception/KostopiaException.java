package exception;

public class KostopiaException extends Exception {
    public KostopiaException(String message) {
        super(message);
    }

    public KostopiaException(String message, Throwable cause) {
        super(message, cause);
    }
}
