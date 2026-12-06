package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

public abstract class BoardElement {
    private String label;
    private Position position;
    private MovementStrategy movementStrategy;
    private double speed;

    public BoardElement(
            String label,
            Position position,
            MovementStrategy movementStrategy,
            double speed
    ) {
        this.label = label;
        this.position = position;
        this.movementStrategy = movementStrategy;
        this.speed = speed;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isPositionInvalid(Position position, Board board) {
        return position.getX() < 0 || position.getX() >= board.getWidth() ||
                position.getY() < 0 || position.getY() >= board.getHeight();
    }

    public void move(double dt, Board board) {
        MovementStrategy beaconMovementStrategy = this.getMovementStrategy();
        if (beaconMovementStrategy == null)
            throw new NullPointerException("No specific movement strategy for this tag.");

        Position nextPosition = beaconMovementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board) && (this instanceof Beacon)) {
            this.setSpeed(-this.getSpeed());
            nextPosition = beaconMovementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());
        } else if (this.isPositionInvalid(nextPosition, board) && (this instanceof Satellite)) {
            nextPosition = new Position(board.getWidth(), this.getPosition().getY());
        }

        this.setPosition(nextPosition);
    }
}