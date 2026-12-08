package core.Interfaces;

import core.eventHandler.AbstractEvent;

public interface SatellitesAndBeaconsListener {
    default void stateChanged(AbstractEvent e) {
    }
}
