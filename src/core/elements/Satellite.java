package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Orbiting satellite capable of receiving collected {@link Measure} data from surfaced
 * {@link Beacon} entities when available and within {@code communicationRange}.
 */
public class Satellite extends BoardElement {
    private static final AtomicInteger NEXT_SATELLITE_NUMBER = new AtomicInteger(6);

    private boolean isAvailable;
    private final double communicationRange = 6.0;

    /**
     * Creates a new satellite.
     *
     * @param label            satellite identifier (e.g. {@code "SAT-01"})
     * @param position         initial orbital position
     * @param movementStrategy movement strategy defining orbital motion
     * @param speed            orbital speed in units per second
     * @param isAvailable      initial communication availability
     */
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

    /**
     * Indicates whether this satellite is currently available to communicate with a beacon.
     *
     * @return {@code true} if available for communication
     */
    public boolean getAvailable() {
        return isAvailable;
    }

    /**
     * Updates the communication availability of this satellite.
     *
     * @param available {@code true} to mark the satellite as available
     */
    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    /**
     * Indicates whether this satellite has reached its maximum measurement capacity.
     *
     * @return {@code true} if stored measures are at or above {@code capacity}
     */
    public boolean isFull() {
        return this.getMeasures().size() >= this.getCapacity();
    }

    /**
     * Indicates whether this satellite is both available and has remaining storage capacity.
     *
     * @return {@code true} if the satellite can currently accept new measures
     */
    public boolean canAcceptMeasures() {
        return this.isAvailable && !this.isFull();
    }

    /**
     * Returns the horizontal communication range within which a surfaced beacon can transmit data.
     *
     * @return communication range in board units
     */
    public double getCommunicationRange() {
        return communicationRange;
    }

    /**
     * Resets the sequential numbering used when satellites wrap around the board
     * and reappear as new satellites on the opposite edge.
     *
     * @param nextNumber next numeric identifier to assign (clamped to at least {@code 1})
     */
    public static void resetNextSatelliteNumber(int nextNumber) {
        NEXT_SATELLITE_NUMBER.set(Math.max(1, nextNumber));
    }

    /**
     * Advances the satellite along its orbit, wrapping horizontally around the board width
     * whenever it crosses a horizontal boundary. Completing an orbit clears stored measures
     * and assigns a new sequential label to simulate a new satellite entering the zone.
     *
     * @param dt    time step in seconds
     * @param board simulation board defining orbital wrap boundaries
     * @throws IllegalStateException if no movement strategy is configured
     */
    @Override
    public void move(double dt, Board board) {
        MovementStrategy movementStrategy = this.getMovementStrategy();
        if (movementStrategy == null) {
            throw new IllegalStateException("No specific movement strategy for this satellite.");
        }

        Position nextPosition = movementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board)) {
            boolean crossedHorizontally = nextPosition.getX() < 0 || nextPosition.getX() >= board.getWidth();
            double width = board.getWidth();
            double wrappedX = ((nextPosition.getX() % width) + width) % width;
            double clampedY = Math.max(0.0, Math.min(Math.nextDown((double) board.getHeight()), nextPosition.getY()));
            nextPosition = new Position(wrappedX, clampedY);

            if (crossedHorizontally) {
                this.getMeasures().clear();
                this.setLabel(String.format("SAT-%02d", NEXT_SATELLITE_NUMBER.getAndIncrement()));
            }
        }

        this.setPosition(nextPosition);
    }
}
