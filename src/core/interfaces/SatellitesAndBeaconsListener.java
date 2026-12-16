package core.interfaces;

import core.eventHandler.AbstractEvent;

/**
 * Listener interface receiving domain state change notifications via {@link AbstractEvent}.
 */
public interface SatellitesAndBeaconsListener {
    /**
     * Invoked when an entity state change event is dispatched.
     *
     * @param e the state change event
     */
    default void stateChanged(AbstractEvent e) {
    }
}
