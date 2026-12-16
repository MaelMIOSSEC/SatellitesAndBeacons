package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

public class Satellite extends BoardElement {
    private boolean isAvailable;
    private final double communicationRange = 6.0;

    public Satellite(
            String label,
            Position position,
            MovementStrategy movementStrategy,
            double speed,
            boolean isAvailable
    ) {
        super(label, position, movementStrategy, speed);

        this.isAvailable = isAvailable;
    }

    public boolean getAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public double getCommunicationRange() {
        return communicationRange;
    }

    @Override
    public void move(double dt, Board board) {
        MovementStrategy movementStrategy = this.getMovementStrategy();
        if (movementStrategy == null) {
            throw new IllegalStateException("No specific movement strategy for this satellite.");
        }

        Position nextPosition = movementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board)) {
            double width = board.getWidth();
            double wrappedX = ((nextPosition.getX() % width) + width) % width;
            double clampedY = Math.max(0.0, Math.min(Math.nextDown((double) board.getHeight()), nextPosition.getY()));
            nextPosition = new Position(wrappedX, clampedY);
        }

        this.setPosition(nextPosition);
    }
}
