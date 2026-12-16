package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Base abstraction for any entity evolving on a {@link Board}, such as a {@link Beacon}
 * or a {@link Satellite}. Holds common spatial, movement, and stored measurement attributes.
 */
public abstract class BoardElement {
    private String label;
    private Position position;
    private MovementStrategy movementStrategy;
    private double speed;
    private List<Measure> measures;
    private int capacity;

    /**
     * Initializes a new board element.
     *
     * @param label            human-readable identifier of the entity
     * @param position         initial position on the board
     * @param movementStrategy strategy governing how the entity moves
     * @param speed            movement speed in board units per second
     */
    protected BoardElement(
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
        this.capacity = 100;
    }

    /**
     * Returns the identifier label of this element.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Updates the identifier label of this element.
     *
     * @param label new label
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Returns the current position of this element on the board.
     *
     * @return current position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Updates the current position of this element.
     *
     * @param position new position
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Returns the movement strategy currently assigned to this element.
     *
     * @return the movement strategy
     */
    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    /**
     * Assigns a new movement strategy to this element.
     *
     * @param movementStrategy new movement strategy
     */
    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    /**
     * Returns the signed speed of this element in units per second.
     *
     * @return current speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Updates the signed speed of this element.
     *
     * @param speed new speed in units per second
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Returns the list of measurements currently stored by this element.
     *
     * @return list of stored measures
     */
    public List<Measure> getMeasures() {
        return measures;
    }

    /**
     * Replaces the list of measurements stored by this element.
     *
     * @param measures new list of measures
     */
    public void setMeasures(List<Measure> measures) {
        this.measures = measures;
    }

    /**
     * Returns the maximum number of measurements the beacon can store before surfacing.
     *
     * @return memory capacity in number of measures
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Updates the memory capacity of the beacon.
     *
     * @param capacity maximum number of stored measures
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Checks whether the given position lies outside the valid bounds of the board.
     *
     * @param position position to validate
     * @param board    board defining the valid {@code [0, width[ x [0, height[} bounds
     * @return {@code true} if the position is out of bounds, {@code false} otherwise
     */
    public boolean isPositionInvalid(Position position, Board board) {
        return position.getX() < 0 || position.getX() >= board.getWidth() ||
                position.getY() < 0 || position.getY() >= board.getHeight();
    }

    /**
     * Advances the position of this element by one simulation step according to its
     * {@link MovementStrategy} and boundary rules.
     *
     * @param dt    time step in seconds
     * @param board the simulation board providing boundary limits
     */
    public abstract void move(double dt, Board board);
}