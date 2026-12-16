package core.movements;

import core.common.Position;

/**
 * Vertical movement strategy translating an entity along the {@code Y} axis (depth)
 * at a constant speed while keeping its {@code X} coordinate unchanged.
 */
public class VerticalMovement implements MovementStrategy {

    /**
     * Creates a new vertical movement strategy.
     */
    public VerticalMovement() {
    }

    @Override
    public Position nextPosition(Position current, double timeStep, double speed) {
        return new Position(current.getX(), current.getY() + speed * timeStep);
    }
}
