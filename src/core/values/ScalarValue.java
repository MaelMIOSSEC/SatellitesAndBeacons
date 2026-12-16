package core.values;

import core.elements.MeasureValue;

/**
 * Scalar measurement value associating a numeric reading with its physical unit
 * (e.g. {@code °C}, {@code PSU}, {@code NTU}).
 */
public class ScalarValue implements MeasureValue {
    private double value;
    private String unit;

    /**
     * Creates a new scalar value.
     *
     * @param value numeric reading
     * @param unit  physical unit string
     */
    public ScalarValue(double value, String unit) {
        this.value = value;
        this.unit = unit;
    }

    /**
     * Returns the numeric measurement value.
     *
     * @return measured value
     */
    public double getValue() {
        return value;
    }

    /**
     * Updates the numeric measurement value.
     *
     * @param value new value
     */
    public void setValue(double value) {
        this.value = value;
    }

    /**
     * Returns the physical unit associated with the reading.
     *
     * @return unit string
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Updates the physical unit associated with the reading.
     *
     * @param unit new unit string
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }
}
