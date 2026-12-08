package core.elements;

import core.common.Position;
import core.movements.MovementStrategy;
import core.states.AscendingState;
import core.states.CollectingState;

import java.util.ArrayList;
import java.util.List;

import static core.common.Utils.SEA_LEVEL;

public class Beacon extends BoardElement {
    private BeaconState state;
    private Integer capacity;
    private final Double measureInterval;
    private Double lastMeasureTime;
    private List<Measure> measures;
    private List<Sensor> sensors;
    private MovementStrategy collectMovement;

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
        this.measures = new ArrayList<Measure>();
        this.sensors = sensors;
    }

    public BeaconState getState() {
        return state;
    }

    public void setState(BeaconState state) {
        this.state = state;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Double getMeasureInterval() {
        return measureInterval;
    }

    public Double getLastMeasureTime() {
        return lastMeasureTime;
    }

    public void setLastMeasureTime(Double lastMeasureTime) {
        this.lastMeasureTime = lastMeasureTime;
    }

    public List<Measure> getMeasures() {
        return measures;
    }

    public void setMeasures(List<Measure> measures) {
        this.measures = measures;
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }

    public void collectMeasures(double dt) {
        if (this.capacity <= this.getMeasures().size()) {
            this.rememberMovement();
            this.state = new AscendingState();
        } else {
            for (Sensor sensor : sensors) {
                this.measures.add(sensor.measure(this.getPosition(), dt));
            }
        }
    }

    public void rememberMovement() {
        collectMovement = getMovementStrategy();
    }

    public void restoreMovement() {
        setMovementStrategy(collectMovement);
    }

    public boolean atSurface() {
        return this.getPosition().getY() <= SEA_LEVEL;
    }

    @Override
    public void move(double dt, Board board) {
        MovementStrategy beaconMovementStrategy = this.getMovementStrategy();
        if (beaconMovementStrategy == null)
            throw new NullPointerException("No specific movement strategy for this tag.");

        Position nextPosition = beaconMovementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());

        if (this.isPositionInvalid(nextPosition, board)) {
            this.setSpeed(-this.getSpeed());
            nextPosition = beaconMovementStrategy.nextPosition(this.getPosition(), dt, this.getSpeed());
        }

        this.setPosition(nextPosition);
    }
}
