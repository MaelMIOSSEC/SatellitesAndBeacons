package core.elements;

import core.common.Position;

public class Measure {
    private Position position;
    private double time;
    private MeasureValue value;
    private String sensorLabel;

    public Measure(
            Position position,
            double time,
            MeasureValue value
    ) {
        this(position, time, value, null);
    }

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

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public MeasureValue getValue() {
        return value;
    }

    public void setValue(MeasureValue value) {
        this.value = value;
    }

    public String getSensorLabel() {
        return sensorLabel;
    }

    public void setSensorLabel(String sensorLabel) {
        this.sensorLabel = sensorLabel;
    }
}
