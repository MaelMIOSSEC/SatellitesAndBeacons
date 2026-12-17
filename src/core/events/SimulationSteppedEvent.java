package core.events;

import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Simulation lifecycle event emitted after each simulation time step completes.
 */
public class SimulationSteppedEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 6109936372774821519L;

    /** Total elapsed simulation time in seconds after this step. */
    private double elapsedSeconds;

    /**
     * Creates a simulation stepped event.
     *
     * @param source         simulation engine that stepped
     * @param elapsedSeconds total elapsed simulation time in seconds
     */
    public SimulationSteppedEvent(Object source, double elapsedSeconds) {
        super(source);
        this.elapsedSeconds = elapsedSeconds;
    }

    /**
     * Returns the total elapsed simulation time in seconds after this step.
     *
     * @return elapsed seconds
     */
    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    /**
     * Updates the elapsed simulation time associated with this event.
     *
     * @param elapsedSeconds elapsed seconds
     */
    public void setElapsedSeconds(double elapsedSeconds) {
        this.elapsedSeconds = elapsedSeconds;
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.simulationStepped(this);
        }
    }
}
