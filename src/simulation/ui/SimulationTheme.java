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
    public static final Color BACKGROUND = new Color(9, 20, 33);
    public static final Color PANEL = new Color(16, 34, 51);
    public static final Color BORDER = new Color(35, 57, 75);
    public static final Color TEXT = new Color(237, 245, 249);
    public static final Color MUTED = new Color(145, 167, 183);
    public static final Color TEAL = new Color(88, 225, 209);
    public static final Color GOLD = new Color(255, 197, 108);
    public static final Color SATELLITE_ACCENT = new Color(151, 184, 255);
    public static final Color SECONDARY_BUTTON_BG = new Color(27, 47, 65);
    public static final Color ROW_SELECTED_BG = new Color(25, 45, 69);
    public static final Color PROGRESS_TRACK_BG = new Color(28, 45, 65);

    public static final Color[] BEACON_COLORS = {
            new Color(255, 190, 105),
            new Color(103, 224, 211),
            new Color(140, 180, 255),
            new Color(225, 151, 255),
            new Color(255, 133, 151)
    };

    private SimulationTheme() {
    }

    public static Color beaconColorForIndex(int index) {
        return BEACON_COLORS[Math.floorMod(index, BEACON_COLORS.length)];
    }

    public static String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel result = new JLabel(text);
        result.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        result.setForeground(color);
        result.setAlignmentX(Component.LEFT_ALIGNMENT);
        return result;
    }

    public static JLabel valueLabel(String text) {
        return label(text, 12, TEXT, false);
    }

    public static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setBackground(primary ? TEAL : SECONDARY_BUTTON_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
