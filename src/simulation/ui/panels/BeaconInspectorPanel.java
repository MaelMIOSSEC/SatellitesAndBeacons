package simulation.ui.panels;

import core.elements.Beacon;
import core.elements.BeaconState;
import core.elements.Measure;
import core.elements.Satellite;
import core.elements.Sensor;
import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Structured rounded side inspector panel displaying live status rows for all beacons,
 * a detailed telemetry card for the selected beacon, and a live summary of all satellites.
 */
public class BeaconInspectorPanel extends SimulationTheme.RoundedPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Callback invoked when a beacon row is clicked. */
    private final Consumer<Beacon> onBeaconSelected;
    /** Container holding clickable beacon list rows. */
    private final JPanel beaconRows;
    /** Container holding compact satellite status rows. */
    private final JPanel satelliteRows;
    /** Live row widgets indexed by beacon for flicker-free updates. */
    private final Map<Beacon, BeaconRowWidgets> beaconRowWidgets = new IdentityHashMap<>();
    /** Live row widgets indexed by satellite for flicker-free updates. */
    private final Map<Satellite, SatelliteRowWidgets> satelliteRowWidgets = new IdentityHashMap<>();

    /** Section title displaying the total beacon count. */
    private final JLabel beaconsHeader;
    /** Section title displaying the total satellite count. */
    private final JLabel satellitesHeader;
    /** Color dot representing the selected beacon's identity color. */
    private final DotPanel selectedColorDot;
    /** Label displaying the selected beacon's identifier. */
    private final JLabel selectedName;
    /** Pill badge displaying the selected beacon's current lifecycle state. */
    private final SimulationTheme.PillBadge selectedStateBadge;
    /** Label displaying the selected beacon's movement strategy. */
    private final JLabel selectedMovement;
    /** Label displaying the selected beacon's current coordinates. */
    private final JLabel selectedPosition;
    /** Label displaying stored measures against memory capacity. */
    private final JLabel selectedMemory;
    /** Label listing onboard sensor names. */
    private final JLabel selectedSensors;
    /** HTML label showing the latest reading per sensor. */
    private final JLabel selectedMeasures;
    /** Rounded progress bar visualizing memory fill ratio. */
    private final SimulationTheme.RoundedProgressBar memoryBar;
    /** Button opening the full measures table dialog. */
    private final JButton viewDataButton;

    /**
     * Creates the structured inspector panel wired to selection and measures-dialog callbacks.
     *
     * @param onBeaconSelected  callback invoked when the user clicks a beacon row
     * @param onViewAllMeasures callback invoked when the user clicks "Voir toutes les mesures"
     */
    public BeaconInspectorPanel(Consumer<Beacon> onBeaconSelected, Runnable onViewAllMeasures) {
        super(SimulationTheme.CARD_RADIUS, SimulationTheme.SURFACE, SimulationTheme.BORDER, 14);
        this.onBeaconSelected = Objects.requireNonNull(onBeaconSelected, "onBeaconSelected must not be null");
        Objects.requireNonNull(onViewAllMeasures, "onViewAllMeasures must not be null");

        setPreferredSize(new Dimension(350, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        beaconRows = new JPanel();
        beaconRows.setOpaque(false);
        beaconRows.setLayout(new BoxLayout(beaconRows, BoxLayout.Y_AXIS));

        satelliteRows = new JPanel();
        satelliteRows.setOpaque(false);
        satelliteRows.setLayout(new BoxLayout(satelliteRows, BoxLayout.Y_AXIS));

        beaconsHeader = SimulationTheme.label("BALISES", 10, SimulationTheme.MUTED, true);
        satellitesHeader = SimulationTheme.label("SATELLITES", 10, SimulationTheme.MUTED, true);
        selectedColorDot = new DotPanel(SimulationTheme.ACCENT, 11);
        selectedName = SimulationTheme.label("—", 16, SimulationTheme.TEXT, true);
        selectedStateBadge = new SimulationTheme.PillBadge("—", SimulationTheme.MUTED);
        selectedMovement = SimulationTheme.valueLabel("—");
        selectedPosition = SimulationTheme.valueLabel("—");
        selectedMemory = SimulationTheme.valueLabel("0 / 0");
        selectedSensors = SimulationTheme.valueLabel("—");
        selectedMeasures = SimulationTheme.valueLabel("Aucune mesure");
        memoryBar = new SimulationTheme.RoundedProgressBar();
        viewDataButton = new SimulationTheme.RoundedButton("Voir toutes les mesures", false);

        buildLayout(onViewAllMeasures);
    }

    private void buildLayout(Runnable onViewAllMeasures) {
        // 1. Live beacons list
        addSectionItem(beaconsHeader);
        add(Box.createVerticalStrut(7));

        JScrollPane rowsScroll = new JScrollPane(beaconRows);
        rowsScroll.setOpaque(false);
        rowsScroll.getViewport().setOpaque(false);
        rowsScroll.setBorder(BorderFactory.createEmptyBorder());
        rowsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rowsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowsScroll.setPreferredSize(new Dimension(316, 196));
        rowsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 206));
        add(rowsScroll);
        add(Box.createVerticalStrut(10));
        addDivider();
        add(Box.createVerticalStrut(10));

        // 2. Selected beacon details
        addSectionItem(SimulationTheme.label("BALISE SÉLECTIONNÉE", 10, SimulationTheme.MUTED, true));
        add(Box.createVerticalStrut(7));

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        JPanel nameGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        nameGroup.setOpaque(false);
        nameGroup.add(selectedColorDot);
        nameGroup.add(selectedName);
        titleRow.add(nameGroup, BorderLayout.WEST);
        titleRow.add(selectedStateBadge, BorderLayout.EAST);
        addSectionItem(titleRow);

        add(Box.createVerticalStrut(8));
        addSectionItem(detailRow("Déplacement", selectedMovement));
        add(Box.createVerticalStrut(5));
        addSectionItem(detailRow("Position", selectedPosition));
        add(Box.createVerticalStrut(5));
        addSectionItem(detailRow("Mémoire", selectedMemory));
        add(Box.createVerticalStrut(6));
        add(memoryBar);

        add(Box.createVerticalStrut(8));
        addSectionItem(detailRow("Capteurs", selectedSensors));
        add(Box.createVerticalStrut(6));

        SimulationTheme.RoundedPanel readingsBox = new SimulationTheme.RoundedPanel(
                SimulationTheme.ITEM_RADIUS, SimulationTheme.SURFACE_ALT, SimulationTheme.BORDER, 8);
        readingsBox.setLayout(new BorderLayout());
        readingsBox.add(selectedMeasures, BorderLayout.CENTER);
        readingsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        readingsBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        add(readingsBox);

        add(Box.createVerticalStrut(8));
        viewDataButton.addActionListener(event -> onViewAllMeasures.run());
        addSectionItem(viewDataButton);

        add(Box.createVerticalStrut(10));
        addDivider();
        add(Box.createVerticalStrut(10));

        // 3. Compact live satellites overview
        addSectionItem(satellitesHeader);
        add(Box.createVerticalStrut(7));
        JScrollPane satScroll = new JScrollPane(satelliteRows);
        satScroll.setOpaque(false);
        satScroll.getViewport().setOpaque(false);
        satScroll.setBorder(BorderFactory.createEmptyBorder());
        satScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        satScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        satScroll.setPreferredSize(new Dimension(316, 138));
        satScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        add(satScroll);
    }

    /**
     * Rebuilds the clickable list of beacons with live state and memory indicators.
     *
     * @param beacons        list of beacons to display
     * @param selectedBeacon currently selected beacon (highlighted), or {@code null}
     * @param colorProvider  function resolving each beacon's identity color
     */
    public void refreshBeaconList(
            List<Beacon> beacons,
            Beacon selectedBeacon,
            Function<Beacon, Color> colorProvider
    ) {
        beaconsHeader.setText("BALISES (" + beacons.size() + ")");
        beaconRows.removeAll();
        beaconRowWidgets.clear();

        for (int i = 0; i < beacons.size(); i++) {
            Beacon beacon = beacons.get(i);
            boolean selected = beacon == selectedBeacon;
            Color identityColor = colorProvider.apply(beacon);

            Color normalBg = selected ? SimulationTheme.ROW_SELECTED_BG : SimulationTheme.SURFACE;
            Color normalBorder = selected ? SimulationTheme.softBorder(SimulationTheme.ACCENT) : SimulationTheme.BORDER;

            SimulationTheme.RoundedPanel row = new SimulationTheme.RoundedPanel(
                    SimulationTheme.ITEM_RADIUS, normalBg, normalBorder, 0, false);
            row.setLayout(new BorderLayout(8, 0));
            row.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onBeaconSelected.accept(beacon);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!selected) {
                        row.setCardColors(SimulationTheme.CARD_HOVER, SimulationTheme.BORDER_STRONG);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    row.setCardColors(normalBg, normalBorder);
                }
            });

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            left.setOpaque(false);
            left.add(new DotPanel(identityColor, 9));
            left.add(SimulationTheme.label(beacon.getLabel(), 12, SimulationTheme.TEXT, true));
            left.add(SimulationTheme.label(
                    SimulationFormatter.shortMovementName(beacon.getMovementStrategy()),
                    11, SimulationTheme.MUTED, false));

            JLabel memoryLabel = SimulationTheme.label("", 10, SimulationTheme.MUTED, false);
            SimulationTheme.PillBadge stateBadge = new SimulationTheme.PillBadge("", SimulationTheme.MUTED);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            right.setOpaque(false);
            right.add(memoryLabel);
            right.add(stateBadge);

            row.add(left, BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);

            BeaconRowWidgets widgets = new BeaconRowWidgets(memoryLabel, stateBadge);
            beaconRowWidgets.put(beacon, widgets);
            updateBeaconRow(beacon, widgets);

            beaconRows.add(row);
            if (i < beacons.size() - 1) {
                beaconRows.add(Box.createVerticalStrut(4));
            }
        }
        beaconRows.revalidate();
        beaconRows.repaint();
    }

    /**
     * Rebuilds the compact satellite status list.
     *
     * @param satellites list of active satellites in the simulation
     */
    public void refreshSatelliteList(List<Satellite> satellites) {
        satellitesHeader.setText("SATELLITES (" + satellites.size() + ")");
        satelliteRows.removeAll();
        satelliteRowWidgets.clear();

        for (int i = 0; i < satellites.size(); i++) {
            Satellite satellite = satellites.get(i);
            boolean geo = SimulationFormatter.isGeostationary(satellite);

            SimulationTheme.RoundedPanel row = new SimulationTheme.RoundedPanel(
                    12, SimulationTheme.SURFACE_ALT, SimulationTheme.BORDER, 0, false);
            row.setLayout(new BorderLayout(8, 0));
            row.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 27));

            DotPanel statusDot = new DotPanel(SimulationTheme.STATE_COLLECTING, 8);
            JLabel nameLabel = SimulationTheme.label(satellite.getLabel(), 11, SimulationTheme.TEXT, true);
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            left.setOpaque(false);
            left.add(statusDot);
            left.add(nameLabel);
            if (geo) {
                left.add(new SimulationTheme.PillBadge("GÉO", SimulationTheme.GEO_ACCENT));
            }

            JLabel statusLabel = SimulationTheme.label("", 10, SimulationTheme.MUTED, false);
            JLabel countLabel = SimulationTheme.label("", 10, SimulationTheme.TEXT, true);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            right.add(statusLabel);
            right.add(countLabel);

            row.add(left, BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);

            SatelliteRowWidgets widgets = new SatelliteRowWidgets(statusDot, nameLabel, statusLabel, countLabel);
            satelliteRowWidgets.put(satellite, widgets);
            updateSatelliteRow(satellite, widgets);

            satelliteRows.add(row);
            if (i < satellites.size() - 1) {
                satelliteRows.add(Box.createVerticalStrut(3));
            }
        }
        satelliteRows.revalidate();
        satelliteRows.repaint();
    }

    /**
     * Updates all live beacon and satellite row indicators in place without rebuilding components.
     *
     * @param beacons    beacons to refresh
     * @param satellites satellites to refresh
     */
    public void updateLiveIndicators(List<Beacon> beacons, List<Satellite> satellites) {
        for (Beacon beacon : beacons) {
            BeaconRowWidgets widgets = beaconRowWidgets.get(beacon);
            if (widgets != null) {
                updateBeaconRow(beacon, widgets);
            }
        }
        for (Satellite satellite : satellites) {
            SatelliteRowWidgets widgets = satelliteRowWidgets.get(satellite);
            if (widgets != null) {
                updateSatelliteRow(satellite, widgets);
            }
        }
    }

    /**
     * Updates the selected beacon details section.
     *
     * @param beacon      selected beacon to inspect, or {@code null} to clear details
     * @param accentColor identity color applied to the selected beacon indicator dot
     */
    public void updateSelectedBeacon(Beacon beacon, Color accentColor) {
        if (beacon == null) {
            selectedColorDot.setDotColor(SimulationTheme.MUTED);
            selectedName.setText("Aucune");
            selectedStateBadge.setBadge("—", SimulationTheme.MUTED);
            selectedMovement.setText("—");
            selectedPosition.setText("—");
            selectedMemory.setText("0 / 0");
            memoryBar.setProgress(0, 100, SimulationTheme.MUTED);
            selectedSensors.setText("Aucun");
            selectedMeasures.setText("Aucune mesure");
            viewDataButton.setEnabled(false);
            return;
        }

        BeaconState state = beacon.getState();
        Color stateColor = SimulationTheme.stateColor(state);

        viewDataButton.setEnabled(true);
        selectedColorDot.setDotColor(accentColor != null ? accentColor : SimulationTheme.ACCENT);
        selectedName.setText(beacon.getLabel());
        selectedStateBadge.setBadge(SimulationFormatter.stateName(state), stateColor);
        selectedMovement.setText(SimulationFormatter.movementName(beacon.getMovementStrategy()));
        selectedPosition.setText(SimulationFormatter.formatPosition(beacon.getPosition()));

        List<Measure> measures = beacon.getMeasures();
        int capacity = Math.max(0, beacon.getCapacity());
        int pct = capacity > 0 ? (int) Math.round(measures.size() * 100.0 / capacity) : 0;
        selectedMemory.setText(measures.size() + " / " + capacity + " (" + pct + " %)");
        memoryBar.setProgress(measures.size(), Math.max(1, capacity), stateColor);

        List<Sensor> sensors = beacon.getSensors();
        selectedSensors.setText(formatSensorNames(sensors));
        selectedMeasures.setText(formatLatestReadingsHtml(sensors, measures));
    }

    private void updateBeaconRow(Beacon beacon, BeaconRowWidgets widgets) {
        BeaconState state = beacon.getState();
        widgets.memoryLabel.setText(beacon.getMeasures().size() + "/" + beacon.getCapacity());
        widgets.stateBadge.setBadge(
                SimulationFormatter.shortStateName(state),
                SimulationTheme.stateColor(state));
    }

    private void updateSatelliteRow(Satellite satellite, SatelliteRowWidgets widgets) {
        widgets.nameLabel.setText(satellite.getLabel());
        boolean busy = !satellite.getAvailable();
        boolean full = satellite.isFull();
        if (busy) {
            widgets.statusDot.setDotColor(SimulationTheme.STATE_TRANSMITTING);
            widgets.statusLabel.setText("Occupé");
            widgets.statusLabel.setForeground(SimulationTheme.STATE_TRANSMITTING);
        } else if (full) {
            widgets.statusDot.setDotColor(SimulationTheme.CORAL);
            widgets.statusLabel.setText("Plein");
            widgets.statusLabel.setForeground(SimulationTheme.CORAL);
        } else {
            widgets.statusDot.setDotColor(SimulationTheme.STATE_COLLECTING);
            widgets.statusLabel.setText("Disponible");
            widgets.statusLabel.setForeground(SimulationTheme.MUTED);
        }
        widgets.countLabel.setText(satellite.getMeasures().size() + "/" + satellite.getCapacity());
    }

    private String formatSensorNames(List<Sensor> sensors) {
        if (sensors == null || sensors.isEmpty()) {
            return "Aucun";
        }
        StringBuilder names = new StringBuilder();
        for (Sensor sensor : sensors) {
            if (!names.isEmpty()) {
                names.append(", ");
            }
            names.append(sensor.getLabel());
        }
        return names.toString();
    }

    private String formatLatestReadingsHtml(List<Sensor> sensors, List<Measure> measures) {
        StringBuilder readings = new StringBuilder("<html>");
        if (sensors == null || sensors.isEmpty() || measures.isEmpty()) {
            readings.append("<span style='color:#64748b'>Aucune mesure enregistrée</span>");
        } else {
            Measure[] latestBySensor = new Measure[sensors.size()];
            for (int i = 0; i < measures.size(); i++) {
                Measure measure = measures.get(i);
                String label = measure.getSensorLabel();
                if (label != null) {
                    for (int s = 0; s < sensors.size(); s++) {
                        if (label.equals(sensors.get(s).getLabel())) {
                            latestBySensor[s] = measure;
                            break;
                        }
                    }
                } else {
                    latestBySensor[i % sensors.size()] = measure;
                }
            }
            boolean first = true;
            for (int i = 0; i < sensors.size(); i++) {
                if (latestBySensor[i] != null) {
                    if (!first) {
                        readings.append("<br>");
                    }
                    readings.append("<span style='color:#64748b'>")
                            .append(sensors.get(i).getLabel())
                            .append(" :</span> <b>")
                            .append(SimulationFormatter.formatMeasureValue(latestBySensor[i].getValue()))
                            .append("</b>");
                    first = false;
                }
            }
        }
        return readings.append("</html>").toString();
    }

    private void addDivider() {
        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SimulationTheme.BORDER));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        add(divider);
    }

    private void addSectionItem(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension preferredSize = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferredSize.height));
        add(component);
    }

    private JPanel detailRow(String caption, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(SimulationTheme.label(caption, 11, SimulationTheme.MUTED, false), BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private record BeaconRowWidgets(JLabel memoryLabel, SimulationTheme.PillBadge stateBadge) {
    }

    private record SatelliteRowWidgets(DotPanel statusDot, JLabel nameLabel, JLabel statusLabel, JLabel countLabel) {
    }

    private static final class DotPanel extends JComponent {
        @Serial
        private static final long serialVersionUID = 1L;

        /** Diameter of the circular indicator dot in pixels. */
        private final int diameter;
        /** Current fill color of the dot. */
        private Color dotColor;

        private DotPanel(Color dotColor, int diameter) {
            this.dotColor = dotColor;
            this.diameter = diameter;
            Dimension size = new Dimension(diameter, diameter);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
            setOpaque(false);
        }

        private void setDotColor(Color dotColor) {
            if (!Objects.equals(this.dotColor, dotColor)) {
                this.dotColor = dotColor;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(dotColor);
            g2.fillOval(0, 0, diameter - 1, diameter - 1);
            g2.setColor(new Color(15, 23, 42, 70));
            g2.drawOval(0, 0, diameter - 1, diameter - 1);
            g2.dispose();
        }
    }
}
