package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.values.CurrentValue;
import core.values.ScalarValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SensorsTest {

    @Test
    void temperatureSensorProducesValidCelsiusScalarMeasure() {
        TemperatureSensor sensor = new TemperatureSensor("Température");
        Position pos = new Position(12.0, 30.0);

        Measure measure = sensor.measure(pos, 5.5);

        assertEquals(pos, measure.getPosition());
        assertEquals(5.5, measure.getTime(), 1e-9);
        assertEquals("Température", measure.getSensorLabel());
        assertInstanceOf(ScalarValue.class, measure.getValue());

        ScalarValue scalar = (ScalarValue) measure.getValue();
        assertEquals("°C", scalar.getUnit());
        assertTrue(scalar.getValue() >= 8.0 && scalar.getValue() < 20.0);
    }

    @Test
    void salinitySensorProducesValidPsuScalarMeasure() {
        SalinitySensor sensor = new SalinitySensor("Salinité");
        Measure measure = sensor.measure(new Position(1, 2), 1.0);

        assertEquals("Salinité", measure.getSensorLabel());
        ScalarValue scalar = assertInstanceOf(ScalarValue.class, measure.getValue());
        assertEquals("PSU", scalar.getUnit());
        assertTrue(scalar.getValue() >= 32.0 && scalar.getValue() < 37.0);
    }

    @Test
    void turbiditySensorProducesValidNtuScalarMeasure() {
        TurbiditySensor sensor = new TurbiditySensor("Turbidité");
        Measure measure = sensor.measure(new Position(1, 2), 2.0);

        assertEquals("Turbidité", measure.getSensorLabel());
        ScalarValue scalar = assertInstanceOf(ScalarValue.class, measure.getValue());
        assertEquals("NTU", scalar.getUnit());
        assertTrue(scalar.getValue() >= 2.0 && scalar.getValue() < 15.0);
    }

    @Test
    void oceanCurrentSensorProducesValidCurrentValue() {
        OceanCurrentSensor sensor = new OceanCurrentSensor("Courant");
        Measure measure = sensor.measure(new Position(5, 10), 3.0);

        assertEquals("Courant", measure.getSensorLabel());
        CurrentValue current = assertInstanceOf(CurrentValue.class, measure.getValue());
        assertNotNull(current.getDirection());
        assertTrue(current.getSpeed() >= 0.1 && current.getSpeed() < 0.5);
    }
}
