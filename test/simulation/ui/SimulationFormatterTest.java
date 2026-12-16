package simulation.ui;

import core.common.Direction;
import core.common.Position;
import core.elements.Beacon;
import core.elements.Board;
import core.elements.Satellite;
import core.movements.HorizontalMovement;
import core.movements.SinusoidalMovement;
import core.movements.StationaryMovement;
import core.movements.VerticalMovement;
import core.sensors.TemperatureSensor;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;
import core.states.TransmittingState;
import core.values.CurrentValue;
import core.values.ScalarValue;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulationFormatterTest {

    @Test
    void formatsTimePositionAndMeasureCountsInFrench() {
        assertEquals("00:00", SimulationFormatter.formatTime(-5.0));
        assertEquals("01:05", SimulationFormatter.formatTime(65.9));
        assertEquals("—", SimulationFormatter.formatPosition(null));
        assertEquals("12,5 · 30,0", SimulationFormatter.formatPosition(new Position(12.5, 30.0)));
        assertEquals("1,5×", SimulationFormatter.formatSpeedMultiplier(1.5));
        assertEquals("0 mesure", SimulationFormatter.formatMeasureCount(0));
        assertEquals("1 mesure", SimulationFormatter.formatMeasureCount(1));
        assertEquals("42 mesures", SimulationFormatter.formatMeasureCount(42));
    }

    @Test
    void formatsScalarAndCurrentValuesAndDirections() {
        assertEquals("14,2 °C", SimulationFormatter.formatMeasureValue(new ScalarValue(14.2, "°C")));
        assertEquals("0,35 m/s · Nord",
                SimulationFormatter.formatMeasureValue(new CurrentValue(0.35, Direction.NORTH)));
        assertEquals("Valeur indisponible", SimulationFormatter.formatMeasureValue(null));

        assertEquals("Nord", SimulationFormatter.directionName(Direction.NORTH));
        assertEquals("Sud", SimulationFormatter.directionName(Direction.SOUTH));
        assertEquals("Est", SimulationFormatter.directionName(Direction.EAST));
        assertEquals("Ouest", SimulationFormatter.directionName(Direction.WEST));
        assertEquals("Inconnue", SimulationFormatter.directionName(null));
    }

    @Test
    void formatsMovementsStatesAndGeostationaryDetection() {
        assertEquals("Déplacement horizontal", SimulationFormatter.movementName(new HorizontalMovement()));
        assertEquals("Déplacement vertical", SimulationFormatter.movementName(new VerticalMovement()));
        assertEquals("Trajectoire sinusoïdale", SimulationFormatter.movementName(new SinusoidalMovement(2, 0.1)));
        assertEquals("Position stationnaire", SimulationFormatter.movementName(new StationaryMovement()));
        assertEquals("Sinusoïdal", SimulationFormatter.shortMovementName(new SinusoidalMovement(2, 0.1)));

        assertEquals("Exploration & collecte", SimulationFormatter.stateName(new CollectingState()));
        assertEquals("Remontée en surface", SimulationFormatter.stateName(new AscendingState()));
        assertEquals("Redescente en profondeur", SimulationFormatter.stateName(new TopDownState()));

        TransmittingState waiting = new TransmittingState();
        assertEquals("En attente de satellite", SimulationFormatter.stateName(waiting));
        assertEquals("Attente", SimulationFormatter.shortStateName(waiting));

        // Lock onto a satellite and check formatted transmitting label
        TemperatureSensor sensor = new TemperatureSensor("Temp");
        Beacon beacon = new Beacon("B-01", new Position(50, 0), new StationaryMovement(), 0, List.of(sensor));
        for (int i = 0; i < 10; i++) beacon.getMeasures().add(sensor.measure(new Position(50, 10), i));
        Satellite sat = new Satellite("SAT-03", new Position(50, 10), new HorizontalMovement(), -1.5, true);
        Board board = new Board(120, 60, List.of(beacon, sat), Collections.emptyList());
        waiting.update(beacon, 0.04, board, 1.0);

        assertEquals("Transmission (SAT-03)", SimulationFormatter.stateName(waiting));
        assertEquals("Transfert", SimulationFormatter.shortStateName(waiting));

        Satellite geo = new Satellite("SAT-05", new Position(50, 20), new StationaryMovement(), 0, true);
        assertTrue(SimulationFormatter.isGeostationary(geo));
        assertFalse(SimulationFormatter.isGeostationary(sat));
    }
}
