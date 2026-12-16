package core.common;

/**
 * Represents a 2D position on the simulation board using floating-point coordinates.
 */
public class Position {

    private double x;

    private double y;

    /**
     * Creates a new position at the given coordinates.
     *
     * @param x horizontal coordinate on the board
     * @param y vertical coordinate (depth for beacons, orbital level for satellites)
     */
    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the horizontal coordinate.
     *
     * @return the {@code x} coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the vertical coordinate.
     *
     * @return the {@code y} coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Updates the horizontal coordinate.
     *
     * @param x new {@code x} coordinate
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Updates the vertical coordinate.
     *
     * @param y new {@code y} coordinate
     */
    public void setY(double y) {
        this.y = y;
    }
}
