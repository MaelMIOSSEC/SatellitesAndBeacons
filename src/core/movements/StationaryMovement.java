package core.movements;

import core.common.Position;

/**
 * Stationary movement strategy keeping an entity fixed at its current position.
 */
public class StationaryMovement implements MovementStrategy {

    @Override
    public Position nextPosition(Position current, double timeStep, double speed) {
        return current;
    }
}
