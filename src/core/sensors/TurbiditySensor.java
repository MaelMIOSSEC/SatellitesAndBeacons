package core.sensors;

import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.ScalarValue;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Sensor measuring water turbidity in Nephelometric Turbidity Units ({@code NTU}).
 */
public class TurbiditySensor extends Sensor {
    /**
     * Creates a turbidity sensor with the given display label.
     *
     * @param label sensor display name
     */
    public TurbiditySensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        double turbidity = ThreadLocalRandom.current().nextDouble(2.0, 15.0);
        return new Measure(position, time, new ScalarValue(turbidity, "NTU"), getLabel());
    }
}
