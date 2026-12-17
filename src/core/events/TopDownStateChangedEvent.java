package core.events;

import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Domain event emitted when a beacon transitions into its descending (top-down) state.
 */
public class TopDownStateChangedEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 4109936372774821519L;

    /**
     * Creates a top-down state change event.
     *
     * @param source beacon whose state changed
     */
    public TopDownStateChangedEvent(Object source) {
        super(source);
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.stateChanged(this);
        }
    }
}
