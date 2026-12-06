package core.values;

import core.elements.MeasureValue;

public class ScalarValue implements MeasureValue {
    private Double value;
    private String unit;

    public ScalarValue(Double value, String unit) {
        this.value = value;
        this.unit = unit;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
