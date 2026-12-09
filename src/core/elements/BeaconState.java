package core.elements;

public interface BeaconState {
    /**
     * Update the state of the beacon based on the current state and the time delta.
     * Can switch the state of the beacon to another state if needed.
     *
     * @param beacon the beacon to update
     * @param dt     the time delta since the last update
     */
    void update(Beacon beacon, double dt, Board board, double nextElapsed);
}
