package simulation.ui.panels;

import core.common.Position;
import core.elements.Beacon;
import core.elements.Board;
import core.elements.Satellite;
import core.states.TransmittingState;
import simulation.engine.SimulationEngine;
import simulation.ui.SimulationTheme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.io.Serial;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 2D canvas rendering the sky/orbit layer, ocean depth area, satellites, beacons,
 * movement trails, and active data-transfer links.
 */
public class SimulationMapPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int PADDING = 20;
    private static final double SKY_PROPORTION = 0.48;
    private static final double PICK_RADIUS_PX = 22.0;

    /** Simulation engine providing board state, entities, and trails. */
    private final SimulationEngine engine;
    /** Color resolver for rendering each beacon and its trail. */
    private final Function<Beacon, Color> beaconColorProvider;
    /** Supplier returning the currently selected beacon. */
    private final Supplier<Beacon> selectedBeaconSupplier;
    /** Callback invoked when the user selects a beacon on the canvas. */
    private final Consumer<Beacon> onBeaconSelected;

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

        setBackground(SimulationTheme.SURFACE);
        setBorder(BorderFactory.createLineBorder(SimulationTheme.BORDER));
        setPreferredSize(new Dimension(760, 500));
        setMinimumSize(new Dimension(520, 380));

        MouseAdapter interaction = createMouseInteraction();
        addMouseListener(interaction);
        addMouseMotionListener(interaction);
    }

    private MouseAdapter createMouseInteraction() {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                Beacon nearest = findNearestBeacon(event.getX(), event.getY());
                if (nearest != null) {
                    onBeaconSelected.accept(nearest);
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                boolean overBeacon = findNearestBeacon(event.getX(), event.getY()) != null;
                setCursor(Cursor.getPredefinedCursor(overBeacon ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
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

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int left = PADDING;
        int right = width - PADDING;
        int top = PADDING;
        int surface = surfaceY();

        drawBackground(g, width, height, left, right, top, surface);
        drawTransmissions(g, top, surface);
        drawSatellites(g, top, surface);
        drawBeacons(g);

        g.dispose();
    }

    private void drawBackground(Graphics2D g, int width, int height, int left, int right, int top, int surface) {
        g.setColor(SimulationTheme.SKY);
        g.fillRect(0, 0, width, surface);

        g.setColor(SimulationTheme.OCEAN);
        g.fillRect(0, surface, width, height - surface);

        // Orbit reference lines
        g.setColor(new Color(148, 163, 184, 90));
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{3, 6}, 0));
        for (Satellite satellite : engine.getSatellites()) {
            int y = orbitY(top, surface, satellite);
            g.draw(new Line2D.Double(left, y, right, y));
        }

        // Depth reference lines and labels
        Board board = engine.getBoard();
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g.setColor(new Color(255, 255, 255, 55));
        for (int i = 1; i <= 4; i++) {
            double depth = board.getHeight() * i / 4.0;
            int y = screenY(depth);
            g.draw(new Line2D.Double(left, y, right, y));
            g.setColor(new Color(255, 255, 255, 190));
            g.drawString(String.format(Locale.FRANCE, "%.0f m", depth), left + 2, y - 4);
            g.setColor(new Color(255, 255, 255, 55));
        }

        // Sea surface line
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(30, 64, 120));
        g.draw(new Line2D.Double(0, surface, width, surface));
        g.setColor(SimulationTheme.MUTED);
        g.drawString("0 m (Surface)", left + 2, surface - 5);
    }

    private void drawSatellites(Graphics2D g, int top, int surface) {
        Board board = engine.getBoard();
        double wrapThreshold = board.getWidth() / 2.0;
        double pixelsPerUnit = (getWidth() - PADDING * 2.0) / board.getWidth();

        for (Satellite satellite : engine.getSatellites()) {
            Position position = satellite.getPosition();
            int x = screenX(position.getX());
            int y = orbitY(top, surface, satellite);
            boolean available = satellite.getAvailable();

            // Trail
            List<Position> trail = engine.getTrail(satellite);
            if (trail.size() > 1) {
                g.setStroke(new BasicStroke(1.5f));
                for (int i = 1; i < trail.size(); i++) {
                    Position previous = trail.get(i - 1);
                    Position current = trail.get(i);
                    if (Math.abs(current.getX() - previous.getX()) > wrapThreshold) {
                        continue;
                    }
                    int alpha = 25 + 110 * i / trail.size();
                    g.setColor(new Color(100, 116, 139, alpha));
                    g.draw(new Line2D.Double(screenX(previous.getX()), y, screenX(current.getX()), y));
                }
            }

            // Communication range marker on the sea surface
            int rangePx = (int) Math.round(satellite.getCommunicationRange() * pixelsPerUnit);
            g.setStroke(new BasicStroke(2f));
            g.setColor(available ? new Color(37, 99, 235, 90) : new Color(245, 158, 11, 160));
            g.draw(new Line2D.Double(x - rangePx, surface, x + rangePx, surface));

            drawSatelliteIcon(g, x, y, available);

            // Label + received measures count
            int received = satellite.getMeasures().size();
            String caption = received > 0
                    ? satellite.getLabel() + " (" + received + ")"
                    : satellite.getLabel();
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(available ? SimulationTheme.TEXT : SimulationTheme.TRANSMIT.darker());
            int textWidth = g.getFontMetrics().stringWidth(caption);
            g.drawString(caption, x - textWidth / 2, y + 20);
        }
    }

    private void drawSatelliteIcon(Graphics2D g, int x, int y, boolean available) {
        g.setColor(available ? new Color(71, 85, 105) : SimulationTheme.TRANSMIT);
        g.fillRect(x - 18, y - 3, 11, 6);
        g.fillRect(x + 7, y - 3, 11, 6);
        g.setColor(available ? new Color(30, 41, 59) : new Color(180, 83, 9));
        g.fillRoundRect(x - 6, y - 5, 12, 10, 3, 3);
    }

    private void drawTransmissions(Graphics2D g, int top, int surface) {
        for (Beacon beacon : engine.getBeacons()) {
            if (!(beacon.getState() instanceof TransmittingState transmitting)) {
                continue;
            }
            Satellite target = transmitting.getTargetSatellite();
            if (target == null) {
                continue;
            }

            int bx = screenX(beacon.getPosition().getX());
            int by = screenY(beacon.getPosition().getY()) - 10;
            int sx = screenX(target.getPosition().getX());
            int sy = orbitY(top, surface, target) + 5;

            // Soft outer glow + crisp dashed link between beacon and satellite
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(245, 158, 11, 70));
            g.draw(new Line2D.Double(bx, by, sx, sy));

            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[]{6f, 5f}, 0f));
            g.setColor(SimulationTheme.TRANSMIT);
            g.draw(new Line2D.Double(bx, by, sx, sy));

            // Endpoint highlights
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new Ellipse2D.Double(bx - 5, by - 5, 10, 10));
            g.draw(new Ellipse2D.Double(sx - 5, sy - 5, 10, 10));
        }
    }

    private void drawBeacons(Graphics2D g) {
        Beacon selectedBeacon = selectedBeaconSupplier.get();
        for (Beacon beacon : engine.getBeacons()) {
            Color color = beaconColorProvider.apply(beacon);
            List<Position> trail = engine.getTrail(beacon);
            if (trail.size() > 1) {
                g.setStroke(new BasicStroke(1.8f));
                for (int i = 1; i < trail.size(); i++) {
                    int alpha = 30 + 160 * i / trail.size();
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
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
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(x - 13, y - 13, 26, 26));
        }

        // Antenna
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.draw(new Line2D.Double(x, y - 5, x, y - 13));
        g.fill(new Ellipse2D.Double(x - 2, y - 15, 4, 4));

        // Body
        g.setColor(new Color(15, 23, 42, 200));
        g.fillRoundRect(x - 9, y - 6, 18, 12, 6, 6);
        g.setColor(color);
        g.fillRoundRect(x - 7, y - 4, 14, 8, 4, 4);

        // Label
        String name = beacon.getLabel();
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        int textWidth = g.getFontMetrics().stringWidth(name);
        g.setColor(Color.WHITE);
        g.drawString(name, x - textWidth / 2, y + 20);
    }

    private int screenX(double x) {
        int usableWidth = getWidth() - PADDING * 2;
        return PADDING + (int) Math.round(x / engine.getBoard().getWidth() * usableWidth);
    }

    private int screenY(double y) {
        int top = surfaceY();
        int bottom = getHeight() - PADDING - 24;
        return top + (int) Math.round(y / engine.getBoard().getHeight() * (bottom - top));
    }

    private int orbitY(int top, int surface, Satellite satellite) {
        int margin = 20;
        double relativeY = satellite.getPosition().getY() / engine.getBoard().getHeight();
        return top + margin + (int) Math.round(relativeY * (surface - top - margin * 2));
    }

    private int surfaceY() {
        return PADDING + (int) ((getHeight() - PADDING * 2) * SKY_PROPORTION);
    }
}
