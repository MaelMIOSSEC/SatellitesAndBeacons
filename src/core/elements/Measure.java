package core.elements;

import core.common.Position;

/**
 * Single oceanographic measurement captured by a {@link Sensor} at a specific
 * {@link Position} and simulation timestamp.
 */
public class Measure {
    private Position position;
    private double time;
    private MeasureValue value;
    private String sensorLabel;

    /**
     * Creates a measurement without an explicit sensor label.
     *
     * @param position position where the measurement was recorded
     * @param time     elapsed simulation timestamp in seconds
     * @param value    measured physical value
     */
    public Measure(
            Position position,
            double time,
            MeasureValue value
    ) {
        this(position, time, value, null);
    }

    /**
     * Creates a measurement associated with a sensor label.
     *
     * @param position    position where the measurement was recorded
     * @param time        elapsed simulation timestamp in seconds
     * @param value       measured physical value
     * @param sensorLabel label of the sensor that produced this measurement
     */
    public Measure(
            Position position,
            double time,
            MeasureValue value,
            String sensorLabel
    ) {
        this.position = position;
        this.time = time;
        this.value = value;
        this.sensorLabel = sensorLabel;
    }

    /**
     * Returns the position at which this measurement was taken.
     *
     * @return measurement position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Updates the measurement position.
     *
     * @param position new position
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Returns the simulation timestamp of this measurement in seconds.
     *
     * @return timestamp in seconds
     */
    public double getTime() {
        return time;
    }

    /**
     * Updates the simulation timestamp of this measurement.
     *
     * @param time new timestamp in seconds
     */
    public void setTime(double time) {
        this.time = time;
    }

    /**
     * Returns the measured physical value.
     *
     * @return measurement value
     */
    public MeasureValue getValue() {
        return value;
    }

    /**
     * Updates the measured physical value.
     *
     * @param value new measurement value
     */
    public void setValue(MeasureValue value) {
        this.value = value;
    }

    /**
     * Returns the label of the sensor that recorded this measurement.
     *
     * @return sensor label, or {@code null} if unspecified
     */
    public String getSensorLabel() {
        return sensorLabel;
    }

    /**
     * Updates the label of the sensor that recorded this measurement.
     *
     * @param sensorLabel sensor label
     */
    public void setSensorLabel(String sensorLabel) {
        this.sensorLabel = sensorLabel;
    }
}
