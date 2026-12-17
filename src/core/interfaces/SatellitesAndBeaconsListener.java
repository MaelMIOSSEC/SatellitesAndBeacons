package core.interfaces;

import core.eventHandler.AbstractEvent;
import core.events.DataTransferredEvent;
import core.events.PositionInvalidEvent;
import core.events.SimulationResetEvent;
import core.events.SimulationSteppedEvent;

/**
 * Listener interface receiving domain and simulation lifecycle notifications via {@link AbstractEvent}.
 */
public interface SatellitesAndBeaconsListener {
    /**
     * Invoked when a beacon transitions to a new lifecycle state.
     *
     * @param e the state change event
     */
    default void stateChanged(AbstractEvent e) {
    }

    /**
     * Invoked when one or more measures are transferred from a beacon to a satellite.
     *
     * @param e the data transfer event
     */
    default void dataTransferred(DataTransferredEvent e) {
    }

    /**
     * Invoked after the simulation advances by one time step.
     *
     * @param e the simulation step event
     */
    default void simulationStepped(SimulationSteppedEvent e) {
    }

    /**
     * Invoked when the simulation is reset to its initial state.
     *
     * @param e the simulation reset event
     */
    default void simulationReset(SimulationResetEvent e) {
    }

    /**
     * Invoked when an entity reaches an invalid position during a simulation step.
     *
     * @param e the invalid position event
     */
    default void positionInvalid(PositionInvalidEvent e) {
    }
}
