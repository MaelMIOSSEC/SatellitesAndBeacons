package simulation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Centralized color palette, typography, and Swing widget styling helpers for the dashboard.
 */
public final class SimulationTheme {
    /** Main window background color. */
    public static final Color BACKGROUND = new Color(9, 20, 33);
    /** Elevated card and panel surface color. */
    public static final Color PANEL = new Color(16, 34, 51);
    /** Subtle panel and divider border color. */
    public static final Color BORDER = new Color(35, 57, 75);
    /** Primary high-contrast foreground text color. */
    public static final Color TEXT = new Color(237, 245, 249);
    /** Secondary muted text color for captions and metadata. */
    public static final Color MUTED = new Color(145, 167, 183);
    /** Primary teal accent color for active states and primary actions. */
    public static final Color TEAL = new Color(88, 225, 209);
    /** Warm gold accent color for highlights and progress indicators. */
    public static final Color GOLD = new Color(255, 197, 108);
    /** Accent color representing satellite metrics and icons. */
    public static final Color SATELLITE_ACCENT = new Color(151, 184, 255);
    /** Background color for secondary action buttons and table headers. */
    public static final Color SECONDARY_BUTTON_BG = new Color(27, 47, 65);
    /** Background color for the currently selected beacon row. */
    public static final Color ROW_SELECTED_BG = new Color(25, 45, 69);
    /** Background track color for memory capacity progress bars. */
    public static final Color PROGRESS_TRACK_BG = new Color(28, 45, 65);

    /** Palette cycled through when assigning distinct accent colors to beacons. */
    public static final Color[] BEACON_COLORS = {
            new Color(255, 190, 105),
            new Color(103, 224, 211),
            new Color(140, 180, 255),
            new Color(225, 151, 255),
            new Color(255, 133, 151)
    };

    private SimulationTheme() {
    }

    /**
     * Returns the palette color assigned to a beacon index, wrapping around {@link #BEACON_COLORS}.
     *
     * @param index zero-based beacon index
     * @return corresponding beacon accent color
     */
    public static Color beaconColorForIndex(int index) {
        return BEACON_COLORS[Math.floorMod(index, BEACON_COLORS.length)];
    }

    /**
     * Converts a {@link Color} into a lowercase hexadecimal CSS string (e.g. {@code "#58e1d1"}).
     *
     * @param color color to format
     * @return hexadecimal RGB string
     */
    public static String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    /**
     * Creates a left-aligned {@link JLabel} styled with the dashboard font and color palette.
     *
     * @param text  label text
     * @param size  font size in points
     * @param color text foreground color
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
     * Applies consistent primary or secondary dashboard styling to a {@link JButton}.
     *
     * @param button  button to style
     * @param primary {@code true} for high-emphasis teal style, {@code false} for secondary style
     */
    public static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setBackground(primary ? TEAL : SECONDARY_BUTTON_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
