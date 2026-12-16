package simulation.ui;

import core.common.Direction;
import core.common.Position;
import core.elements.BeaconState;
import core.elements.MeasureValue;
import core.elements.Satellite;
import core.movements.HorizontalMovement;
import core.movements.MovementStrategy;
import core.movements.SinusoidalMovement;
import core.movements.StationaryMovement;
import core.movements.VerticalMovement;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;
import core.states.TransmittingState;
import core.values.CurrentValue;
import core.values.ScalarValue;

import java.util.Locale;

/**
 * Formatting helpers translating domain objects into concise French display strings for the UI.
 */
public final class SimulationFormatter {

    private SimulationFormatter() {
    }

    /**
     * Formats an elapsed duration in seconds as {@code MM:SS}.
     *
     * @param seconds elapsed duration in seconds
     * @return formatted clock string
     */
    public static String formatTime(double seconds) {
        int total = Math.max(0, (int) seconds);
        return String.format("%02d:%02d", total / 60, total % 60);
    }

    /**
     * Formats a 2D position using French decimal formatting.
     *
     * @param position position to format, or {@code null}
     * @return formatted {@code "X · Y"} string, or {@code "—"} if {@code null}
     */
    public static String formatPosition(Position position) {
        if (position == null) {
            return "—";
        }
        return String.format(Locale.FRANCE, "%.1f · %.1f", position.getX(), position.getY());
    }

    /**
     * Formats a simulation speed multiplier (e.g. {@code "1,5×"}).
     *
     * @param multiplier speed multiplier value
     * @return formatted multiplier string
     */
    public static String formatSpeedMultiplier(double multiplier) {
        return String.format(Locale.FRANCE, "%.1f×", multiplier);
    }

    /**
     * Formats a measurement count with proper French singular/plural agreement.
     *
     * @param count number of measures
     * @return formatted count string
     */
    public static String formatMeasureCount(int count) {
        return count + (count <= 1 ? " mesure" : " mesures");
    }

    /**
     * Formats a {@link MeasureValue} into a human-readable French string.
     *
     * @param value measurement value to format
     * @return formatted reading string
     */
    public static String formatMeasureValue(MeasureValue value) {
        if (value instanceof ScalarValue scalar) {
            return String.format(Locale.FRANCE, "%.1f %s", scalar.getValue(), scalar.getUnit());
        }
        if (value instanceof CurrentValue current) {
            return String.format(Locale.FRANCE, "%.2f m/s · %s",
                    current.getSpeed(), directionName(current.getDirection()));
        }
        return "Valeur indisponible";
    }

    /**
     * Translates a cardinal {@link Direction} into French.
     *
     * @param direction cardinal direction, or {@code null}
     * @return localized direction label
     */
    public static String directionName(Direction direction) {
        if (direction == null) {
            return "Inconnue";
        }
        return switch (direction) {
            case NORTH -> "Nord";
            case SOUTH -> "Sud";
            case EAST -> "Est";
            case WEST -> "Ouest";
        };
    }

    /**
     * Returns a French display label describing the given {@link MovementStrategy}.
     *
     * @param strategy movement strategy
     * @return localized movement description
     */
    public static String movementName(MovementStrategy strategy) {
        if (strategy instanceof HorizontalMovement) {
            return "Déplacement horizontal";
        }
        if (strategy instanceof VerticalMovement) {
            return "Déplacement vertical";
        }
        if (strategy instanceof SinusoidalMovement) {
            return "Trajectoire sinusoïdale";
        }
        return "Position stationnaire";
    }

    /**
     * Returns a concise one-word movement label suited for list rows and tooltips.
     *
     * @param strategy movement strategy
     * @return short French movement name
     */
    public static String shortMovementName(MovementStrategy strategy) {
        if (strategy instanceof HorizontalMovement) {
            return "Horizontal";
        }
        if (strategy instanceof VerticalMovement) {
            return "Vertical";
        }
        if (strategy instanceof SinusoidalMovement) {
            return "Sinusoïdal";
        }
        return "Stationnaire";
    }

    /**
     * Returns a French display label describing the given {@link BeaconState}.
     *
     * @param state beacon lifecycle state
     * @return localized state label
     */
    public static String stateName(BeaconState state) {
        if (state instanceof CollectingState) {
            return "Exploration & collecte";
        }
        if (state instanceof AscendingState) {
            return "Remontée en surface";
        }
        if (state instanceof TransmittingState transmitting) {
            if (transmitting.getTargetSatellite() != null) {
                return "Transmission (" + transmitting.getTargetSatellite().getLabel() + ")";
            }
            return "En attente de satellite";
        }
        if (state instanceof TopDownState) {
            return "Redescente en profondeur";
        }
        return "Inactif";
    }

    /**
     * Returns a compact state badge label suited for list items and legends.
     *
     * @param state beacon lifecycle state
     * @return concise French state badge text
     */
    public static String shortStateName(BeaconState state) {
        if (state instanceof CollectingState) {
            return "Collecte";
        }
        if (state instanceof AscendingState) {
            return "Remontée";
        }
        if (state instanceof TransmittingState transmitting) {
            return transmitting.getTargetSatellite() != null ? "Transfert" : "Attente";
        }
        if (state instanceof TopDownState) {
            return "Descente";
        }
        return "Inactif";
    }

    /**
     * Indicates whether the given satellite is geostationary (uses {@link StationaryMovement}).
     *
     * @param satellite satellite to inspect
     * @return {@code true} if the satellite is geostationary
     */
    public static boolean isGeostationary(Satellite satellite) {
        return satellite != null && satellite.getMovementStrategy() instanceof StationaryMovement;
    }
}
