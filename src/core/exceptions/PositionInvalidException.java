package core.exceptions;

/**
 * Exception thrown when a position is invalid.
 */
public class PositionInvalidException extends RuntimeException {
    /**
     * Create a new PositionInvalidException with the specified detail message.
     *
     * @param message the detail message
     */
    public PositionInvalidException(String message) {
        super(message);
    }
}
