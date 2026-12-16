package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Sensor measuring seawater temperature in degrees Celsius ({@code °C}).
 */
public class TemperatureSensor extends Sensor {
    /**
     * Creates a temperature sensor with the given display label.
     *
     * @param label sensor display name
     */
    public TemperatureSensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double temperature = ThreadLocalRandom.current().nextDouble(8.0, 20.0);
        return new Measure(position, time, new ScalarValue(temperature, "°C"), getLabel());
    }
}
