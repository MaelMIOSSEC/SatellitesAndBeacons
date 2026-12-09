package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

public class Satellite extends BoardElement {
    private Boolean isAvailable;
    private final double communicationRange = 6.0;

    public Satellite(
            String label,
            Position position,
            MovementStrategy movementStrategy,
            double speed,
            Boolean isAvailable
    ) {
        super(label, position, movementStrategy, speed);

        this.isAvailable = isAvailable;
    }

    public Boolean getAvailable() {
        return isAvailable;
    }

    public void setAvailable(Boolean available) {
        isAvailable = available;
    }

    public double getCommunicationRange() {
        return communicationRange;
    }

    @Override
    public void move(double dt, Board board) {
        MovementStrategy beaconMovementStrategy = this.getMovementStrategy();
        if (beaconMovementStrategy == null)
            throw new NullPointerException("No specific movement strategy for this tag.");

        Position nextPosition = beaconMovementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board)) {
            nextPosition = new Position(board.getWidth(), this.getPosition().getY());
        }

        this.setPosition(nextPosition);
    }
}
