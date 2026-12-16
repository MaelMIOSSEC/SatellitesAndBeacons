package core.sensors;

import core.common.Direction;
import core.common.Position;
import core.elements.Measure;
import core.elements.Sensor;
import core.values.CurrentValue;

import java.util.concurrent.ThreadLocalRandom;

public class OceanCurrentSensor extends Sensor {
    private static final Direction[] DIRECTIONS = Direction.values();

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
