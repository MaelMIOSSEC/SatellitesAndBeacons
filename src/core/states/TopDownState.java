package core.states;

import core.common.Position;
import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;
import core.events.CollectingStateChangedEvent;

/**
 * Operational state in which a {@link Beacon} descends vertically back to the depth memorized
 * prior to ascent, restores its collection movement strategy, and returns to {@link CollectingState}.
 */
public class TopDownState implements BeaconState {
    private static final double DESCENT_SPEED = 2.0;

    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        Position current = beacon.getPosition();
        Position lastPosition = beacon.getLastPosition();
        if (lastPosition == null) {
            beacon.restoreMovement();
            beacon.setState(new CollectingState());
            board.getEventHandler().send(new CollectingStateChangedEvent(beacon));
            return;
        }

        double targetY = lastPosition.getY();
        double nextY = Math.min(targetY, current.getY() + DESCENT_SPEED * timeStep);
        beacon.setPosition(new Position(current.getX(), nextY));

        if (nextY >= targetY) {
            beacon.restoreMovement();
            beacon.setState(new CollectingState());
            board.getEventHandler().send(new CollectingStateChangedEvent(beacon));
        }
    }
}
