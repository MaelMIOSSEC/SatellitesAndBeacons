package simulation.ui;

import core.elements.BeaconState;
import core.states.AscendingState;
import core.states.CollectingState;
import core.states.TopDownState;
import core.states.TransmittingState;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.Serial;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Revolut-inspired light design system (palette, typography, rounded cards, full-pill buttons,
 * semantic pill badges, and rounded progress bar) for the simulation dashboard.
 */
public final class SimulationTheme {
    /** Global page background ({@code --rev-bg: #f4f5f7}). */
    public static final Color BACKGROUND = new Color(244, 245, 247);
    /** Elevated white card surface ({@code --rev-card: #ffffff}). */
    public static final Color SURFACE = Color.WHITE;
    /** Subtle surface for nested containers and rows ({@code --rev-surface-subtle: #f3f5f8}). */
    public static final Color SURFACE_ALT = new Color(243, 245, 248);
    /** Hover fill for interactive cards ({@code --rev-card-hover: #fafbfd}). */
    public static final Color CARD_HOVER = new Color(250, 251, 253);
    /** Neutral pill fill ({@code --rev-pill: #eaedf2}). */
    public static final Color PILL = new Color(234, 237, 242);
    /** Neutral pill hover fill ({@code --rev-pill-hover: #dfe4ec}). */
    public static final Color PILL_HOVER = new Color(223, 228, 236);
    /** Subtle card border ({@code --rev-border}). */
    public static final Color BORDER = new Color(15, 23, 42, 22);
    /** Stronger border for focus/hover states ({@code --rev-border-strong}). */
    public static final Color BORDER_STRONG = new Color(15, 23, 42, 42);
    /** Subtle 1px drop shadow color under main cards ({@code --rev-card-shadow}). */
    public static final Color CARD_SHADOW = new Color(15, 23, 42, 12);
    /** Progress bar track background ({@code --rev-track: #e6eaf1}). */
    public static final Color TRACK = new Color(230, 234, 241);

    /** Primary near-black ink ({@code --rev-text: #11141a}). */
    public static final Color TEXT = new Color(17, 20, 26);
    /** Secondary ink ({@code --rev-text-secondary: #5c6678}). */
    public static final Color TEXT_SECONDARY = new Color(92, 102, 120);
    /** Muted caption ink ({@code --rev-text-muted: #768092}). */
    public static final Color MUTED = new Color(118, 128, 146);

    /** Primary button fill ({@code --rev-btn-primary-bg: #191c1f}). */
    public static final Color BTN_PRIMARY = new Color(25, 28, 31);
    /** Primary button hover fill ({@code --rev-btn-primary-hover: #000000}). */
    public static final Color BTN_PRIMARY_HOVER = Color.BLACK;

    /** Revolut blue accent ({@code --rev-blue: #0075eb}). */
    public static final Color ACCENT = new Color(0, 117, 235);
    /** Soft blue tint for selected list rows. */
    public static final Color ROW_SELECTED_BG = new Color(238, 246, 255);

    /** Top sky gradient color on the 2D canvas. */
    public static final Color SKY_TOP = new Color(250, 251, 253);
    /** Horizon sky gradient color on the 2D canvas. */
    public static final Color SKY_BOTTOM = new Color(236, 241, 248);
    /** Surface ocean gradient color on the 2D canvas. */
    public static final Color OCEAN_TOP = new Color(11, 86, 152);
    /** Deep ocean gradient color on the 2D canvas. */
    public static final Color OCEAN_BOTTOM = new Color(7, 46, 86);

    /** Revolut mint ({@code --rev-mint: #00a870}) for collecting and available states. */
    public static final Color STATE_COLLECTING = new Color(0, 168, 112);
    /** Revolut blue ({@code --rev-blue: #0075eb}) for ascending state. */
    public static final Color STATE_ASCENDING = new Color(0, 117, 235);
    /** Revolut amber ({@code --chart-category-7: #f59e0b}) for waiting at surface. */
    public static final Color STATE_WAITING = new Color(245, 158, 11);
    /** Revolut orange ({@code --rev-orange: #e6602c}) for active data transmission. */
    public static final Color STATE_TRANSMITTING = new Color(230, 96, 44);
    /** Revolut violet ({@code --chart-category-6: #8b5cf6}) for descending state. */
    public static final Color STATE_DESCENDING = new Color(139, 92, 246);
    /** Revolut coral ({@code --rev-coral: #dc2f54}) for alerts and warnings. */
    public static final Color CORAL = new Color(220, 47, 84);
    /** Violet accent for geostationary satellite tags. */
    public static final Color GEO_ACCENT = new Color(139, 92, 246);

