package core.events;

import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Domain event emitted when a beacon transitions into its ascending state.
 */
public class AscendingStateChangedEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 3109936372774821519L;

    /**
     * Creates an ascending state change event.
     *
     * @param source beacon whose state changed
     */
    public AscendingStateChangedEvent(Object source) {
        super(source);
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.stateChanged(this);
        }
    }
}
