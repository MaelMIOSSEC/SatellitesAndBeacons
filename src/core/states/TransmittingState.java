package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;

public class TransmittingState implements BeaconState {

    @Override
    public void update(Beacon beacon, double timeStep) {
        // No specific behavior for TransmittingState in this implementation
        beacon.rememberMovement();
        beacon.setCapacity(0);
    }
}
