package simulation.ui;

import core.common.Direction;
import core.common.Position;
import core.elements.BeaconState;
import core.elements.MeasureValue;
import core.movements.HorizontalMovement;
import core.movements.MovementStrategy;
import core.movements.SinusoidalMovement;
import core.movements.VerticalMovement;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;
import core.states.TransmittingState;
import core.values.CurrentValue;
import core.values.ScalarValue;

import java.util.Locale;

/**
 * Formatting helpers translating domain objects into French display strings for the UI.
 */
public final class SimulationFormatter {

    private SimulationFormatter() {
    }

    public static String formatTime(double seconds) {
        int total = Math.max(0, (int) seconds);
        return String.format("%02d:%02d", total / 60, total % 60);
    }

    public static String formatPosition(Position position) {
        if (position == null) {
            return "—";
        }
        return String.format(Locale.FRANCE, "%.1f · %.1f", position.getX(), position.getY());
    }

    public static String formatSpeedMultiplier(double multiplier) {
        return String.format(Locale.FRANCE, "%.1f×", multiplier);
    }

    public static String formatMeasureCount(int count) {
        return count + (count == 1 ? " mesure" : " mesures");
    }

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

    public static String stateName(BeaconState state) {
        if (state instanceof CollectingState) {
            return "Exploration & collecte";
        }
        if (state instanceof AscendingState) {
            return "Remontée en surface";
        }
        if (state instanceof TransmittingState) {
            return "Transmission satellite";
        }
        if (state instanceof TopDownState) {
            return "Redescente en profondeur";
        }
        return "Inactif";
    }
}
