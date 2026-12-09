package simulation.engine;

import core.exceptions.PositionInvalidException;

/**
 * Listener notified of lifecycle and state updates produced by {@link SimulationEngine}.
 */
public interface SimulationListener {

    /**
     * Called after the simulation advances by one time step.
     */
    default void onSimulationStepped() {
    }

    /**
     * Called when the simulation is reset to its initial state.
     */
    default void onSimulationReset() {
    }

    /**
     * Called when an entity reaches an invalid position during a step.
     *
     * @param exception the exception describing the boundary violation
     */
    default void onPositionInvalid(PositionInvalidException exception) {
    }
}
