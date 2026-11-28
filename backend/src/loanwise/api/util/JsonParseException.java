package loanwise.api.util;

/**
 * Thrown when incoming HTTP request JSON is malformed or has an unexpected root type.
 */
public class JsonParseException extends RuntimeException {
    public JsonParseException(String message) {
        super(message);
    }

    public JsonParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
