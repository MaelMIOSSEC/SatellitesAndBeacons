package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;

public class CollectingState implements BeaconState {
    @Override
    public void update(Beacon beacon, double timeStep, Board board) {
        beacon.collectMeasures(timeStep);
    }
}