    /** Corner radius in pixels for main cards ({@code 1.25rem = 20px}). */
    public static final int CARD_RADIUS = 20;
    /** Corner radius in pixels for nested cards and interactive rows ({@code 14px}). */
    public static final int ITEM_RADIUS = 14;

    /** Resolved sans-serif font family (prefers Inter when installed). */
    public static final String FONT_SANS = resolveFont("Inter", "SansSerif");
    /** Resolved monospace font family (prefers JetBrains Mono when installed). */
    public static final String FONT_MONO = resolveFont("JetBrains Mono", "Monospaced");

    /** Vibrant Revolut-chart identity colors for beacons (high contrast on ocean blue). */
    public static final Color[] BEACON_COLORS = {
            new Color(251, 191, 36),
            new Color(34, 211, 166),
            new Color(244, 116, 65),
            new Color(235, 73, 104),
            new Color(167, 139, 250)
    };

    private SimulationTheme() {
    }

    private static String resolveFont(String preferred, String fallback) {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        return available.contains(preferred) ? preferred : fallback;
    }

    /**
     * Returns the palette color assigned to a beacon index, wrapping around {@link #BEACON_COLORS}.
     *
     * @param index zero-based beacon index
     * @return corresponding beacon identity color
     */
    public static Color beaconColorForIndex(int index) {
        return BEACON_COLORS[Math.floorMod(index, BEACON_COLORS.length)];
    }

    /**
     * Resolves the semantic accent color representing the given {@link BeaconState}.
     *
     * @param state beacon lifecycle state
     * @return semantic color for badges, progress bars, and canvas indicators
     */
    public static Color stateColor(BeaconState state) {
        if (state instanceof CollectingState) {
            return STATE_COLLECTING;
        }
        if (state instanceof AscendingState) {
            return STATE_ASCENDING;
        }
        if (state instanceof TransmittingState transmitting) {
            return transmitting.getTargetSatellite() != null ? STATE_TRANSMITTING : STATE_WAITING;
        }
        if (state instanceof TopDownState) {
            return STATE_DESCENDING;
        }
        return MUTED;
    }

