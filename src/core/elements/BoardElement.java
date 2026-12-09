package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

import java.util.ArrayList;
import java.util.List;

public abstract class BoardElement {
    private String label;
    private Position position;
    private MovementStrategy movementStrategy;
    private double speed;
    private List<Measure> measures;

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
        this.measures = new ArrayList<>();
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

    public List<Measure> getMeasures() {
        return measures;
    }

    public void setMeasures(List<Measure> measures) {
        this.measures = measures;
    }

    public boolean isPositionInvalid(Position position, Board board) {
        return position.getX() < 0 || position.getX() >= board.getWidth() ||
                position.getY() < 0 || position.getY() >= board.getHeight();
    }

    public abstract void move(double dt, Board board);
}