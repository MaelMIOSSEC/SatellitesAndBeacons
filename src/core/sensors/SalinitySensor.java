package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

public class SalinitySensor extends Sensor {
    public SalinitySensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double salinity = ThreadLocalRandom.current().nextDouble(32.0, 37.0);
        return new Measure(position, time, new ScalarValue(salinity, "PSU"), getLabel());
    }
}
