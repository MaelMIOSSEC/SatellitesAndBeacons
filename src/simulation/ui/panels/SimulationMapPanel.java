package simulation.ui.panels;

import core.common.Position;
import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Board;
import core.elements.BoardElement;
import core.elements.Satellite;
import core.elements.Sensor;
import core.states.AscendingState;
import core.states.TopDownState;
import core.states.TransmittingState;
import simulation.engine.SimulationEngine;
import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.Point;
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
 * Interactive 2D canvas rendering the orbital sky, ocean depth profile, satellites with coverage cones,
 * beacons with live state indicators and memory gauges, animated data-transfer links, a compact legend,
 * and rich hover tooltips.
 */
public class SimulationMapPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int PADDING = 20;
    private static final double SKY_PROPORTION = 0.47;
    private static final double PICK_RADIUS_PX = 24.0;

    /** Simulation engine providing board state, entities, elapsed time, and trails. */
    private final SimulationEngine engine;
    /** Color resolver for rendering each beacon and its trail. */
    private final Function<Beacon, Color> beaconColorProvider;
    /** Supplier returning the currently selected beacon. */
    private final Supplier<Beacon> selectedBeaconSupplier;
    /** Callback invoked when the user selects a beacon on the canvas. */
    private final Consumer<Beacon> onBeaconSelected;

    /** Entity currently hovered by the mouse cursor, or {@code null}. */
    private BoardElement hoveredElement;
    /** Normalized star coordinates rendered in night mode. */
    private final List<Point> stars = new ArrayList<>();
    /** Whether the sky/ocean canvas is currently rendered in day mode ({@code true}) or night mode ({@code false}). */
    private boolean dayMode = true;
    /** Whether the mouse is currently hovering over the sun/moon toggle. */
    private boolean hoveringSkyControl;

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
        setPreferredSize(new Dimension(780, 540));
        setMinimumSize(new Dimension(540, 400));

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
                boolean overSky = isSkyControlAt(event.getX(), event.getY());
                Beacon beacon = overSky ? null : findNearestBeacon(event.getX(), event.getY());
                Satellite satellite = (overSky || beacon != null) ? null : findNearestSatellite(event.getX(), event.getY());
                BoardElement target = beacon != null ? beacon : satellite;

                if (target != hoveredElement || overSky != hoveringSkyControl) {
                    hoveredElement = target;
                    hoveringSkyControl = overSky;
                    repaint();
                }

                setCursor(Cursor.getPredefinedCursor((overSky || beacon != null) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                if (overSky) {
                    setToolTipText(skyControlTooltip());
                } else if (beacon != null) {
                    setToolTipText(buildBeaconTooltip(beacon));
                } else if (satellite != null) {
                    setToolTipText(buildSatelliteTooltip(satellite));
                } else {
                    setToolTipText(null);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (hoveredElement != null || hoveringSkyControl) {
                    hoveredElement = null;
                    hoveringSkyControl = false;
                    repaint();
                }
                setToolTipText(null);
            }
        };
    }

    private String skyControlTooltip() {
        return dayMode
                ? "Cliquer sur le soleil pour passer en mode nuit"
                : "Cliquer sur la lune pour repasser en mode jour";
    }

    private boolean isSkyControlAt(int x, int y) {
        int dx = x - skyControlX();
        int dy = y - skyControlY();
        return dx * dx + dy * dy <= 24 * 24;
    }

    private int skyControlX() {
        return getWidth() - PADDING - 38;
    }

    private int skyControlY() {
        return PADDING + 48;
    }

    private Beacon findNearestBeacon(int mouseX, int mouseY) {
        Beacon nearest = null;
        double nearestDistance = PICK_RADIUS_PX;
        for (Beacon beacon : engine.getBeacons()) {
            Position position = beacon.getPosition();
            double distance = Math.hypot(mouseX - screenX(position.getX()), mouseY - screenY(position.getY()));
            if (distance < nearestDistance) {
                nearest = beacon;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private Satellite findNearestSatellite(int mouseX, int mouseY) {
        Satellite nearest = null;
        double nearestDistance = PICK_RADIUS_PX;
        int top = PADDING;
        int surface = surfaceY();
        for (Satellite satellite : engine.getSatellites()) {
            int sx = screenX(satellite.getPosition().getX());
            int sy = orbitY(top, surface, satellite);
            double distance = Math.hypot(mouseX - sx, mouseY - sy);
            if (distance < nearestDistance) {
                nearest = satellite;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private String buildBeaconTooltip(Beacon beacon) {
        StringBuilder sensorsText = new StringBuilder();
        for (Sensor sensor : beacon.getSensors()) {
            if (!sensorsText.isEmpty()) {
                sensorsText.append(", ");
            }
            sensorsText.append(sensor.getLabel());
        }
        return "<html><div style='padding:2px 4px'>"
                + "<b>" + beacon.getLabel() + "</b> · " + SimulationFormatter.shortMovementName(beacon.getMovementStrategy())
                + "<br>État : <b>" + SimulationFormatter.stateName(beacon.getState()) + "</b>"
                + "<br>Position : " + SimulationFormatter.formatPosition(beacon.getPosition())
                + "<br>Mémoire : " + beacon.getMeasures().size() + " / " + beacon.getCapacity()
                + "<br>Capteurs : " + (sensorsText.isEmpty() ? "Aucun" : sensorsText)
                + "</div></html>";
    }

    private String buildSatelliteTooltip(Satellite satellite) {
        boolean geo = SimulationFormatter.isGeostationary(satellite);
        String status;
        if (!satellite.getAvailable()) {
            status = "Occupé (transfert en cours)";
        } else if (satellite.isFull()) {
            status = "Plein (ignoré jusqu'au prochain tour)";
        } else {
            status = "Disponible";
        }
        return "<html><div style='padding:2px 4px'>"
                + "<b>" + satellite.getLabel() + "</b> · " + (geo ? "Géostationnaire" : "En orbite")
                + "<br>Statut : <b>" + status + "</b>"
                + "<br>Portée : ±" + String.format(Locale.FRANCE, "%.1f", satellite.getCommunicationRange())
                + "<br>Mémoire : " + satellite.getMeasures().size() + " / " + satellite.getCapacity()
                + "</div></html>";
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int left = PADDING;
        int right = width - PADDING;
        int top = PADDING;
        int surface = surfaceY();

        // Subtle 1px Revolut card drop shadow
        g.setColor(SimulationTheme.CARD_SHADOW);
        g.fill(new RoundRectangle2D.Double(0.5, 1.5, width - 1, height - 2,
                SimulationTheme.CARD_RADIUS, SimulationTheme.CARD_RADIUS));

        g.clip(new RoundRectangle2D.Double(1, 1, width - 2, height - 3,
                SimulationTheme.CARD_RADIUS, SimulationTheme.CARD_RADIUS));

        drawBackground(g, width, height, left, right, top, surface);
        drawSatelliteCoverage(g, top, surface);
        drawTransmissions(g, top, surface);
        drawSatellites(g, top, surface);
        drawBeacons(g);
        drawLegend(g, width);

        g.setClip(null);
        g.setStroke(new BasicStroke(1f));
        g.setColor(SimulationTheme.BORDER);
        g.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 2, height - 3,
                SimulationTheme.CARD_RADIUS, SimulationTheme.CARD_RADIUS));

        g.dispose();
    }

    private void drawBackground(Graphics2D g, int width, int height, int left, int right, int top, int surface) {
        // Sky gradient (day or Revolut dark night)
        if (dayMode) {
            g.setPaint(new GradientPaint(0, 0, new Color(218, 235, 252), 0, surface, SimulationTheme.SKY_TOP));
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(10, 16, 31), 0, surface, new Color(22, 35, 59)));
        }
        g.fillRect(0, 0, width, surface);

        // Stars in night mode
        if (!dayMode) {
            int skyHeight = Math.max(1, surface - top - 28);
            for (int i = 0; i < stars.size(); i++) {
                Point star = stars.get(i);
                int sx = left + star.x * (right - left) / 1000;
                int sy = top + 14 + star.y * skyHeight / 1000;
                int radius = i % 11 == 0 ? 2 : 1;
                int alpha = 100 + (i * 37) % 135;
                g.setColor(new Color(226, 238, 255, alpha));
                g.fill(new Ellipse2D.Double(sx - radius, sy - radius, radius * 2, radius * 2));
                if (i % 13 == 0) {
                    g.setStroke(new BasicStroke(0.9f));
                    g.draw(new Line2D.Double(sx - 3.5, sy, sx + 3.5, sy));
                    g.draw(new Line2D.Double(sx, sy - 3.5, sx, sy + 3.5));
                }
            }
        }

        // Clickable Sun (day) or Crescent Moon (night)
        if (dayMode) {
            drawSun(g, skyControlX(), skyControlY());
        } else {
            drawMoon(g, skyControlX(), skyControlY());
        }

        // Ocean depth gradient
        if (dayMode) {
            g.setPaint(new GradientPaint(0, surface, SimulationTheme.OCEAN_TOP, 0, height, SimulationTheme.OCEAN_BOTTOM));
        } else {
            g.setPaint(new GradientPaint(0, surface, new Color(9, 54, 94), 0, height, new Color(5, 28, 54)));
        }
        g.fillRect(0, surface, width, height - surface);

        // Subtle orbital tracks for moving satellites
        g.setColor(dayMode ? new Color(100, 116, 139, 75) : new Color(148, 163, 184, 52));
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{3f, 6f}, 0f));
        for (Satellite satellite : engine.getSatellites()) {
            if (SimulationFormatter.isGeostationary(satellite)) {
                continue;
            }
            int y = orbitY(top, surface, satellite);
            g.draw(new Line2D.Double(left, y, right, y));
        }

        // Depth reference lines and labels
        Board board = engine.getBoard();
        g.setFont(new Font(SimulationTheme.FONT_SANS, Font.PLAIN, 10));
        for (int i = 1; i <= 4; i++) {
            double depth = board.getHeight() * i / 4.0;
            int y = screenY(depth);
            g.setColor(new Color(255, 255, 255, 40));
            g.draw(new Line2D.Double(left, y, right, y));
            g.setColor(new Color(226, 232, 240, 195));
            g.drawString(String.format(Locale.FRANCE, "%.0f m", depth), left + 2, y - 4);
        }

        // Subtle zone captions
        g.setFont(new Font(SimulationTheme.FONT_SANS, Font.BOLD, 10));
        g.setColor(dayMode ? SimulationTheme.MUTED : new Color(148, 163, 184, 210));
        g.drawString("ORBITE", left + 2, top + 4);

        // Sea surface horizon
        g.setStroke(new BasicStroke(2f));
        g.setColor(dayMode ? new Color(11, 70, 128) : new Color(56, 139, 209, 160));
        g.draw(new Line2D.Double(0, surface, width, surface));
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(186, 230, 253, dayMode ? 130 : 90));
        g.draw(new Line2D.Double(0, surface + 1, width, surface + 1));

        g.setFont(new Font(SimulationTheme.FONT_SANS, Font.BOLD, 10));
        g.setColor(dayMode ? SimulationTheme.TEXT_SECONDARY : new Color(203, 213, 225, 215));
        g.drawString("0 m · Surface", left + 2, surface - 6);
    }

    private void drawSun(Graphics2D g, int x, int y) {
        if (hoveringSkyControl) {
            g.setColor(new Color(245, 158, 11, 35));
            g.fill(new Ellipse2D.Double(x - 27, y - 27, 54, 54));
        }
        g.setColor(new Color(251, 191, 36, 40));
        g.fill(new Ellipse2D.Double(x - 23, y - 23, 46, 46));
        g.setColor(new Color(251, 191, 36, 75));
        g.fill(new Ellipse2D.Double(x - 16, y - 16, 32, 32));
        g.setColor(new Color(245, 158, 11));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int ray = 0; ray < 8; ray++) {
            double angle = ray * Math.PI / 4;
            g.draw(new Line2D.Double(
                    x + Math.cos(angle) * 12.5,
                    y + Math.sin(angle) * 12.5,
                    x + Math.cos(angle) * 16.5,
                    y + Math.sin(angle) * 16.5));
        }
        g.setColor(new Color(253, 224, 71));
        g.fill(new Ellipse2D.Double(x - 9.5, y - 9.5, 19, 19));
        g.setColor(new Color(255, 251, 235, 200));
        g.fill(new Ellipse2D.Double(x - 5.5, y - 6.5, 6, 6));
    }

    private void drawMoon(Graphics2D g, int x, int y) {
        if (hoveringSkyControl) {
            g.setColor(new Color(254, 243, 199, 32));
            g.fill(new Ellipse2D.Double(x - 26, y - 26, 52, 52));
        }
        g.setColor(new Color(245, 239, 211, 24));
        g.fill(new Ellipse2D.Double(x - 21, y - 21, 42, 42));
        g.setColor(new Color(245, 239, 211, 48));
        g.fill(new Ellipse2D.Double(x - 15, y - 15, 30, 30));

        Area crescent = new Area(new Ellipse2D.Double(x - 10.5, y - 10.5, 21, 21));
        crescent.subtract(new Area(new Ellipse2D.Double(x - 2, y - 12.5, 21, 21)));
        g.setColor(new Color(255, 247, 215));
        g.fill(crescent);
        g.setColor(new Color(255, 255, 245, 170));
        g.fill(new Ellipse2D.Double(x - 6.5, y - 6.5, 3, 3));
    }

    private void drawSatelliteCoverage(Graphics2D g, int top, int surface) {
        Board board = engine.getBoard();
        double pixelsPerUnit = (getWidth() - PADDING * 2.0) / board.getWidth();

        for (Satellite satellite : engine.getSatellites()) {
            int x = screenX(satellite.getPosition().getX());
            int y = orbitY(top, surface, satellite);
            int rangePx = (int) Math.round(satellite.getCommunicationRange() * pixelsPerUnit);
            boolean available = satellite.getAvailable();
            boolean full = satellite.isFull();

            if (available && full) {
                continue;
            }

            // Soft coverage cone from satellite down to sea surface
            Path2D cone = new Path2D.Double();
            cone.moveTo(x - 6, y + 6);
            cone.lineTo(x + 6, y + 6);
            cone.lineTo(x + rangePx, surface);
            cone.lineTo(x - rangePx, surface);
            cone.closePath();

            Color base = available
                    ? (dayMode ? SimulationTheme.ACCENT : new Color(82, 139, 255))
                    : SimulationTheme.STATE_TRANSMITTING;
            int coneAlpha = hoveredElement == satellite ? 42 : (available ? (dayMode ? 16 : 26) : 34);
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), coneAlpha));
            g.fill(cone);

            // Crisp range bracket along the surface
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), available ? 115 : 210));
            g.draw(new Line2D.Double(x - rangePx, surface, x + rangePx, surface));
        }
    }

    private void drawTransmissions(Graphics2D g, int top, int surface) {
        double elapsed = engine.getElapsedSeconds();
        float dashPhase = (float) ((elapsed * 32.0) % 12.0);

        for (Beacon beacon : engine.getBeacons()) {
            if (!(beacon.getState() instanceof TransmittingState transmitting)) {
                continue;
            }
            Satellite target = transmitting.getTargetSatellite();
            if (target == null) {
                continue;
            }

            int bx = screenX(beacon.getPosition().getX());
            int by = screenY(beacon.getPosition().getY()) - 12;
            int sx = screenX(target.getPosition().getX());
            int sy = orbitY(top, surface, target) + 6;

            // Soft outer glow
            g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(230, 96, 44, 52));
            g.draw(new Line2D.Double(bx, by, sx, sy));

            // Animated dashed link flowing upward from beacon to satellite
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[]{7f, 5f}, dashPhase));
            g.setColor(SimulationTheme.STATE_TRANSMITTING);
            g.draw(new Line2D.Double(bx, by, sx, sy));

            // Animated data-packet pulses travelling upward along the beam
            for (int p = 0; p < 3; p++) {
                double t = (elapsed * 0.9 + p / 3.0) % 1.0;
                double px = bx + (sx - bx) * t;
                double py = by + (sy - by) * t;
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
                g.setColor(SimulationTheme.STATE_TRANSMITTING);
                g.setStroke(new BasicStroke(1.2f));
                g.draw(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
            }

            // Midpoint transmission pill
            int mx = (bx + sx) / 2;
            int my = (by + sy) / 2;
            String badge = "⇄ " + beacon.getLabel() + " → " + target.getLabel();
            Font badgeFont = new Font(SimulationTheme.FONT_SANS, Font.BOLD, 10);
            g.setFont(badgeFont);
            FontMetrics fm = g.getFontMetrics();
            int pillW = fm.stringWidth(badge) + 14;
            int pillH = 20;
            g.setColor(new Color(255, 255, 255, 242));
            g.fill(new RoundRectangle2D.Double(mx - pillW / 2.0, my - pillH / 2.0, pillW, pillH, pillH, pillH));
            g.setColor(SimulationTheme.softTint(SimulationTheme.STATE_TRANSMITTING));
            g.fill(new RoundRectangle2D.Double(mx - pillW / 2.0, my - pillH / 2.0, pillW, pillH, pillH, pillH));
            g.setStroke(new BasicStroke(1f));
            g.setColor(SimulationTheme.softBorder(SimulationTheme.STATE_TRANSMITTING));
            g.draw(new RoundRectangle2D.Double(mx - pillW / 2.0, my - pillH / 2.0, pillW, pillH, pillH, pillH));
            g.setColor(SimulationTheme.STATE_TRANSMITTING);
            g.drawString(badge, mx - fm.stringWidth(badge) / 2, my + 4);
        }
    }

    private void drawSatellites(Graphics2D g, int top, int surface) {
        double wrapThreshold = engine.getBoard().getWidth() / 2.0;

        for (Satellite satellite : engine.getSatellites()) {
            Position position = satellite.getPosition();
            int x = screenX(position.getX());
            int y = orbitY(top, surface, satellite);
            boolean available = satellite.getAvailable();
            boolean geo = SimulationFormatter.isGeostationary(satellite);

            // Orbital trail (for non-geostationary satellites)
            if (!geo) {
                List<Position> trail = engine.getTrail(satellite);
                if (trail.size() > 1) {
                    g.setStroke(new BasicStroke(1.5f));
                    for (int i = 1; i < trail.size(); i++) {
                        Position previous = trail.get(i - 1);
                        Position current = trail.get(i);
                        if (Math.abs(current.getX() - previous.getX()) > wrapThreshold) {
                            continue;
                        }
                        int alpha = 20 + 100 * i / trail.size();
                        g.setColor(new Color(100, 116, 139, alpha));
                        g.draw(new Line2D.Double(screenX(previous.getX()), y, screenX(current.getX()), y));
                    }
                }
            }

            if (hoveredElement == satellite) {
                g.setColor(new Color(37, 99, 235, 35));
                g.fill(new Ellipse2D.Double(x - 24, y - 16, 48, 32));
            }

            drawSatelliteIcon(g, x, y, available, satellite.isFull(), geo);
            drawSatelliteLabel(g, x, y, satellite, available, geo);
        }
    }

    private void drawSatelliteIcon(Graphics2D g, int x, int y, boolean available, boolean full, boolean geo) {
        Color panelColor = !available
                ? SimulationTheme.STATE_TRANSMITTING
                : (full ? SimulationTheme.MUTED : SimulationTheme.ACCENT);
        Color panelStroke = !available
                ? new Color(165, 58, 18)
                : (full ? SimulationTheme.TEXT_SECONDARY : new Color(0, 78, 162));
        Color bodyColor = !available ? new Color(154, 52, 18) : SimulationTheme.BTN_PRIMARY;

        // Solar panels with subtle cell lines
        g.setColor(panelColor);
        g.fillRoundRect(x - 21, y - 4, 13, 8, 2, 2);
        g.fillRoundRect(x + 8, y - 4, 13, 8, 2, 2);
        g.setStroke(new BasicStroke(1f));
        g.setColor(panelStroke);
        g.drawRoundRect(x - 21, y - 4, 13, 8, 2, 2);
        g.drawRoundRect(x + 8, y - 4, 13, 8, 2, 2);
        g.setColor(new Color(255, 255, 255, 110));
        g.drawLine(x - 15, y - 4, x - 15, y + 4);
        g.drawLine(x + 14, y - 4, x + 14, y + 4);

        // Connector arms
        g.setColor(new Color(100, 116, 139));
        g.drawLine(x - 8, y, x - 6, y);
        g.drawLine(x + 6, y, x + 8, y);

        // Central satellite body
        g.setColor(bodyColor);
        g.fillRoundRect(x - 6, y - 6, 12, 12, 4, 4);
        g.setColor(new Color(226, 232, 240, 140));
        g.drawRoundRect(x - 6, y - 6, 12, 12, 4, 4);

        // Downward parabolic dish
        g.setStroke(new BasicStroke(1.4f));
        g.setColor(new Color(71, 85, 105));
        g.draw(new Arc2D.Double(x - 4, y + 4, 8, 5, 200, 140, Arc2D.OPEN));

        // Status LED dot on body (green = available, orange = transmitting, coral = full)
        Color ledColor = !available
                ? new Color(253, 186, 116)
                : (full ? SimulationTheme.CORAL : SimulationTheme.STATE_COLLECTING);
        g.setColor(ledColor);
        g.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));

        // Geostationary diamond marker above body
        if (geo) {
            Path2D diamond = new Path2D.Double();
            diamond.moveTo(x, y - 14);
            diamond.lineTo(x + 3.5, y - 10.5);
            diamond.lineTo(x, y - 7);
            diamond.lineTo(x - 3.5, y - 10.5);
            diamond.closePath();
            g.setColor(SimulationTheme.GEO_ACCENT);
            g.fill(diamond);
        }
    }

    private void drawSatelliteLabel(Graphics2D g, int x, int y, Satellite satellite, boolean available, boolean geo) {
        int received = satellite.getMeasures().size();
        StringBuilder caption = new StringBuilder(satellite.getLabel());
        if (geo) {
            caption.append(" · GÉO");
        }
        if (received > 0) {
            caption.append(" (").append(received).append(")");
        }

        String text = caption.toString();
        Font font = new Font(SimulationTheme.FONT_SANS, Font.BOLD, 10);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int pillW = fm.stringWidth(text) + 12;
        int pillH = 17;
        int pillY = y + 12;

        g.setColor(dayMode ? new Color(255, 255, 255, 235) : new Color(19, 23, 34, 225));
        g.fill(new RoundRectangle2D.Double(x - pillW / 2.0, pillY, pillW, pillH, pillH, pillH));
        g.setStroke(new BasicStroke(1f));
        Color borderColor = !available
                ? SimulationTheme.softBorder(SimulationTheme.STATE_TRANSMITTING)
                : (geo ? SimulationTheme.softBorder(SimulationTheme.GEO_ACCENT)
                : (dayMode ? SimulationTheme.BORDER_STRONG : new Color(255, 255, 255, 38)));
        g.setColor(borderColor);
        g.draw(new RoundRectangle2D.Double(x - pillW / 2.0, pillY, pillW, pillH, pillH, pillH));

        g.setColor(!available
                ? (dayMode ? SimulationTheme.STATE_TRANSMITTING : new Color(244, 116, 65))
                : (geo ? (dayMode ? SimulationTheme.GEO_ACCENT : new Color(167, 139, 250))
                : (dayMode ? SimulationTheme.TEXT : new Color(245, 247, 251))));
        g.drawString(text, x - fm.stringWidth(text) / 2, pillY + 12);
    }

    private void drawBeacons(Graphics2D g) {
        Beacon selectedBeacon = selectedBeaconSupplier.get();
        for (Beacon beacon : engine.getBeacons()) {
            Color color = beaconColorProvider.apply(beacon);
            List<Position> trail = engine.getTrail(beacon);
            if (trail.size() > 1) {
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 1; i < trail.size(); i++) {
                    int alpha = 25 + 155 * i / trail.size();
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                    Position previous = trail.get(i - 1);
                    Position current = trail.get(i);
                    g.draw(new Line2D.Double(
                            screenX(previous.getX()), screenY(previous.getY()),
                            screenX(current.getX()), screenY(current.getY())));
                }
            }
            drawBeaconIcon(g, beacon, color, beacon == selectedBeacon, beacon == hoveredElement);
        }
    }

    private void drawBeaconIcon(Graphics2D g, Beacon beacon, Color color, boolean selected, boolean hovered) {
        Position position = beacon.getPosition();
        int x = screenX(position.getX());
        int y = screenY(position.getY());
        BeaconState state = beacon.getState();
        Color stateColor = SimulationTheme.stateColor(state);

        // Selection or hover halo
        if (selected) {
            g.setColor(new Color(255, 255, 255, 42));
            g.fill(new Ellipse2D.Double(x - 18, y - 18, 36, 36));
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(x - 14, y - 14, 28, 28));
        } else if (hovered) {
            g.setColor(new Color(255, 255, 255, 110));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new Ellipse2D.Double(x - 13, y - 13, 26, 26));
        }

        // State-specific visual cues (radio waves when surfaced, chevrons when ascending/descending)
        drawBeaconStateCue(g, x, y, state, stateColor);

        // Antenna mast with contrast outline
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(15, 23, 42, 200));
        g.draw(new Line2D.Double(x, y - 5, x, y - 13));
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.draw(new Line2D.Double(x, y - 5, x, y - 13));
        g.setColor(stateColor);
        g.fill(new Ellipse2D.Double(x - 2.5, y - 16, 5, 5));

        // Buoy body with high-contrast rim and highlight
        g.setColor(new Color(15, 23, 42, 220));
        g.fillRoundRect(x - 10, y - 6, 20, 12, 7, 7);
        g.setColor(color);
        g.fillRoundRect(x - 8, y - 4, 16, 8, 5, 5);
        g.setColor(new Color(255, 255, 255, 170));
        g.fillRoundRect(x - 5, y - 3, 5, 2, 2, 2);

        // Small underside sensor pod
        g.setColor(new Color(15, 23, 42, 210));
        g.fillRoundRect(x - 4, y + 5, 8, 3, 2, 2);

        // Label + live mini memory progress bar
        String name = beacon.getLabel();
        g.setFont(new Font(SimulationTheme.FONT_SANS, Font.BOLD, 10));
        int textWidth = g.getFontMetrics().stringWidth(name);
        g.setColor(Color.WHITE);
        g.drawString(name, x - textWidth / 2, y + 20);

        int barW = 28;
        int barH = 4;
        int barX = x - barW / 2;
        int barY = y + 23;
        int capacity = Math.max(1, beacon.getCapacity());
        double ratio = Math.min(1.0, (double) beacon.getMeasures().size() / capacity);

        g.setColor(new Color(15, 23, 42, 160));
        g.fillRoundRect(barX, barY, barW, barH, 2, 2);
        int fillW = (int) Math.round(barW * ratio);
        if (fillW > 0) {
            g.setColor(stateColor);
            g.fillRoundRect(barX, barY, fillW, barH, 2, 2);
        }
    }

    private void drawBeaconStateCue(Graphics2D g, int x, int y, BeaconState state, Color stateColor) {
        if (state instanceof AscendingState) {
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(stateColor);
            g.draw(new Line2D.Double(x - 4, y - 19, x, y - 23));
            g.draw(new Line2D.Double(x, y - 23, x + 4, y - 19));
        } else if (state instanceof TopDownState) {
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(stateColor);
            g.draw(new Line2D.Double(x - 4, y + 10, x, y + 14));
            g.draw(new Line2D.Double(x, y + 14, x + 4, y + 10));
        } else if (state instanceof TransmittingState) {
            double pulse = (engine.getElapsedSeconds() * 1.6) % 1.0;
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int wave = 0; wave < 2; wave++) {
                double phase = (pulse + wave * 0.5) % 1.0;
                double radius = 6 + phase * 11;
                int alpha = (int) (210 * (1.0 - phase));
                g.setColor(new Color(stateColor.getRed(), stateColor.getGreen(), stateColor.getBlue(), alpha));
                g.draw(new Arc2D.Double(x - radius, y - 14 - radius, radius * 2, radius * 2, 35, 110, Arc2D.OPEN));
            }
        }
    }

    private void drawLegend(Graphics2D g, int width) {
        String[] labels = {"Collecte", "Remontée", "Attente", "Transfert", "Descente"};
        Color[] colors = {
                SimulationTheme.STATE_COLLECTING,
                SimulationTheme.STATE_ASCENDING,
                SimulationTheme.STATE_WAITING,
                SimulationTheme.STATE_TRANSMITTING,
                SimulationTheme.STATE_DESCENDING
        };

        Font font = new Font(SimulationTheme.FONT_SANS, Font.PLAIN, 10);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();

        int contentW = 0;
        for (String label : labels) {
            contentW += 12 + fm.stringWidth(label) + 12;
        }
        int pillW = contentW + 8;
        int pillH = 24;
        int pillX = width - PADDING - pillW;
        int pillY = 10;

        g.setColor(dayMode ? new Color(255, 255, 255, 238) : new Color(19, 23, 34, 225));
        g.fill(new RoundRectangle2D.Double(pillX, pillY, pillW, pillH, pillH, pillH));
        g.setStroke(new BasicStroke(1f));
        g.setColor(dayMode ? SimulationTheme.BORDER_STRONG : new Color(255, 255, 255, 36));
        g.draw(new RoundRectangle2D.Double(pillX, pillY, pillW, pillH, pillH, pillH));

        int cursorX = pillX + 10;
        int centerY = pillY + pillH / 2;
        for (int i = 0; i < labels.length; i++) {
            g.setColor(colors[i]);
            g.fill(new Ellipse2D.Double(cursorX, centerY - 3.5, 7, 7));
            cursorX += 11;
            g.setColor(dayMode ? SimulationTheme.TEXT : new Color(245, 247, 251));
            g.drawString(labels[i], cursorX, centerY + 3);
            cursorX += fm.stringWidth(labels[i]) + 12;
        }
    }

    private int screenX(double x) {
        int usableWidth = getWidth() - PADDING * 2;
        return PADDING + (int) Math.round(x / engine.getBoard().getWidth() * usableWidth);
    }

    private int screenY(double y) {
        int top = surfaceY();
        int bottom = getHeight() - PADDING - 32;
        return top + (int) Math.round(y / engine.getBoard().getHeight() * (bottom - top));
    }

    private int orbitY(int top, int surface, Satellite satellite) {
        int margin = 36;
        double relativeY = satellite.getPosition().getY() / engine.getBoard().getHeight();
        return top + margin + (int) Math.round(relativeY * (surface - top - margin - 24));
    }

    private int surfaceY() {
        return PADDING + (int) ((getHeight() - PADDING * 2) * SKY_PROPORTION);
    }
}
