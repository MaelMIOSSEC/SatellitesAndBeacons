package core.sensors;

import core.common.Direction;
import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.CurrentValue;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Current meter sensor measuring ocean current speed (in {@code m/s}) and cardinal {@link Direction}.
 */
public class OceanCurrentSensor extends Sensor {
    private static final Direction[] DIRECTIONS = Direction.values();

    /**
     * Creates an ocean current sensor with the given display label.
     *
     * @param label sensor display name
     */
    public OceanCurrentSensor(String label) {
        super(label);
    }

    @Override
    public Measure measure(Position position, double time) {
        int index = ThreadLocalRandom.current().nextInt(DIRECTIONS.length);

        double speed = ThreadLocalRandom.current().nextDouble(0.1, 0.5);
        Direction direction = DIRECTIONS[index];

        return new Measure(position, time, new CurrentValue(speed, direction), getLabel());
    }
}
