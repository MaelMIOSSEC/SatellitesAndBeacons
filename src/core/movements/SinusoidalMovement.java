package core.movements;

import core.common.Position;

/**
 * Sinusoidal movement strategy advancing horizontally along {@code X} while oscillating
 * vertically around an initial depth ({@code baseY}) with a configured amplitude and frequency.
 */
public class SinusoidalMovement implements MovementStrategy {
    /**
     * wave height (units)
     */
    private final double amplitude;

    /**
     * oscillations per second
     */
    private final double frequency;

    /**
     * Central line, memorized on the first call
     */
    private Double baseY = null;

    /**
     * Cumulated time since the start of the movement (in seconds)
     */
    private double elapsed = 0;

    /**
     * Constructor for SinusoidalMovement.
     *
     * @param amplitude the amplitude of the sinusoidal movement (units)
     * @param frequency the frequency of the sinusoidal movement (oscillations per second)
     */
    public SinusoidalMovement(double amplitude, double frequency) {
        this.amplitude = amplitude;
        this.frequency = frequency;
    }

    /**
     * Returns the vertical oscillation amplitude.
     *
     * @return wave amplitude in board units
     */
    public double getAmplitude() {
        return amplitude;
    }

    /**
     * Returns the oscillation frequency.
     *
     * @return frequency in oscillations per second
     */
    public double getFrequency() {
        return frequency;
    }

    /**
     * Returns the reference depth around which the entity oscillates.
     *
     * @return baseline {@code Y} coordinate, or {@code null} before the first step
     */
    public Double getBaseY() {
        return baseY;
    }

    /**
     * Sets the reference depth for the oscillation.
     *
     * @param baseY baseline {@code Y} coordinate
     */
    public void setBaseY(Double baseY) {
        this.baseY = baseY;
    }

    /**
     * Returns the elapsed movement duration used to compute the sine phase.
     *
     * @return elapsed time in seconds
     */
    public double getElapsed() {
        return elapsed;
    }

    /**
     * Sets the elapsed movement duration for the sine phase.
     *
     * @param elapsed elapsed time in seconds
     */
    public void setElapsed(double elapsed) {
        this.elapsed = elapsed;
    }

    @Override
    public Position nextPosition(Position current, double timeStep, double speedX) {
        if (baseY == null) {
            baseY = current.getY();
        }
        elapsed += timeStep;

        double newX = current.getX() + speedX * timeStep;
        double newY = baseY + amplitude * Math.sin(2 * Math.PI * frequency * elapsed);

        return new Position(newX, newY);
    }
}