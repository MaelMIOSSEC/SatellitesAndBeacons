package core.elements;

/**
 * State interface for the {@link Beacon} lifecycle (State design pattern).
 * Each implementation encapsulates the behavior and transition rules for one operational phase.
 */
public interface BeaconState {
    /**
     * Update the state of the beacon based on the current state and the time delta.
     * Can switch the state of the beacon to another state if needed.
     *
     * @param beacon      the beacon to update
     * @param dt          the time delta since the last update
     * @param board       the simulation board
     * @param nextElapsed the total elapsed simulation time after this step
     */
    void update(Beacon beacon, double dt, Board board, double nextElapsed);
}
