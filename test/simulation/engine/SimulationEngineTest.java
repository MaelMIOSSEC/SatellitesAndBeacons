package simulation.engine;

import core.elements.Beacon;
import core.elements.Satellite;
import core.events.SimulationResetEvent;
import core.events.SimulationSteppedEvent;
import core.interfaces.SatellitesAndBeaconsListener;
import core.movements.StationaryMovement;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;
import core.states.TransmittingState;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEngineTest {

    @Test
    void defaultScenarioCreatesMultipleBeaconsAndSatellitesIncludingGeostationary() {
        ScenarioFactory.Scenario scenario = ScenarioFactory.createDefaultScenario(new Random(42L));

        assertEquals(ScenarioFactory.DEFAULT_BOARD_WIDTH, scenario.board().getWidth());
        assertEquals(ScenarioFactory.DEFAULT_BOARD_HEIGHT, scenario.board().getHeight());
        assertEquals(5, scenario.beacons().size());
        assertEquals(5, scenario.satellites().size());
        assertEquals(10, scenario.board().getBoardElements().size());

        long geoCount = scenario.satellites().stream()
                .filter(s -> s.getMovementStrategy() instanceof StationaryMovement)
                .count();
        assertEquals(1, geoCount, "Default scenario should include one geostationary satellite");
    }

    @Test
    void stepAdvancesClockRecordsBeaconAndSatelliteTrailsAndNotifiesListeners() {
        SimulationEngine engine = new SimulationEngine(new Random(123L));
        AtomicInteger stepCount = new AtomicInteger();
        SatellitesAndBeaconsListener listener = new SatellitesAndBeaconsListener() {
            @Override
            public void simulationStepped(SimulationSteppedEvent event) {
                stepCount.incrementAndGet();
            }
        };
        engine.getEventHandler().registerListener(SimulationSteppedEvent.class, listener);

        engine.step(0.0); // ignored
        engine.step(-1.0); // ignored
        assertEquals(0, stepCount.get());

        for (int i = 0; i < 10; i++) {
            engine.step(0.1);
        }

        assertEquals(10, stepCount.get());
        assertEquals(1.0, engine.getElapsedSeconds(), 1e-9);
        for (Beacon beacon : engine.getBeacons()) {
            assertEquals(11, engine.getTrail(beacon).size());
        }
        for (Satellite sat : engine.getSatellites()) {
            assertEquals(11, engine.getTrail(sat).size());
        }

        engine.getEventHandler().unregisterListener(SimulationSteppedEvent.class, listener);
        engine.step(0.1);
        assertEquals(10, stepCount.get());
    }

    @Test
    void countMovingBeaconsAccountsForLifecycleStates() {
        SimulationEngine engine = new SimulationEngine(new Random(42L));

        // Initially 4 moving + 1 stationary (B-04)
        assertEquals(4, engine.countMovingBeacons());

        Beacon stationaryBeacon = engine.getBeacons().stream()
                .filter(b -> b.getMovementStrategy() instanceof StationaryMovement)
                .findFirst()
                .orElseThrow();

        stationaryBeacon.setState(new AscendingState());
        assertEquals(5, engine.countMovingBeacons(), "Ascending stationary beacon is moving");

        stationaryBeacon.setState(new TopDownState());
        assertEquals(5, engine.countMovingBeacons(), "Descending stationary beacon is moving");

        stationaryBeacon.setState(new TransmittingState());
        assertEquals(4, engine.countMovingBeacons(), "Transmitting beacon at surface is not moving");

        Beacon movingBeacon = engine.getBeacons().get(0);
        movingBeacon.setState(new TransmittingState());
        assertEquals(3, engine.countMovingBeacons(), "Transmitting beacon must not count as moving");
    }

    @Test
    void resetRestoresInitialClockStateAndNotifiesListeners() {
        SimulationEngine engine = new SimulationEngine(new Random(7L));
        AtomicInteger resetCount = new AtomicInteger();
        engine.getEventHandler().registerListener(SimulationResetEvent.class, new SatellitesAndBeaconsListener() {
            @Override
            public void simulationReset(SimulationResetEvent event) {
                resetCount.incrementAndGet();
            }
        });

        for (int i = 0; i < 50; i++) {
            engine.step(0.1);
        }
        assertTrue(engine.getElapsedSeconds() > 0);

        engine.reset();

        assertEquals(1, resetCount.get());
        assertEquals(0.0, engine.getElapsedSeconds(), 1e-9);
        assertSame(engine.getEventHandler(), engine.getBoard().getEventHandler(),
                "Board must keep using engine's persistent EventHandler after reset");
        assertEquals(5, engine.getBeacons().size());
        assertEquals(5, engine.getSatellites().size());
        for (Beacon beacon : engine.getBeacons()) {
            assertInstanceOf(CollectingState.class, beacon.getState());
            assertTrue(beacon.getMeasures().isEmpty());
        }
    }

    @Test
    void fullSimulationCycleCompletesCollectionAscentTransmissionAndDescent() {
        SimulationEngine engine = new SimulationEngine(new Random(7L));
        boolean sawAscending = false;
        boolean sawTransmitting = false;
        boolean sawTopDown = false;
        boolean sawSatelliteTransfer = false;

        for (int i = 0; i < 3500; i++) {
            engine.step(0.06);
            for (Beacon beacon : engine.getBeacons()) {
                if (beacon.getState() instanceof AscendingState) {
                    sawAscending = true;
                } else if (beacon.getState() instanceof TransmittingState tx) {
                    sawTransmitting = true;
                    if (tx.getTargetSatellite() != null) {
                        sawSatelliteTransfer = true;
                    }
                } else if (beacon.getState() instanceof TopDownState) {
                    sawTopDown = true;
                }
            }
        }

        assertTrue(sawAscending, "At least one beacon should ascend");
        assertTrue(sawTransmitting, "At least one beacon should enter transmitting state");
        assertTrue(sawSatelliteTransfer, "At least one beacon should actively transmit to a satellite");
        assertTrue(sawTopDown, "At least one beacon should descend after transmission");
    }
}
