package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;

public class CollectingState implements BeaconState {
    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        beacon.move(timeStep, board);
        if (nextElapsed - beacon.getLastMeasureTime() >= beacon.getMeasureInterval()) {
            beacon.collectMeasures(nextElapsed);
            beacon.setLastMeasureTime(nextElapsed);
        }
    }
}
