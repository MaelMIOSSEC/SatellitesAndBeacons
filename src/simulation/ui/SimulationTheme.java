package simulation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Centralized light color palette and simple Swing styling helpers for the simulation UI.
 */
public final class SimulationTheme {
    /** Main window background color. */
    public static final Color BACKGROUND = new Color(244, 246, 249);
    /** Panel background color. */
    public static final Color SURFACE = Color.WHITE;
    /** Subtle border color for panels and dividers. */
    public static final Color BORDER = new Color(212, 220, 229);
    /** Primary text color. */
    public static final Color TEXT = new Color(30, 41, 59);
    /** Secondary muted text color for captions and labels. */
    public static final Color MUTED = new Color(100, 116, 139);
    /** Primary blue accent color for buttons and active highlights. */
    public static final Color ACCENT = new Color(37, 99, 235);
    /** Highlight color used for active beacon-to-satellite data transfer links. */
    public static final Color TRANSMIT = new Color(245, 158, 11);
    /** Background highlight for the selected beacon row. */
    public static final Color ROW_SELECTED_BG = new Color(235, 243, 255);
    /** Sky background color on the 2D simulation canvas. */
    public static final Color SKY = new Color(238, 244, 250);
    /** Ocean background color on the 2D simulation canvas. */
    public static final Color OCEAN = new Color(43, 108, 176);

    /** Palette cycled through when assigning distinct colors to beacons. */
    public static final Color[] BEACON_COLORS = {
            new Color(250, 204, 21),
            new Color(52, 211, 153),
            new Color(251, 146, 60),
            new Color(244, 114, 182),
            new Color(192, 132, 252)
    };

    private SimulationTheme() {
    }

    /**
     * Returns the palette color assigned to a beacon index, wrapping around {@link #BEACON_COLORS}.
     *
     * @param index zero-based beacon index
     * @return corresponding beacon color
     */
    public static Color beaconColorForIndex(int index) {
        return BEACON_COLORS[Math.floorMod(index, BEACON_COLORS.length)];
    }

    /**
     * Applies a clean white card style with a subtle border and padding to a panel.
     *
     * @param panel   panel to style
     * @param padding inner padding in pixels
     */
    public static void stylePanel(JPanel panel, int padding) {
        panel.setBackground(SURFACE);
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
    }

    /**
     * Creates a left-aligned {@link JLabel} styled with the dashboard font and color.
     *
     * @param text  label text
     * @param size  font size in points
     * @param color foreground color
     * @param bold  {@code true} for bold text, {@code false} for plain text
     * @return configured label instance
     */
    public static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel result = new JLabel(text);
        result.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        result.setForeground(color);
        result.setAlignmentX(Component.LEFT_ALIGNMENT);
        return result;
    }

    /**
     * Creates a standard body-value {@link JLabel} using {@link #TEXT}.
     *
     * @param text label text
     * @return configured value label
     */
    public static JLabel valueLabel(String text) {
        return label(text, 12, TEXT, false);
    }

    /**
     * Applies consistent primary or secondary styling to a {@link JButton}.
     *
     * @param button  button to style
     * @param primary {@code true} for primary blue accent style, {@code false} for secondary light style
     */
    public static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setBackground(primary ? ACCENT : BACKGROUND);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
