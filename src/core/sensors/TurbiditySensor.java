package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

public class TurbiditySensor extends Sensor {
    public TurbiditySensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double turbidity = ThreadLocalRandom.current().nextDouble(2.0, 15.0);
        return new Measure(position, time, new ScalarValue(turbidity, "NTU"), getLabel());
    }
}
