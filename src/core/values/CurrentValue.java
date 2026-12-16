package core.values;

import core.common.Direction;
import core.elements.MeasureValue;

public class CurrentValue implements MeasureValue {
    private double speed;
    private Direction direction;

    public CurrentValue(double speed, Direction direction) {
        this.speed = speed;
        this.direction = direction;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}
