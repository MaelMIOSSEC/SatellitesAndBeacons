package core.states;

import core.common.Position;
import core.elements.*;
import core.movements.HorizontalMovement;
import core.movements.StationaryMovement;
import core.sensors.TemperatureSensor;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BeaconLifecycleStatesTest {

    @Test
    void collectingStateMovesAndMeasuresAtConfiguredInterval() {
        TemperatureSensor sensor = new TemperatureSensor("Température");
        Beacon beacon = new Beacon("B-01", new Position(10, 20), new HorizontalMovement(), 2.0, List.of(sensor));
        Board board = new Board(120, 60, List.of(beacon), Collections.emptyList());

        // Below measureInterval (1.0s) -> moves without collecting
        beacon.getState().update(beacon, 0.5, board, 0.5);
        assertEquals(11.0, beacon.getPosition().getX(), 1e-9);
        assertEquals(0, beacon.getMeasures().size());

        // Reaches measureInterval (1.0s) -> collects 1 measure
        beacon.getState().update(beacon, 0.5, board, 1.0);
        assertEquals(12.0, beacon.getPosition().getX(), 1e-9);
        assertEquals(1, beacon.getMeasures().size());
        assertEquals(1.0, beacon.getLastMeasureTime(), 1e-9);
    }

    @Test
    void ascendingStateReachesSurfaceAndTransitionsToTransmitting() {
        Beacon beacon = new Beacon("B-01", new Position(40, 3.0), new StationaryMovement(), 0.0, List.of());
        Board board = new Board(120, 60, List.of(beacon), Collections.emptyList());
        beacon.setState(new AscendingState());

        // Ascent speed is 2.0 u/s -> after 1.0s at y=1.0, still ascending
        beacon.getState().update(beacon, 1.0, board, 1.0);
        assertEquals(1.0, beacon.getPosition().getY(), 1e-9);
        assertInstanceOf(AscendingState.class, beacon.getState());

        // After another 1.0s -> clamped to SEA_LEVEL (0.0) and switches to TransmittingState
        beacon.getState().update(beacon, 1.0, board, 2.0);
        assertEquals(0.0, beacon.getPosition().getY(), 1e-9);
        assertInstanceOf(TransmittingState.class, beacon.getState());
    }

    @Test
    void transmittingStateWaitsWhenOutOfRangeThenTransfersProgressively() {
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Beacon beacon = new Beacon("B-01", new Position(50, 0), new StationaryMovement(), 0.0, List.of(sensor));
        for (int i = 0; i < 10; i++) {
            beacon.getMeasures().add(sensor.measure(new Position(50, 20), i));
        }

        Satellite sat = new Satellite("SAT-01", new Position(80, 15), new HorizontalMovement(), -1.5, true);
        Board board = new Board(120, 60, List.of(beacon, sat), Collections.emptyList());
        TransmittingState tx = new TransmittingState();
        beacon.setState(tx);

        // Out of communication range (|80 - 50| = 30 > 6)
        tx.update(beacon, 0.2, board, 1.0);
        assertNull(tx.getTargetSatellite());
        assertTrue(sat.getAvailable());
        assertEquals(10, beacon.getMeasures().size());

        // Move satellite into range -> locks satellite and transfers partial batch (25 * 0.2 = 5)
        sat.setPosition(new Position(52, 15));
        tx.update(beacon, 0.2, board, 1.2);
        assertSame(sat, tx.getTargetSatellite());
        assertFalse(sat.getAvailable());
        assertEquals(5, sat.getMeasures().size());
        assertEquals(5, beacon.getMeasures().size());

        // Second step completes transfer -> releases satellite and enters TopDownState
        tx.update(beacon, 0.2, board, 1.4);
        assertEquals(10, sat.getMeasures().size());
        assertTrue(beacon.getMeasures().isEmpty());
        assertTrue(sat.getAvailable());
        assertNull(tx.getTargetSatellite());
        assertInstanceOf(TopDownState.class, beacon.getState());
    }

    @Test
    void transmittingStateIgnoresFullSatelliteAndUsesAvailableOne() {
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Satellite fullSat = new Satellite("SAT-FULL", new Position(50, 10), new HorizontalMovement(), -1.5, true);
        fullSat.setCapacity(2);
        fullSat.getMeasures().add(sensor.measure(new Position(1, 1), 0.1));
        fullSat.getMeasures().add(sensor.measure(new Position(1, 1), 0.2));

        Satellite freeSat = new Satellite("SAT-FREE", new Position(51, 20), new HorizontalMovement(), -1.5, true);

        Beacon beacon = new Beacon("B-01", new Position(50, 0), new StationaryMovement(), 0.0, List.of(sensor));
        for (int i = 0; i < 4; i++) {
            beacon.getMeasures().add(sensor.measure(new Position(50, 15), i));
        }

        Board board = new Board(120, 60, List.of(fullSat, freeSat, beacon), Collections.emptyList());
        TransmittingState tx = new TransmittingState();
        beacon.setState(tx);

        tx.update(beacon, 0.08, board, 1.0);

        assertSame(freeSat, tx.getTargetSatellite(), "Must skip fullSat and lock onto freeSat");
        assertTrue(fullSat.getAvailable(), "Full satellite must remain untouched");
        assertFalse(freeSat.getAvailable());
        assertEquals(2, fullSat.getMeasures().size());
        assertEquals(2, freeSat.getMeasures().size());
    }

    @Test
    void transmittingStateReleasesSatelliteImmediatelyWhenItBecomesFullMidTransfer() {
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Satellite nearlyFull = new Satellite("SAT-NEAR", new Position(50, 10), new HorizontalMovement(), -1.5, true);
        nearlyFull.setCapacity(5);
        for (int i = 0; i < 3; i++) {
            nearlyFull.getMeasures().add(sensor.measure(new Position(1, 1), i));
        }

        Satellite backup = new Satellite("SAT-BACK", new Position(50, 20), new HorizontalMovement(), -1.5, true);

        Beacon beacon = new Beacon("B-02", new Position(50, 0), new StationaryMovement(), 0.0, List.of(sensor));
        for (int i = 0; i < 4; i++) {
            beacon.getMeasures().add(sensor.measure(new Position(50, 15), i));
        }

        Board board = new Board(120, 60, List.of(nearlyFull, backup, beacon), Collections.emptyList());
        TransmittingState tx = new TransmittingState();
        beacon.setState(tx);

        // 25 * 0.12 = 3 measures, but nearlyFull only has 2 slots left
        tx.update(beacon, 0.12, board, 1.0);
        assertEquals(5, nearlyFull.getMeasures().size());
        assertTrue(nearlyFull.isFull());
        assertTrue(nearlyFull.getAvailable(), "Must release satellite immediately when it fills up");
        assertNull(tx.getTargetSatellite());
        assertEquals(2, beacon.getMeasures().size());

        // Next tick immediately picks up backup and finishes
        tx.update(beacon, 0.12, board, 1.12);
        assertEquals(2, backup.getMeasures().size());
        assertTrue(beacon.getMeasures().isEmpty());
        assertTrue(backup.getAvailable());
        assertInstanceOf(TopDownState.class, beacon.getState());
    }

    @Test
    void transmittingStateReleasesSatelliteOnRangeLossWithoutLosingSentMeasures() {
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Satellite sat = new Satellite("SAT-01", new Position(50, 15), new HorizontalMovement(), -1.5, true);
        Beacon beacon = new Beacon("B-01", new Position(50, 0), new StationaryMovement(), 0.0, List.of(sensor));
        for (int i = 0; i < 10; i++) {
            beacon.getMeasures().add(sensor.measure(new Position(50, 20), i));
        }
        Board board = new Board(120, 60, List.of(sat, beacon), Collections.emptyList());
        TransmittingState tx = new TransmittingState();
        beacon.setState(tx);

        tx.update(beacon, 0.12, board, 1.0); // sends 3
        assertEquals(3, sat.getMeasures().size());
        assertEquals(7, beacon.getMeasures().size());

        // Satellite leaves range
        sat.setPosition(new Position(30, 15));
        tx.update(beacon, 0.12, board, 1.12);
        assertTrue(sat.getAvailable());
        assertNull(tx.getTargetSatellite());
        assertEquals(3, sat.getMeasures().size());
        assertEquals(7, beacon.getMeasures().size());
        assertInstanceOf(TransmittingState.class, beacon.getState());
    }

    @Test
    void topDownStateDescendsToMemorizedDepthAndRestoresCollecting() {
        Beacon beacon = new Beacon("B-01", new Position(20, 4.0), new HorizontalMovement(), 1.5, List.of());
        beacon.rememberMovement();
        beacon.setPosition(new Position(20, 0.0));
        beacon.setState(new TopDownState());
        Board board = new Board(120, 60, List.of(beacon), Collections.emptyList());

        beacon.getState().update(beacon, 1.0, board, 1.0);
        assertEquals(2.0, beacon.getPosition().getY(), 1e-9);
        assertInstanceOf(TopDownState.class, beacon.getState());

        beacon.getState().update(beacon, 1.5, board, 2.5);
        assertEquals(4.0, beacon.getPosition().getY(), 1e-9);
        assertInstanceOf(CollectingState.class, beacon.getState());
        assertInstanceOf(HorizontalMovement.class, beacon.getMovementStrategy());
    }

    @Test
    void topDownStateHandlesNullLastPositionSafely() {
        Beacon beacon = new Beacon("B-01", new Position(20, 0.0), new HorizontalMovement(), 1.5, List.of());
        beacon.setState(new TopDownState());
        Board board = new Board(120, 60, List.of(beacon), Collections.emptyList());

        assertDoesNotThrow(() -> beacon.getState().update(beacon, 0.5, board, 1.0));
        assertInstanceOf(CollectingState.class, beacon.getState());
    }
}
