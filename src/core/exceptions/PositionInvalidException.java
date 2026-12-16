package core.exceptions;

import java.io.Serial;

/**
 * Exception thrown when a position is invalid.
 */
public class PositionInvalidException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * Create a new PositionInvalidException with the specified detail message.
     *
     * @param message the detail message
     */
    public PositionInvalidException(String message) {
        super(message);
    }
}
