package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Sensor measuring seawater salinity in Practical Salinity Units ({@code PSU}).
 */
public class SalinitySensor extends Sensor {
    /**
     * Creates a salinity sensor with the given display label.
     *
     * @param label sensor display name
     */
    public SalinitySensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double salinity = ThreadLocalRandom.current().nextDouble(32.0, 37.0);
        return new Measure(position, time, new ScalarValue(salinity, "PSU"), getLabel());
    }
}
