package core.movements;

import core.common.Position;

public class VerticalMovement implements MovementStrategy {

    private double speed;

    public VerticalMovement() {
    }

    public VerticalMovement(double speed) {
        this.speed = speed;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    @Override
    public Position nextPosition(Position current, double timeStep, double speed) {
        return new Position(current.getX(), current.getY() + speed * timeStep);
    }
}
