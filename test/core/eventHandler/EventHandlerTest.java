package core.eventHandler;

import core.common.Position;
import core.elements.Beacon;
import core.elements.Board;
import core.elements.Satellite;
import core.events.AscendingStateChangedEvent;
import core.events.CollectingStateChangedEvent;
import core.events.DataTransferredEvent;
import core.events.PositionInvalidEvent;
import core.events.TopDownStateChangedEvent;
import core.events.TransmittingStateChangedEvent;
import core.exceptions.PositionInvalidException;
import core.interfaces.SatellitesAndBeaconsListener;
import core.movements.HorizontalMovement;
import core.movements.StationaryMovement;
import core.sensors.TemperatureSensor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class EventHandlerTest {

    @Test
    void dispatchesOnlyToListenersSubscribedToExactEventType() {
        EventHandler bus = new EventHandler();
        List<AbstractEvent> received = new ArrayList<>();

        SatellitesAndBeaconsListener listener = new SatellitesAndBeaconsListener() {
            @Override
            public void stateChanged(AbstractEvent e) {
                received.add(e);
            }
        };

        bus.registerListener(AscendingStateChangedEvent.class, listener);

        Object source = new Object();
        bus.send(new CollectingStateChangedEvent(source));
        assertTrue(received.isEmpty());

        bus.send(new AscendingStateChangedEvent(source));
        assertEquals(1, received.size());
        assertInstanceOf(AscendingStateChangedEvent.class, received.get(0));

        bus.unregisterListener(AscendingStateChangedEvent.class, listener);
        bus.send(new AscendingStateChangedEvent(source));
        assertEquals(1, received.size());
    }

    @Test
    void allowsSafeUnregistrationDuringDispatchAndIgnoresNulls() {
        EventHandler bus = new EventHandler();
        AtomicInteger calls = new AtomicInteger();

        SatellitesAndBeaconsListener selfRemoving = new SatellitesAndBeaconsListener() {
            @Override
            public void positionInvalid(PositionInvalidEvent e) {
                calls.incrementAndGet();
                bus.unregisterListener(PositionInvalidEvent.class, this);
            }
        };

        bus.registerListener(PositionInvalidEvent.class, selfRemoving);
        assertDoesNotThrow(() -> bus.send(null));
        assertDoesNotThrow(() -> bus.registerListener(null, selfRemoving));
        assertDoesNotThrow(() -> bus.send(new PositionInvalidEvent(this, new PositionInvalidException("out"))));
        assertEquals(1, calls.get());

        bus.send(new PositionInvalidEvent(this, new PositionInvalidException("out")));
        assertEquals(1, calls.get());
    }

    @Test
    void fullBeaconCycleEmitsAllStateTransitionsAndDataTransferredEvents() {
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Beacon beacon = new Beacon("B-01", new Position(50, 2.0), new StationaryMovement(), 0.0, List.of(sensor));
        beacon.setCapacity(2);
        Satellite sat = new Satellite("SAT-01", new Position(50, 10), new HorizontalMovement(), 0.0, true);
        Board board = new Board(120, 60, List.of(beacon, sat), Collections.emptyList());

        List<Class<? extends AbstractEvent>> stateEvents = new ArrayList<>();
        List<DataTransferredEvent> transferEvents = new ArrayList<>();

        SatellitesAndBeaconsListener listener = new SatellitesAndBeaconsListener() {
            @Override
            public void stateChanged(AbstractEvent e) {
                assertSame(beacon, e.getSource(), "State event source must be the beacon");
                stateEvents.add(e.getClass());
            }

            @Override
            public void dataTransferred(DataTransferredEvent e) {
                assertSame(beacon, e.getSource());
                assertSame(beacon, e.getBeacon());
                assertSame(sat, e.getSatellite());
                transferEvents.add(e);
            }
        };

        EventHandler bus = board.getEventHandler();
        bus.registerListener(AscendingStateChangedEvent.class, listener);
        bus.registerListener(TransmittingStateChangedEvent.class, listener);
        bus.registerListener(TopDownStateChangedEvent.class, listener);
        bus.registerListener(CollectingStateChangedEvent.class, listener);
        bus.registerListener(DataTransferredEvent.class, listener);

        // Collect 2 measures -> AscendingStateChangedEvent
        beacon.getState().update(beacon, 1.0, board, 1.0);
        beacon.getState().update(beacon, 1.0, board, 2.0);
        // Ascend 2.0 units at 2.0 u/s -> TransmittingStateChangedEvent
        beacon.getState().update(beacon, 1.0, board, 3.0);
        // Transmit 2 measures -> DataTransferredEvent + TopDownStateChangedEvent
        beacon.getState().update(beacon, 0.2, board, 3.2);
        // Descend 2.0 units at 2.0 u/s -> CollectingStateChangedEvent
        beacon.getState().update(beacon, 1.0, board, 4.2);

        assertEquals(
                List.of(
                        AscendingStateChangedEvent.class,
                        TransmittingStateChangedEvent.class,
                        TopDownStateChangedEvent.class,
                        CollectingStateChangedEvent.class
                ),
                stateEvents
        );
        assertEquals(1, transferEvents.size());
        assertEquals(2, transferEvents.get(0).getCount());
    }
}
