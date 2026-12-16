package simulation.ui.panels;

import core.common.Position;
import core.elements.Beacon;
import core.elements.Board;
import core.elements.Satellite;
import simulation.engine.SimulationEngine;
import simulation.ui.SimulationTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 2D canvas rendering the orbital sky, ocean depth grid, satellites, beacons, and trails.
 */
public class SimulationMapPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int HORIZONTAL_PADDING = 24;
    private static final int VERTICAL_PADDING = 22;
    private static final double SKY_PROPORTION = 0.50;
    private static final double PICK_RADIUS_PX = 24.0;

    /** Simulation engine providing board state, entities, and trails. */
    private final SimulationEngine engine;
    /** Color resolver for rendering each beacon and its trail. */
    private final Function<Beacon, Color> beaconColorProvider;
    /** Supplier returning the currently selected beacon. */
    private final Supplier<Beacon> selectedBeaconSupplier;
    /** Callback invoked when the user selects a beacon on the canvas. */
    private final Consumer<Beacon> onBeaconSelected;
    /** Normalized star coordinates rendered in night mode. */
    private final List<Point> stars = new ArrayList<>();

    /** Whether the sky/ocean theme is currently rendered in day mode. */
    private boolean dayMode;

    /**
     * Creates the interactive 2D simulation canvas.
     *
     * @param engine                 simulation engine supplying entities, board dimensions, and trails
     * @param beaconColorProvider    function mapping each beacon to its display color
     * @param selectedBeaconSupplier supplier returning the currently selected beacon
     * @param onBeaconSelected       callback invoked when the user clicks a beacon on the map
     */
    public SimulationMapPanel(
            SimulationEngine engine,
            Function<Beacon, Color> beaconColorProvider,
            Supplier<Beacon> selectedBeaconSupplier,
            Consumer<Beacon> onBeaconSelected
    ) {
        this.engine = Objects.requireNonNull(engine, "engine must not be null");
        this.beaconColorProvider = Objects.requireNonNull(beaconColorProvider, "beaconColorProvider must not be null");
        this.selectedBeaconSupplier = Objects.requireNonNull(selectedBeaconSupplier, "selectedBeaconSupplier must not be null");
        this.onBeaconSelected = Objects.requireNonNull(onBeaconSelected, "onBeaconSelected must not be null");

        setOpaque(false);
        setPreferredSize(new Dimension(780, 500));
        setMinimumSize(new Dimension(560, 420));

        Random starRandom = new Random(73L);
        for (int i = 0; i < 72; i++) {
            stars.add(new Point(starRandom.nextInt(1000), starRandom.nextInt(1000)));
        }

        MouseAdapter interaction = createMouseInteraction();
        addMouseListener(interaction);
        addMouseMotionListener(interaction);
    }

    private MouseAdapter createMouseInteraction() {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (isSkyControlAt(event.getX(), event.getY())) {
                    dayMode = !dayMode;
                    setToolTipText(skyControlTooltip());
                    repaint();
                    return;
                }
                Beacon nearest = findNearestBeacon(event.getX(), event.getY());
                if (nearest != null) {
                    onBeaconSelected.accept(nearest);
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                boolean overSkyControl = isSkyControlAt(event.getX(), event.getY());
                boolean overBeacon = !overSkyControl && findNearestBeacon(event.getX(), event.getY()) != null;
                setCursor(Cursor.getPredefinedCursor(
                        (overSkyControl || overBeacon) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                setToolTipText(overSkyControl ? skyControlTooltip() : null);
            }
        };
    }

    private String skyControlTooltip() {
        return dayMode
                ? "Cliquer sur le soleil pour repasser en mode nuit"
                : "Cliquer sur la lune pour passer en mode jour";
    }

    private Beacon findNearestBeacon(int mouseX, int mouseY) {
        Beacon nearest = null;
        double nearestDistance = PICK_RADIUS_PX;
        for (Beacon beacon : engine.getBeacons()) {
            Position position = beacon.getPosition();
            double dx = mouseX - screenX(position.getX());
            double dy = mouseY - screenY(position.getY());
            double distance = Math.hypot(dx, dy);
            if (distance < nearestDistance) {
                nearest = beacon;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        g.setColor(SimulationTheme.PANEL);
        g.fill(new RoundRectangle2D.Double(0, 0, width - 1, height - 1, 18, 18));
        g.clip(new RoundRectangle2D.Double(0, 0, width, height, 18, 18));

        int left = HORIZONTAL_PADDING;
        int right = width - HORIZONTAL_PADDING;
        int top = VERTICAL_PADDING;
        int bottom = height - VERTICAL_PADDING;
        int surface = surfaceY();

        drawBackgroundGradients(g, width, height, top, surface, bottom);
        drawSky(g, left, right, top, surface);
        drawOcean(g, left, right, surface, bottom);
        drawSatellites(g, top, surface);
        drawBeacons(g);
        drawMapLabels(g, left, right, surface);

        g.setClip(null);
        g.setColor(SimulationTheme.BORDER);
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 2, height - 2, 18, 18));
        g.dispose();
    }

    private void drawBackgroundGradients(Graphics2D g, int width, int height, int top, int surface, int bottom) {
        if (dayMode) {
            g.setPaint(new GradientPaint(0, top, new Color(91, 166, 207),
                    0, surface, new Color(181, 220, 226)));
        } else {
            g.setPaint(new GradientPaint(0, top, new Color(14, 29, 49),
                    0, surface, new Color(29, 50, 76)));
        }
        g.fillRect(0, 0, width, surface + 1);

        g.setPaint(dayMode
                ? new GradientPaint(0, surface, new Color(29, 132, 147),
                0, bottom, new Color(14, 65, 84))
                : new GradientPaint(0, surface, new Color(17, 91, 105),
                0, bottom, new Color(10, 45, 60)));
        g.fillRect(0, surface, width, height - surface);
    }

    private void drawSky(Graphics2D g, int left, int right, int top, int surface) {
        int skyHeight = Math.max(1, surface - top - 36);
        if (!dayMode) {
            for (int i = 0; i < stars.size(); i++) {
                Point star = stars.get(i);
                int x = left + star.x * (right - left) / 1000;
                int y = top + 18 + star.y * skyHeight / 1000;
                int radius = i % 11 == 0 ? 2 : 1;
                int alpha = 100 + (i * 37) % 130;
                g.setColor(new Color(218, 234, 255, alpha));
                g.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2 + 1, radius * 2 + 1));
                if (i % 13 == 0) {
                    g.draw(new Line2D.Double(x - 3, y, x + 3, y));
                    g.draw(new Line2D.Double(x, y - 3, x, y + 3));
                }
            }
        }

        g.setColor(dayMode ? new Color(34, 81, 110, 75) : new Color(130, 157, 181, 45));
        g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                1, new float[]{2, 7}, 0));
        for (Satellite satellite : engine.getSatellites()) {
            int y = orbitY(top, surface, satellite);
            g.draw(new Line2D.Double(left + 18, y, right - 16, y));
            if (satellite.getSpeed() > 0) {
                g.draw(new Line2D.Double(right - 21, y - 5, right - 16, y));
                g.draw(new Line2D.Double(right - 21, y + 5, right - 16, y));
            } else if (satellite.getSpeed() < 0) {
                g.draw(new Line2D.Double(left + 23, y - 5, left + 18, y));
                g.draw(new Line2D.Double(left + 23, y + 5, left + 18, y));
            }
        }

        if (dayMode) {
            drawSun(g, skyControlX(), skyControlY());
        } else {
            drawMoon(g, skyControlX(), skyControlY());
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.setColor(dayMode ? new Color(34, 81, 110, 180) : new Color(130, 157, 181, 180));
        g.drawString("ORBITE", left + 2, top + 13);
    }

    private void drawSun(Graphics2D g, int x, int y) {
        g.setColor(new Color(255, 220, 126, 28));
        g.fill(new Ellipse2D.Double(x - 25, y - 25, 50, 50));
        g.setColor(new Color(255, 225, 144, 55));
        g.fill(new Ellipse2D.Double(x - 18, y - 18, 36, 36));
        g.setColor(new Color(255, 222, 125));
        g.setStroke(new BasicStroke(1.5f));
        for (int ray = 0; ray < 8; ray++) {
            double angle = ray * Math.PI / 4;
            g.draw(new Line2D.Double(
                    x + Math.cos(angle) * 13,
                    y + Math.sin(angle) * 13,
                    x + Math.cos(angle) * 17,
                    y + Math.sin(angle) * 17));
        }
        g.setColor(new Color(255, 239, 177));
        g.fill(new Ellipse2D.Double(x - 10, y - 10, 20, 20));
        g.setColor(new Color(255, 250, 225, 190));
        g.fill(new Ellipse2D.Double(x - 6, y - 7, 7, 7));
    }

    private void drawMoon(Graphics2D g, int x, int y) {
        g.setColor(new Color(245, 239, 211, 24));
        g.fill(new Ellipse2D.Double(x - 21, y - 21, 42, 42));
        g.setColor(new Color(245, 239, 211, 45));
        g.fill(new Ellipse2D.Double(x - 15, y - 15, 30, 30));

        Area crescent = new Area(new Ellipse2D.Double(x - 11, y - 11, 22, 22));
        crescent.subtract(new Area(new Ellipse2D.Double(x - 2, y - 13, 22, 22)));
        g.setColor(new Color(255, 247, 215));
        g.fill(crescent);
        g.setColor(new Color(255, 255, 240, 150));
        g.fill(new Ellipse2D.Double(x - 7, y - 7, 3, 3));
    }

    private boolean isSkyControlAt(int x, int y) {
        int dx = x - skyControlX();
        int dy = y - skyControlY();
        return dx * dx + dy * dy <= 24 * 24;
    }

    private int skyControlX() {
        return getWidth() - HORIZONTAL_PADDING - 58;
    }

    private int skyControlY() {
        return VERTICAL_PADDING + 46;
    }

    private void drawOcean(Graphics2D g, int left, int right, int surface, int bottom) {
        g.setColor(new Color(220, 250, 244, 105));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Line2D.Double(0, surface, getWidth(), surface));

        g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                1, new float[]{3, 7}, 0));
        g.setColor(new Color(220, 250, 244, 40));
        Board board = engine.getBoard();
        for (int i = 1; i <= 4; i++) {
            int y = screenY(board.getHeight() * i / 4.0);
            g.draw(new Line2D.Double(left, y, right, y));
        }
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(220, 250, 244, 38));
        for (int i = 1; i < 7; i++) {
            int x = left + (right - left) * i / 7;
            g.draw(new Line2D.Double(x, surface, x, bottom));
        }
    }

    private void drawSatellites(Graphics2D g, int top, int surface) {
        double wrapThreshold = engine.getBoard().getWidth() / 2.0;
        for (Satellite satellite : engine.getSatellites()) {
            Position position = satellite.getPosition();
            int x = screenX(position.getX());
            int y = orbitY(top, surface, satellite);
            List<Position> trail = engine.getTrail(satellite);
            if (trail.size() > 1) {
                g.setStroke(new BasicStroke(1.8f));
                for (int point = 1; point < trail.size(); point++) {
                    Position previous = trail.get(point - 1);
                    Position current = trail.get(point);
                    if (Math.abs(current.getX() - previous.getX()) > wrapThreshold) {
                        continue;
                    }
                    float alpha = 0.08f + 0.60f * point / trail.size();
                    g.setColor(new Color(110, 163, 183, (int) (255 * alpha)));
                    g.draw(new Line2D.Double(screenX(previous.getX()), y, screenX(current.getX()), y));
                }
            }
            drawSatelliteIcon(g, x, y);
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(new Color(218, 228, 238));
            int labelWidth = g.getFontMetrics().stringWidth(satellite.getLabel());
            g.drawString(satellite.getLabel(), x - labelWidth / 2, y + 27);
        }
    }

    private void drawSatelliteIcon(Graphics2D g, int x, int y) {
        Graphics2D sat = (Graphics2D) g.create();
        sat.translate(x, y);
        sat.setColor(new Color(76, 115, 145));
        sat.fillRect(-20, -3, 13, 6);
        sat.fillRect(7, -3, 13, 6);
        sat.setColor(new Color(157, 180, 203));
        sat.fillRoundRect(-5, -4, 10, 8, 2, 2);
        sat.setColor(new Color(224, 232, 241));
        sat.fillRect(-1, -3, 2, 6);
        sat.dispose();
    }

    private void drawBeacons(Graphics2D g) {
        Beacon selectedBeacon = selectedBeaconSupplier.get();
        for (Beacon beacon : engine.getBeacons()) {
            List<Position> trail = engine.getTrail(beacon);
            Color color = beaconColorProvider.apply(beacon);
            if (trail.size() > 1) {
                g.setStroke(new BasicStroke(2.0f));
                for (int i = 1; i < trail.size(); i++) {
                    float alpha = 0.08f + 0.60f * i / trail.size();
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (255 * alpha)));
                    Position previous = trail.get(i - 1);
                    Position current = trail.get(i);
                    g.draw(new Line2D.Double(
                            screenX(previous.getX()), screenY(previous.getY()),
                            screenX(current.getX()), screenY(current.getY())));
                }
            }
            drawBeaconIcon(g, beacon, color, beacon == selectedBeacon);
        }
    }

    private void drawBeaconIcon(Graphics2D g, Beacon beacon, Color color, boolean selected) {
        Position position = beacon.getPosition();
        int x = screenX(position.getX());
        int y = screenY(position.getY());

        if (selected) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
            g.fill(new Ellipse2D.Double(x - 18, y - 18, 36, 36));
            g.setColor(color);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new Ellipse2D.Double(x - 13, y - 13, 26, 26));
        }

        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(7, 34, 49, 220));
        g.draw(new Line2D.Double(x, y - 5, x, y - 15));
        g.draw(new Line2D.Double(x - 5, y - 11, x + 5, y - 11));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.draw(new Line2D.Double(x, y - 5, x, y - 15));
        g.draw(new Line2D.Double(x - 5, y - 11, x + 5, y - 11));
        g.fill(new Ellipse2D.Double(x - 2, y - 19, 4, 4));

        g.setColor(new Color(7, 34, 49, 230));
        g.fillRoundRect(x - 9, y - 6, 18, 11, 5, 5);
        g.setColor(color);
        g.fillRoundRect(x - 7, y - 5, 14, 8, 4, 4);
        g.setColor(new Color(255, 255, 255, 210));
        g.fillRoundRect(x - 4, y - 4, 3, 3, 2, 2);

        Path2D keel = new Path2D.Double();
        keel.moveTo(x - 5, y + 3);
        keel.lineTo(x + 5, y + 3);
        keel.lineTo(x, y + 9);
        keel.closePath();
        g.setColor(new Color(7, 34, 49, 230));
        g.fill(keel);

        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 135));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Arc2D.Double(x - 13, y + 1, 26, 10, 205, 130, Arc2D.OPEN));

        String name = beacon.getLabel();
        Font labelFont = new Font("SansSerif", Font.BOLD, 10);
        g.setFont(labelFont);
        int textWidth = g.getFontMetrics(labelFont).stringWidth(name);
        g.setColor(selected ? color : new Color(236, 244, 246));
        g.drawString(name, x - textWidth / 2, y + 25);
    }

    private void drawMapLabels(Graphics2D g, int left, int right, int surface) {
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.setColor(new Color(237, 255, 247, 185));
        g.drawString("0 m", left + 2, surface - 5);
        Board board = engine.getBoard();
        for (int i = 1; i <= 4; i++) {
            double depth = board.getHeight() * i / 4.0;
            int y = screenY(depth);
            g.drawString(String.format(Locale.FRANCE, "%.0f m", depth), left + 2, y - 5);
        }
        g.setColor(new Color(228, 244, 240, 170));
        g.drawString("ZONE OCÉANIQUE", right - 112, surface + 20);
    }

    private int screenX(double x) {
        int usableWidth = getWidth() - HORIZONTAL_PADDING * 2;
        return HORIZONTAL_PADDING + (int) Math.round(x / engine.getBoard().getWidth() * usableWidth);
    }

    private int screenY(double y) {
        int top = surfaceY();
        int bottom = getHeight() - VERTICAL_PADDING - 28;
        return top + (int) Math.round(y / engine.getBoard().getHeight() * (bottom - top));
    }

    private int orbitY(int top, int surface, Satellite satellite) {
        int margin = 20;
        double relativeY = satellite.getPosition().getY() / engine.getBoard().getHeight();
        return top + margin + (int) Math.round(relativeY * (surface - top - margin * 2));
    }

    private int surfaceY() {
        return VERTICAL_PADDING + (int) ((getHeight() - VERTICAL_PADDING * 2) * SKY_PROPORTION);
    }
}
