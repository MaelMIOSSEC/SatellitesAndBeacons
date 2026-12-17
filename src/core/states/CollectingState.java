package core.states;

import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;
import core.events.AscendingStateChangedEvent;

/**
 * Operational state in which a {@link Beacon} moves according to its configured strategy
 * and periodically collects measurements from its sensors until its memory is full.
 */
public class CollectingState implements BeaconState {
    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        beacon.move(timeStep, board);
        if (nextElapsed - beacon.getLastMeasureTime() >= beacon.getMeasureInterval()) {
            beacon.collectMeasures(nextElapsed);
            beacon.setLastMeasureTime(nextElapsed);
            if (beacon.getState() instanceof AscendingState) {
                board.getEventHandler().send(new AscendingStateChangedEvent(beacon));
            }
        }
    }
}
