package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;

public class CollectingState implements BeaconState {
    @Override
    public void update(Beacon beacon, double timeStep) {
        beacon.collectMeasures(timeStep);
    }
}
