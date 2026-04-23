package academy.common.exceptions;

public class HttpCallException extends RuntimeException {
    public HttpCallException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpCallException(String message) {
        super(message);
    }
}
