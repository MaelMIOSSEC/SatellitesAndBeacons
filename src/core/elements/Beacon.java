package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;
import core.movements.SinusoidalMovement;
import core.states.AscendingState;
import core.states.CollectingState;

import java.util.List;

import static core.common.Utils.SEA_LEVEL;

public class Beacon extends BoardElement {
    private BeaconState state;
    private int capacity;
    private final double measureInterval;
    private double lastMeasureTime;
    private List<Sensor> sensors;
    private MovementStrategy collectMovement;
    private Position lastPosition;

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

    public BeaconState getState() {
        return state;
    }

    public void setState(BeaconState state) {
        this.state = state;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getMeasureInterval() {
        return measureInterval;
    }

    public double getLastMeasureTime() {
        return lastMeasureTime;
    }

    public void setLastMeasureTime(double lastMeasureTime) {
        this.lastMeasureTime = lastMeasureTime;
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }

    public Position getLastPosition() {
        return lastPosition;
    }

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

    public void rememberMovement() {
        collectMovement = getMovementStrategy();
        lastPosition = this.getPosition();
    }

    public void restoreMovement() {
        if (collectMovement != null) {
            setMovementStrategy(collectMovement);
        }
    }

    public boolean atSurface() {
        return this.getPosition().getY() <= SEA_LEVEL;
    }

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
