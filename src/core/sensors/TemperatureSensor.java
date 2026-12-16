package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

public class TemperatureSensor extends Sensor {
    public TemperatureSensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double temperature = ThreadLocalRandom.current().nextDouble(8.0, 20.0);
        return new Measure(position, time, new ScalarValue(temperature, "°C"), getLabel());
    }
}
