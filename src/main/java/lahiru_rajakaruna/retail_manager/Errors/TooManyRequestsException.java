package lahiru_rajakaruna.retail_manager.Errors;

public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(String message) {
        super(message);
    }

    public TooManyRequestsException(Throwable cause, String message) {
        super(message, cause);
    }
}
