package core.elements;

import core.common.Position;
import core.movements.HorizontalMovement;
import core.movements.StationaryMovement;
import core.sensors.TemperatureSensor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SatelliteTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(120, 60, List.of(), Collections.emptyList());
        Satellite.resetNextSatelliteNumber(6);
    }

    @Test
    void wrapAroundMovingLeftResetsMeasuresAndAssignsNewLabel() {
        Satellite sat = new Satellite("SAT-01", new Position(0.5, 10), new HorizontalMovement(), -2.0, true);
        sat.getMeasures().add(new TemperatureSensor("Temp").measure(new Position(1, 1), 1.0));

        sat.move(1.0, board);

        assertEquals(118.5, sat.getPosition().getX(), 1e-9);
        assertFalse(sat.isPositionInvalid(sat.getPosition(), board));
        assertTrue(sat.getMeasures().isEmpty(), "Measures should be cleared after completing an orbit");
        assertEquals("SAT-06", sat.getLabel(), "Satellite should receive the next sequential label");
    }

    @Test
    void wrapAroundMovingRightWrapsToLeftEdgeAndIncrementsLabel() {
        Satellite sat = new Satellite("SAT-02", new Position(119.0, 15), new HorizontalMovement(), 2.5, true);

        sat.move(1.0, board);
        assertEquals(1.5, sat.getPosition().getX(), 1e-9);
        assertEquals("SAT-06", sat.getLabel());

        sat.setPosition(new Position(119.5, 15));
        sat.move(1.0, board);
        assertEquals("SAT-07", sat.getLabel());
    }

    @Test
    void geostationarySatelliteDoesNotMoveOrRename() {
        Satellite geo = new Satellite("SAT-05", new Position(60.0, 30.0), new StationaryMovement(), -1.5, true);
        geo.getMeasures().add(new TemperatureSensor("Temp").measure(new Position(1, 1), 1.0));

        geo.move(5.0, board);

        assertEquals(60.0, geo.getPosition().getX(), 1e-9);
        assertEquals(30.0, geo.getPosition().getY(), 1e-9);
        assertEquals("SAT-05", geo.getLabel());
        assertEquals(1, geo.getMeasures().size());
    }

    @Test
    void capacityAndAvailabilityDetermineCanAcceptMeasures() {
        Satellite sat = new Satellite("SAT-01", new Position(20, 10), new HorizontalMovement(), -1.5, true);
        sat.setCapacity(2);
        TemperatureSensor sensor = new TemperatureSensor("Temp");

        assertFalse(sat.isFull());
        assertTrue(sat.canAcceptMeasures());

        sat.setAvailable(false);
        assertFalse(sat.canAcceptMeasures());
        sat.setAvailable(true);

        sat.getMeasures().add(sensor.measure(new Position(1, 1), 1.0));
        sat.getMeasures().add(sensor.measure(new Position(1, 1), 2.0));
        assertTrue(sat.isFull());
        assertFalse(sat.canAcceptMeasures());
    }

    @Test
    void moveThrowsIllegalStateExceptionWhenStrategyIsNull() {
        Satellite sat = new Satellite("SAT-ERR", new Position(20, 10), null, -1.5, true);

        assertThrows(IllegalStateException.class, () -> sat.move(0.5, board));
    }
}
