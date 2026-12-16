package core.movements;

import core.common.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MovementStrategyTest {

    @Test
    void horizontalMovementAdvancesAlongXOnly() {
        HorizontalMovement movement = new HorizontalMovement();
        Position start = new Position(10.0, 25.0);

        Position next = movement.nextPosition(start, 2.0, 3.5);

        assertEquals(17.0, next.getX(), 1e-9);
        assertEquals(25.0, next.getY(), 1e-9);
    }

    @Test
    void horizontalMovementHandlesNegativeSpeed() {
        HorizontalMovement movement = new HorizontalMovement();
        Position next = movement.nextPosition(new Position(10.0, 15.0), 1.5, -2.0);

        assertEquals(7.0, next.getX(), 1e-9);
        assertEquals(15.0, next.getY(), 1e-9);
    }

    @Test
    void verticalMovementAdvancesAlongYOnly() {
        VerticalMovement movement = new VerticalMovement();
        Position start = new Position(40.0, 20.0);

        Position down = movement.nextPosition(start, 2.0, 1.5);
        Position up = movement.nextPosition(start, 2.0, -1.5);

        assertEquals(40.0, down.getX(), 1e-9);
        assertEquals(23.0, down.getY(), 1e-9);
        assertEquals(40.0, up.getX(), 1e-9);
        assertEquals(17.0, up.getY(), 1e-9);
    }

    @Test
    void stationaryMovementKeepsPositionUnchanged() {
        StationaryMovement movement = new StationaryMovement();
        Position start = new Position(33.5, 18.2);

        Position next = movement.nextPosition(start, 5.0, 10.0);

        assertEquals(33.5, next.getX(), 1e-9);
        assertEquals(18.2, next.getY(), 1e-9);
    }

    @Test
    void sinusoidalMovementMemorizesBaseYAndOscillates() {
        SinusoidalMovement movement = new SinusoidalMovement(4.0, 0.25);
        Position start = new Position(10.0, 20.0);

        // After 1.0s at 0.25 Hz -> sin(pi/2) = 1.0 -> y = 20 + 4 = 24
        Position quarterPeriod = movement.nextPosition(start, 1.0, 2.0);
        assertEquals(20.0, movement.getBaseY(), 1e-9);
        assertEquals(1.0, movement.getElapsed(), 1e-9);
        assertEquals(12.0, quarterPeriod.getX(), 1e-9);
        assertEquals(24.0, quarterPeriod.getY(), 1e-9);

        // After another 1.0s (total 2.0s) -> sin(pi) = 0.0 -> y = 20
        Position halfPeriod = movement.nextPosition(quarterPeriod, 1.0, 2.0);
        assertEquals(2.0, movement.getElapsed(), 1e-9);
        assertEquals(14.0, halfPeriod.getX(), 1e-9);
        assertEquals(20.0, halfPeriod.getY(), 1e-9);
    }
}
