package simulation.engine;

import core.common.Position;
import core.elements.*;
import core.movements.HorizontalMovement;
import core.movements.SinusoidalMovement;
import core.movements.StationaryMovement;
import core.movements.VerticalMovement;
import core.sensors.OceanCurrentSensor;
import core.sensors.SalinitySensor;
import core.sensors.TemperatureSensor;
import core.sensors.TurbiditySensor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Factory creating the default simulation scenario (board, beacons, and satellites).
 */
public final class ScenarioFactory {
    /** Default horizontal width of the simulation board. */
    public static final int DEFAULT_BOARD_WIDTH = 120;
    /** Default vertical height (maximum depth) of the simulation board. */
    public static final int DEFAULT_BOARD_HEIGHT = 60;
    /** Default orbital speed magnitude for generated satellites (units per second). */
    public static final double DEFAULT_SATELLITE_SPEED = 1.5;

    private static final int DEFAULT_SATELLITE_COUNT = 4;
    private static final int MIN_ORBIT_SPACING = 11;
    private static final int MAX_ORBIT_ATTEMPTS = 200;

    private ScenarioFactory() {
    }

    /**
     * Immutable bundle containing all elements of a freshly created scenario.
     *
     * @param board      initialized simulation board
     * @param beacons    deployed beacons in the scenario
     * @param satellites orbiting satellites in the scenario
     */
    public record Scenario(Board board, List<Beacon> beacons, List<Satellite> satellites) {
    }

    /**
     * Builds the default oceanographic campaign scenario.
     *
     * @param random random generator used to place satellite orbits
     * @return the initialized scenario
     */
    public static Scenario createDefaultScenario(Random random) {
        List<Beacon> beacons = createDefaultBeacons();
        List<Satellite> satellites = createDefaultSatellites(random);

        List<BoardElement> elements = new ArrayList<>();
        elements.addAll(beacons);
        elements.addAll(satellites);

        Board board = new Board(DEFAULT_BOARD_WIDTH, DEFAULT_BOARD_HEIGHT, elements, Collections.emptyList());
        return new Scenario(board, beacons, satellites);
    }

    /**
     * Creates the initial set of beacons with varied movement strategies and sensors.
     *
     * @return list of initialized beacons
     */
    public static List<Beacon> createDefaultBeacons() {
        List<Beacon> result = new ArrayList<>();
        result.add(new Beacon(
                "B-01",
                new Position(13, 12),
                new HorizontalMovement(),
                1.8,
                sensors(new TemperatureSensor("Température"), new OceanCurrentSensor("Courant"))
        ));
        result.add(new Beacon(
                "B-02",
                new Position(36, 27),
                new SinusoidalMovement(4.0, 0.12),
                1.35,
                sensors(new TemperatureSensor("Température"), new SalinitySensor("Salinité"))
        ));
        result.add(new Beacon(
                "B-03",
                new Position(65, 43),
                new VerticalMovement(),
                -0.34,
                sensors(new TurbiditySensor("Turbidité"), new OceanCurrentSensor("Courant"))
        ));
        result.add(new Beacon(
                "B-04",
                new Position(87, 18),
                new StationaryMovement(),
                0,
                sensors(new SalinitySensor("Salinité"))
        ));
        result.add(new Beacon(
                "B-05",
                new Position(109, 35),
                new HorizontalMovement(),
                -1.5,
                sensors(new TemperatureSensor("Température"), new TurbiditySensor("Turbidité"))
        ));
        return result;
    }

    /**
     * Creates the initial set of orbiting satellites with spaced orbital altitudes.
     *
     * @param random random generator used for orbital levels and initial positions
     * @return list of initialized satellites
     */
    public static List<Satellite> createDefaultSatellites(Random random) {
        List<Satellite> result = new ArrayList<>();
        List<Integer> orbitLevels = new ArrayList<>();

        for (int i = 0; i < DEFAULT_SATELLITE_COUNT; i++) {
            int orbitLevel = pickOrbitLevel(random, orbitLevels);
            orbitLevels.add(orbitLevel);

            double x = 12 + random.nextInt(97);
            result.add(new Satellite(
                    String.format("SAT-%02d", i + 1),
                    new Position(x, orbitLevel),
                    new HorizontalMovement(),
                    -DEFAULT_SATELLITE_SPEED,
                    true
            ));
        }

        int orbitLevel = pickOrbitLevel(random, orbitLevels);
        orbitLevels.add(orbitLevel);

        double x = 12 + random.nextInt(97);
        result.add(new Satellite(
                String.format("SAT-%02d", 5),
                new Position(x, orbitLevel),
                new StationaryMovement(),
                -DEFAULT_SATELLITE_SPEED,
                true
        ));
        Satellite.resetNextSatelliteNumber(result.size() + 1);
        return result;
    }

    private static int pickOrbitLevel(Random random, List<Integer> existingLevels) {
        for (int attempt = 0; attempt < MAX_ORBIT_ATTEMPTS; attempt++) {
            int candidate = 5 + random.nextInt(51);
            boolean separated = true;
            for (int existing : existingLevels) {
                if (Math.abs(candidate - existing) < MIN_ORBIT_SPACING) {
                    separated = false;
                    break;
                }
            }
            if (separated) {
                return candidate;
            }
        }
        // Fallback evenly spaced level if random attempts are exhausted
        return 5 + (existingLevels.size() * MIN_ORBIT_SPACING) % 51;
    }

    private static List<Sensor> sensors(Sensor... sensors) {
        List<Sensor> result = new ArrayList<>();
        Collections.addAll(result, sensors);
        return result;
    }
}
