package lahiru_rajakaruna.retail_manager.Errors;

import org.springframework.security.core.AuthenticationException;

public class UnauthenticatedException extends AuthenticationException {
    public UnauthenticatedException(String message) {
        super(message);
    }

    public UnauthenticatedException(String message, Throwable cause) {
        super(message, cause);
    }
}
