package core.elements;

import core.common.Position;
import core.movements.HorizontalMovement;
import core.movements.SinusoidalMovement;
import core.movements.StationaryMovement;
import core.movements.VerticalMovement;
import core.sensors.SalinitySensor;
import core.sensors.TemperatureSensor;
import core.sensors.TurbiditySensor;
import core.states.AscendingState;
import core.states.CollectingState;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BeaconTest {

    @Test
    void beaconStartsInCollectingStateWithDefaultCapacity() {
        Beacon beacon = new Beacon("B-01", new Position(10, 20), new HorizontalMovement(), 1.5, List.of());

        assertInstanceOf(CollectingState.class, beacon.getState());
        assertEquals(100, beacon.getCapacity());
        assertFalse(beacon.atSurface());
    }

    @Test
    void collectMeasuresRespectsCapacityLimitAndTransitionsImmediatelyToAscending() {
        List<Sensor> sensors = List.of(
                new TemperatureSensor("Température"),
                new SalinitySensor("Salinité"),
                new TurbiditySensor("Turbidité")
        );
        Beacon beacon = new Beacon("B-01", new Position(25, 30), new StationaryMovement(), 0.0, sensors);
        beacon.setCapacity(5);

        beacon.collectMeasures(1.0);
        assertEquals(3, beacon.getMeasures().size());
        assertInstanceOf(CollectingState.class, beacon.getState());

        beacon.collectMeasures(2.0);
        assertEquals(5, beacon.getMeasures().size(), "Must not exceed capacity even with 3 sensors");
        assertInstanceOf(AscendingState.class, beacon.getState());
        assertNotNull(beacon.getLastPosition());
        assertEquals(30.0, beacon.getLastPosition().getY(), 1e-9);
    }

    @Test
    void horizontalBounceReversesSpeedAndKeepsBeaconInBounds() {
        Board board = new Board(120, 60, List.of(), Collections.emptyList());
        Beacon beacon = new Beacon("B-01", new Position(119.5, 20), new HorizontalMovement(), 2.0, List.of());

        beacon.move(1.0, board);

        assertTrue(beacon.getSpeed() < 0, "Speed should invert upon hitting right boundary");
        assertFalse(beacon.isPositionInvalid(beacon.getPosition(), board));
    }

    @Test
    void verticalBounceReversesSpeedAndKeepsBeaconInBounds() {
        Board board = new Board(120, 60, List.of(), Collections.emptyList());
        Beacon beacon = new Beacon("B-03", new Position(50, 0.5), new VerticalMovement(), -2.0, List.of());

        beacon.move(1.0, board);

        assertTrue(beacon.getSpeed() > 0, "Speed should invert upon hitting top boundary");
        assertFalse(beacon.isPositionInvalid(beacon.getPosition(), board));
    }

    @Test
    void sinusoidalBounceDoesNotDoubleIncrementElapsedAndClampsY() {
        Board board = new Board(120, 60, List.of(), Collections.emptyList());
        SinusoidalMovement sin = new SinusoidalMovement(10.0, 0.25);
        Beacon beacon = new Beacon("B-02", new Position(119.5, 2.0), sin, 2.0, List.of());

        beacon.move(1.0, board);

        assertEquals(1.0, sin.getElapsed(), 1e-9, "Elapsed must advance only once on bounce");
        assertTrue(beacon.getSpeed() < 0, "Horizontal speed should invert on X boundary");
        assertFalse(beacon.isPositionInvalid(beacon.getPosition(), board));
    }

    @Test
    void moveThrowsIllegalStateExceptionWhenStrategyIsNull() {
        Board board = new Board(120, 60, List.of(), Collections.emptyList());
        Beacon beacon = new Beacon("B-ERR", new Position(10, 10), null, 1.0, List.of());

        assertThrows(IllegalStateException.class, () -> beacon.move(0.5, board));
    }

    @Test
    void atSurfaceReturnsTrueAtOrAboveSeaLevel() {
        Beacon beacon = new Beacon("B-01", new Position(10, 0.0), new StationaryMovement(), 0.0, List.of());
        assertTrue(beacon.atSurface());

        beacon.setPosition(new Position(10, 5.0));
        assertFalse(beacon.atSurface());
    }
}
