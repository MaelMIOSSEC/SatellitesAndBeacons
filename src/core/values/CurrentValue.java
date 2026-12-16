package core.values;

import core.common.Direction;
import core.elements.MeasureValue;

/**
 * Vector-like measurement value describing an ocean current by its speed (in {@code m/s})
 * and cardinal {@link Direction}.
 */
public class CurrentValue implements MeasureValue {
    private double speed;
    private Direction direction;

    /**
     * Creates a new ocean current reading.
     *
     * @param speed     current speed in meters per second
     * @param direction cardinal direction of the current
     */
    public CurrentValue(double speed, Direction direction) {
        this.speed = speed;
        this.direction = direction;
    }

    /**
     * Returns the ocean current speed.
     *
     * @return speed in meters per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Updates the ocean current speed.
     *
     * @param speed new speed in meters per second
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Returns the cardinal direction of the ocean current.
     *
     * @return current direction
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Updates the cardinal direction of the ocean current.
     *
     * @param direction new direction
     */
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}
