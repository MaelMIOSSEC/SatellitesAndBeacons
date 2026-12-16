package core.elements;

import core.common.Position;

/**
 * Abstract base class for oceanographic measurement instruments mounted on a {@link Beacon}.
 */
public abstract class Sensor {
    private String label;

    /**
     * Creates a new sensor with the given display label.
     *
     * @param label human-readable sensor name
     */
    public Sensor(String label) {
        this.label = label;
    }

    /**
     * Returns the display label of this sensor.
     *
     * @return sensor label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Updates the display label of this sensor.
     *
     * @param label new sensor label
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Performs a measurement at the specified position and simulation time.
     *
     * @param position position of the beacon when measuring
     * @param time     elapsed simulation time in seconds
     * @return the newly recorded {@link Measure}
     */
    public abstract Measure measure(Position position, double time);
}
