package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;
import core.movements.StationaryMovement;
import core.movements.VerticalMovement;

public class AscendingState implements BeaconState {
    @Override
    public void update(Beacon beacon, double timeStep) {
        if (beacon.atSurface()) {
            beacon.setMovementStrategy(new StationaryMovement());
            beacon.setState(new TransmittingState());
        } else {
            beacon.setMovementStrategy(new VerticalMovement());
        }
    }
}