    /**
     * Creates a Revolut-style soft tinted fill derived from a semantic accent color (~12% opacity on white).
     *
     * @param accent foreground accent color
     * @return soft tinted background color
     */
    public static Color softTint(Color accent) {
        return new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30);
    }

    /**
     * Creates a Revolut-style soft border color derived from a semantic accent color (~28% opacity).
     *
     * @param accent foreground accent color
     * @return soft semantic border color
     */
    public static Color softBorder(Color accent) {
        return new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 74);
    }

    /**
     * Returns a high-contrast foreground text color for light pill badges.
     *
     * @param color base accent color
     * @return readable foreground color on light surfaces
     */
    public static Color textVariant(Color color) {
        if (color.equals(STATE_WAITING)) {
            return new Color(180, 83, 9);
        }
        if (color.equals(MUTED)) {
            return TEXT_SECONDARY;
        }
        return color;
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
        result.setFont(new Font(FONT_SANS, bold ? Font.BOLD : Font.PLAIN, size));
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
     * Revolut-style rounded card panel ({@code .rev-card}) with subtle elevation shadow,
     * anti-aliased fill, and ultra-light 1px border.
     */
    public static class RoundedPanel extends JPanel {
        @Serial
        private static final long serialVersionUID = 1L;

        /** Corner arc diameter in pixels. */
        private final int radius;
        /** Whether to paint a subtle 1px drop shadow beneath the card. */
        private final boolean elevated;
        /** Background fill color. */
        private Color fillColor;
        /** Border stroke color. */
        private Color borderColor;

        /**
         * Creates a rounded card panel with optional soft drop shadow.
         *
         * @param radius      corner radius in pixels
         * @param fillColor   card background color
         * @param borderColor card border color
         * @param padding     inner empty padding in pixels
         */
        public RoundedPanel(int radius, Color fillColor, Color borderColor, int padding) {
            this(radius, fillColor, borderColor, padding, radius >= CARD_RADIUS);
        }

        /**
         * Creates a rounded card panel with explicit shadow control.
         *
         * @param radius      corner radius in pixels
         * @param fillColor   card background color
         * @param borderColor card border color
         * @param padding     inner empty padding in pixels
         * @param elevated    {@code true} to paint a subtle drop shadow under the card
         */
        public RoundedPanel(int radius, Color fillColor, Color borderColor, int padding, boolean elevated) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.elevated = elevated;
            setOpaque(false);
            if (padding > 0) {
                setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
            }
        }

        /**
         * Updates the panel fill and border colors and triggers a repaint.
         *
         * @param fillColor   new background color
         * @param borderColor new border color
         */
        public void setCardColors(Color fillColor, Color borderColor) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int shadowOffset = elevated ? 1 : 0;

            if (elevated) {
                g.setColor(CARD_SHADOW);
                g.fill(new RoundRectangle2D.Double(0.5, 1.5, w - 1, h - 2, radius, radius));
            }

            g.setColor(fillColor);
            g.fill(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1 - shadowOffset, radius, radius));
            g.setColor(borderColor);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2 - shadowOffset, radius, radius));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /**
     * Revolut-style full-pill status badge ({@code rounded-full}) using soft semantic tints.
     */
    public static class PillBadge extends JLabel {
        @Serial
        private static final long serialVersionUID = 1L;

        /** Semantic accent color used for tinting the pill background, border, and text. */
        private Color accent;

        /**
         * Creates a pill badge with initial text and semantic accent color.
         *
         * @param text   initial badge text
         * @param accent semantic accent color
         */
        public PillBadge(String text, Color accent) {
            super(text);
            setOpaque(false);
            setFont(new Font(FONT_SANS, Font.BOLD, 10));
            setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            setBadge(text, accent);
        }

        /**
         * Updates the badge text and semantic color.
         *
         * @param text   new badge text
         * @param accent new semantic accent color
         */
        public void setBadge(String text, Color accent) {
            this.accent = accent;
            setText(text);
            setForeground(textVariant(accent));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = h - 1;
            if (accent.equals(MUTED)) {
                g.setColor(PILL);
                g.fill(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc));
                g.setColor(BORDER);
            } else {
                g.setColor(softTint(accent));
                g.fill(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc));
                g.setColor(softBorder(accent));
            }
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, arc, arc));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /**
     * Revolut-style full-pill button ({@code .rev-btn-primary} in near-black or {@code .rev-pill} in soft gray).
     */
    public static class RoundedButton extends JButton {
        @Serial
        private static final long serialVersionUID = 1L;

        /** Whether this button uses Revolut primary dark pill or secondary light pill styling. */
        private final boolean primary;

        /**
         * Creates a styled full-pill button.
         *
         * @param text    button label
         * @param primary {@code true} for Revolut dark primary pill, {@code false} for secondary gray pill
         */
        public RoundedButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(new Font(FONT_SANS, Font.BOLD, 12));
            setForeground(primary ? Color.WHITE : BTN_PRIMARY);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = h - 1;

            Color fill;
            Color border;
            if (!isEnabled()) {
                fill = SURFACE_ALT;
                border = BORDER;
            } else if (primary) {
                fill = getModel().isRollover() || getModel().isPressed() ? BTN_PRIMARY_HOVER : BTN_PRIMARY;
                border = fill;
            } else {
                boolean hovered = getModel().isRollover() || getModel().isPressed();
                fill = hovered ? PILL_HOVER : PILL;
                border = hovered ? BORDER_STRONG : BORDER;
            }

            g.setColor(fill);
            g.fill(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc));
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, arc, arc));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /**
     * Revolut-style rounded pill progress bar using {@code --rev-track} background.
     */
    public static class RoundedProgressBar extends JComponent {
        @Serial
        private static final long serialVersionUID = 1L;

        /** Maximum progress value. */
        private int maximum = 100;
        /** Current progress value. */
        private int value;
        /** Fill color for the active progress segment. */
        private Color fillColor = STATE_COLLECTING;

        /**
         * Creates a rounded progress bar with a compact 7px height.
         */
        public RoundedProgressBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 7));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        /**
         * Updates the progress bar maximum, current value, and accent fill color.
         *
         * @param value     current value
         * @param maximum   maximum capacity
         * @param fillColor semantic accent color
         */
        public void setProgress(int value, int maximum, Color fillColor) {
            this.maximum = Math.max(1, maximum);
            this.value = Math.max(0, Math.min(value, this.maximum));
            this.fillColor = fillColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g.setColor(TRACK);
            g.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));
            double ratio = (double) value / maximum;
            int fillW = (int) Math.round(w * ratio);
            if (fillW > 0) {
                g.setColor(fillColor);
                g.fill(new RoundRectangle2D.Double(0, 0, Math.max(h, fillW), h, h, h));
            }
            g.dispose();
        }
    }
}
