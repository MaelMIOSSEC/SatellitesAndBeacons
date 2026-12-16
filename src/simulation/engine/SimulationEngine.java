package simulation.engine;

import core.common.Position;
import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;
import core.elements.BoardElement;
import core.elements.Satellite;
import core.exceptions.PositionInvalidException;
import core.movements.StationaryMovement;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * UI-independent simulation engine managing the {@link Board}, entities, simulation clock,
 * movement trails, and step execution.
 */
public class SimulationEngine {
    private static final int MAX_TRAIL_LENGTH = 90;
    private static final int RANDOM_DIRECTION_FLIP_BOUND = 300;

    private final Random random;
    private final List<SimulationListener> listeners = new CopyOnWriteArrayList<>();
    private final Map<BoardElement, List<Position>> trails = new IdentityHashMap<>();

    private Board board;
    private List<Beacon> beacons;
    private List<Satellite> satellites;
    private double elapsedSeconds;

    /**
     * Creates a simulation engine initialized with the default scenario and a new random generator.
     */
    public SimulationEngine() {
        this(new Random());
    }

    /**
     * Creates a simulation engine initialized with the default scenario using the given random source.
     *
     * @param random random number generator used for scenario creation and direction flips
     */
    public SimulationEngine(Random random) {
        this.random = Objects.requireNonNull(random, "random must not be null");
        loadScenario(ScenarioFactory.createDefaultScenario(this.random));
    }

    /**
     * Registers a listener to receive simulation lifecycle notifications.
     *
     * @param listener listener to add (ignored if {@code null})
     */
    public void addListener(SimulationListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Unregisters a previously added listener.
     *
     * @param listener listener to remove
     */
    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    /**
     * Advances the simulation by {@code dt} seconds.
     *
     * @param dt time step in seconds (must be positive)
     */
    public void step(double dt) {
        if (dt <= 0) {
            return;
        }
        try {
            double nextElapsed = elapsedSeconds + dt;
            for (Beacon beacon : beacons) {
                if (beacon.getState() instanceof CollectingState && random.nextInt(RANDOM_DIRECTION_FLIP_BOUND) == 0) {
                    beacon.setSpeed(-beacon.getSpeed());
                }

                beacon.getState().update(beacon, dt, board, nextElapsed);

                recordTrailPoint(beacon);
            }
            for (Satellite satellite : satellites) {
                satellite.move(dt, board);
                recordTrailPoint(satellite);
            }
            elapsedSeconds = nextElapsed;
            for (SimulationListener listener : listeners) {
                listener.onSimulationStepped();
            }
        } catch (PositionInvalidException exception) {
            for (SimulationListener listener : listeners) {
                listener.onPositionInvalid(exception);
            }
        }
    }

    /**
     * Resets the simulation to a fresh default scenario and notifies listeners.
     */
    public void reset() {
        loadScenario(ScenarioFactory.createDefaultScenario(random));
        for (SimulationListener listener : listeners) {
            listener.onSimulationReset();
        }
    }

    /**
     * Returns the active simulation board.
     *
     * @return current board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns an unmodifiable view of all beacons currently in the simulation.
     *
     * @return unmodifiable list of beacons
     */
    public List<Beacon> getBeacons() {
        return Collections.unmodifiableList(beacons);
    }

    /**
     * Returns an unmodifiable view of all satellites currently in the simulation.
     *
     * @return unmodifiable list of satellites
     */
    public List<Satellite> getSatellites() {
        return Collections.unmodifiableList(satellites);
    }

    /**
     * Returns the total elapsed simulation time in seconds.
     *
     * @return elapsed seconds
     */
    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    /**
     * Counts the number of beacons currently moving (ascending, descending, or collecting with non-zero velocity).
     *
     * @return number of moving beacons
     */
    public int countMovingBeacons() {
        int count = 0;
        for (Beacon beacon : beacons) {
            BeaconState state = beacon.getState();
            if (state instanceof AscendingState || state instanceof TopDownState) {
                count++;
            } else if (state instanceof CollectingState
                    && !(beacon.getMovementStrategy() instanceof StationaryMovement)
                    && beacon.getSpeed() != 0.0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns an unmodifiable list of recent positions recorded for the given element.
     *
     * @param element board element whose trail is requested
     * @return unmodifiable position trail, or an empty list if none exists
     */
    public List<Position> getTrail(BoardElement element) {
        List<Position> trail = trails.get(element);
        return trail == null ? Collections.emptyList() : Collections.unmodifiableList(trail);
    }

    private void loadScenario(ScenarioFactory.Scenario scenario) {
        this.board = scenario.board();
        this.beacons = new ArrayList<>(scenario.beacons());
        this.satellites = new ArrayList<>(scenario.satellites());
        this.elapsedSeconds = 0.0;

        trails.clear();
        for (Beacon beacon : beacons) {
            initTrail(beacon);
        }
        for (Satellite satellite : satellites) {
            initTrail(satellite);
        }
    }

    private void initTrail(BoardElement element) {
        List<Position> trail = new ArrayList<>();
        Position position = element.getPosition();
        trail.add(new Position(position.getX(), position.getY()));
        trails.put(element, trail);
    }

    private void recordTrailPoint(BoardElement element) {
        List<Position> trail = trails.computeIfAbsent(element, k -> new ArrayList<>());
        Position position = element.getPosition();
        trail.add(new Position(position.getX(), position.getY()));
        if (trail.size() > MAX_TRAIL_LENGTH) {
            trail.remove(0);
        }
    }
}
