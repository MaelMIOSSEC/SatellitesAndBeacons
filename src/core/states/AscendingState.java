package core.states;

import core.common.Position;
import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;
import core.events.TransmittingStateChangedEvent;

import static core.common.Utils.SEA_LEVEL;

/**
 * Operational state in which a full {@link Beacon} ascends vertically toward the ocean surface
 * ({@code SEA_LEVEL}) before transitioning to {@link TransmittingState}.
 */
public class AscendingState implements BeaconState {
    private static final double ASCENT_SPEED = 2.0;

    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        Position current = beacon.getPosition();
        double nextY = Math.max(SEA_LEVEL, current.getY() - ASCENT_SPEED * timeStep);
        beacon.setPosition(new Position(current.getX(), nextY));

        if (beacon.atSurface()) {
            beacon.setState(new TransmittingState());
            board.getEventHandler().send(new TransmittingStateChangedEvent(beacon));
        }
    }
}
