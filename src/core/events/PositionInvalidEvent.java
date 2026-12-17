package core.events;

import core.eventHandler.AbstractEvent;
import core.exceptions.PositionInvalidException;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Simulation event emitted when an entity triggers a {@link PositionInvalidException}.
 */
public class PositionInvalidEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 8109936372774821519L;

    /** Exception describing the invalid position violation. */
    private PositionInvalidException exception;

    /**
     * Creates an invalid position event.
     *
     * @param source    simulation engine where the violation occurred
     * @param exception boundary violation exception
     */
    public PositionInvalidEvent(Object source, PositionInvalidException exception) {
        super(source);
        this.exception = exception;
    }

    /**
     * Returns the exception describing the invalid position.
     *
     * @return boundary violation exception
     */
    public PositionInvalidException getException() {
        return exception;
    }

    /**
     * Updates the exception associated with this event.
     *
     * @param exception boundary violation exception
     */
    public void setException(PositionInvalidException exception) {
        this.exception = exception;
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.positionInvalid(this);
        }
    }
}
