package core.events;

import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Domain event emitted when a beacon enters or updates its transmitting state.
 */
public class TransmittingStateChangedEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 2418936372774821519L;

    /**
     * Creates a transmitting state change event.
     *
     * @param source entity whose state changed
     */
    public TransmittingStateChangedEvent(Object source) {
        super(source);
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.stateChanged(this);
        }
    }
}
