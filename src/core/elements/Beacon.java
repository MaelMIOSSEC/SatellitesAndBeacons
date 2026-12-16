package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;
import core.movements.SinusoidalMovement;
import core.states.AscendingState;
import core.states.CollectingState;

import java.util.List;

import static core.common.Utils.SEA_LEVEL;

/**
 * Autonomous marine beacon equipped with {@link Sensor} instruments.
 * <p>
 * A beacon alternates between states modeled by {@link BeaconState}: collecting measurements
 * underwater until its memory {@code capacity} is reached, ascending to {@code SEA_LEVEL},
 * transmitting its collected data to an available {@link Satellite}, and descending back
 * to its previous depth.
 */
public class Beacon extends BoardElement {
    private BeaconState state;
    private int capacity;
    private final double measureInterval;
    private double lastMeasureTime;
    private List<Sensor> sensors;
    private MovementStrategy collectMovement;
    private Position lastPosition;

    /**
     * Creates a new beacon starting in {@link CollectingState}.
     *
     * @param label            beacon identifier (e.g. {@code "B-01"})
     * @param position         initial underwater position
     * @param movementStrategy movement strategy used while collecting
     * @param speed            initial speed in units per second
     * @param sensors          list of onboard measurement sensors
     */
    public Beacon(
            String label,
            Position position,
            MovementStrategy movementStrategy,
            double speed,
            List<Sensor> sensors
    ) {
        super(label, position, movementStrategy, speed);

        this.state = new CollectingState();
        this.capacity = 100;
        this.measureInterval = 1.0;
        this.lastMeasureTime = 0.0;
        this.sensors = sensors;
    }

    /**
     * Returns the current lifecycle state of the beacon.
     *
     * @return current state
     */
    public BeaconState getState() {
        return state;
    }

    /**
     * Transitions the beacon to a new lifecycle state.
     *
     * @param state new beacon state
     */
    public void setState(BeaconState state) {
        this.state = state;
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
     * Returns the interval in seconds between two measurement cycles.
     *
     * @return measurement interval in seconds
     */
    public double getMeasureInterval() {
        return measureInterval;
    }

    /**
     * Returns the simulation timestamp of the most recent measurement cycle.
     *
     * @return last measurement timestamp in seconds
     */
    public double getLastMeasureTime() {
        return lastMeasureTime;
    }

    /**
     * Updates the simulation timestamp of the most recent measurement cycle.
     *
     * @param lastMeasureTime timestamp in seconds
     */
    public void setLastMeasureTime(double lastMeasureTime) {
        this.lastMeasureTime = lastMeasureTime;
    }

    /**
     * Returns the sensors mounted on this beacon.
     *
     * @return list of onboard sensors
     */
    public List<Sensor> getSensors() {
        return sensors;
    }

    /**
     * Replaces the list of sensors mounted on this beacon.
     *
     * @param sensors new list of sensors
     */
    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }

    /**
     * Returns the underwater position memorized before the beacon started ascending.
     *
     * @return memorized position, or {@code null} if the beacon has never ascended yet
     */
    public Position getLastPosition() {
        return lastPosition;
    }

    /**
     * Acquires one measurement from each onboard sensor up to the beacon's memory capacity.
     * Once {@code capacity} is reached, memorizes the current movement and switches to {@link AscendingState}.
     *
     * @param currentTime current elapsed simulation time in seconds
     */
    public void collectMeasures(double currentTime) {
        for (Sensor sensor : sensors) {
            if (this.getMeasures().size() >= this.capacity) {
                break;
            }
            this.getMeasures().add(sensor.measure(this.getPosition(), currentTime));
        }

        if (this.getMeasures().size() >= this.capacity) {
            this.rememberMovement();
            this.state = new AscendingState();
        }
    }

    /**
     * Memorizes the current movement strategy and underwater position before surfacing.
     */
    public void rememberMovement() {
        collectMovement = getMovementStrategy();
        lastPosition = this.getPosition();
    }

    /**
     * Restores the previously memorized collection movement strategy, if any.
     */
    public void restoreMovement() {
        if (collectMovement != null) {
            setMovementStrategy(collectMovement);
        }
    }

    /**
     * Indicates whether the beacon has reached the ocean surface.
     *
     * @return {@code true} if {@code y <= SEA_LEVEL}
     */
    public boolean atSurface() {
        return this.getPosition().getY() <= SEA_LEVEL;
    }

    /**
     * Moves the beacon for one time step, bouncing off board boundaries and clamping
     * coordinates to remain within valid board limits.
     *
     * @param dt    time step in seconds
     * @param board simulation board defining valid bounds
     * @throws IllegalStateException if no movement strategy is configured
     */
    @Override
    public void move(double dt, Board board) {
        MovementStrategy movementStrategy = this.getMovementStrategy();
        if (movementStrategy == null) {
            throw new IllegalStateException("No specific movement strategy for this beacon.");
        }

        Position current = this.getPosition();
        Position nextPosition = movementStrategy.nextPosition(current, dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board)) {
            boolean xInvalid = nextPosition.getX() < 0 || nextPosition.getX() >= board.getWidth();
            boolean yInvalid = nextPosition.getY() < 0 || nextPosition.getY() >= board.getHeight();

            if (movementStrategy instanceof SinusoidalMovement) {
                if (xInvalid) {
                    this.setSpeed(-this.getSpeed());
                }
                double newX = xInvalid ? current.getX() + this.getSpeed() * dt : nextPosition.getX();
                double clampedX = Math.max(0.0, Math.min(Math.nextDown((double) board.getWidth()), newX));
                double clampedY = Math.max(0.0, Math.min(Math.nextDown((double) board.getHeight()), nextPosition.getY()));
                nextPosition = new Position(clampedX, clampedY);
            } else {
                if (xInvalid || yInvalid) {
                    this.setSpeed(-this.getSpeed());
                    nextPosition = movementStrategy.nextPosition(current, dt, this.getSpeed());
                }
                if (this.isPositionInvalid(nextPosition, board)) {
                    double clampedX = Math.max(0.0, Math.min(Math.nextDown((double) board.getWidth()), nextPosition.getX()));
                    double clampedY = Math.max(0.0, Math.min(Math.nextDown((double) board.getHeight()), nextPosition.getY()));
                    nextPosition = new Position(clampedX, clampedY);
                }
            }
        }

        this.setPosition(nextPosition);
    }
}
