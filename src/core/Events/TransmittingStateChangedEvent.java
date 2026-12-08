package core.Events;

import core.Interfaces.SatellitesAndBeaconsListener;
import core.eventHandler.AbstractEvent;

import java.io.Serial;

public class TransmittingStateChangedEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 1209936372774821519L;

    public TransmittingStateChangedEvent(Object source) {
        super(source);
    }

    @Override
    public void sendTo(Object target) {
        ((SatellitesAndBeaconsListener) target).stateChanged(this);
    }
}
