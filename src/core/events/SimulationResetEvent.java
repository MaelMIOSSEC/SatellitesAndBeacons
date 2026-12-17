package core.events;

import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Simulation lifecycle event emitted when the simulation is reset to its initial scenario.
 */
public class SimulationResetEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 7109936372774821519L;

    /**
     * Creates a simulation reset event.
     *
     * @param source simulation engine that was reset
     */
    public SimulationResetEvent(Object source) {
        super(source);
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.simulationReset(this);
        }
    }
}
