package core.values;

import core.elements.MeasureValue;

public class ScalarValue implements MeasureValue {
    private double value;
    private String unit;

    public ScalarValue(double value, String unit) {
        this.value = value;
        this.unit = unit;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
