package simulation.ui.panels;

import core.elements.Beacon;
import core.elements.Measure;
import core.elements.Sensor;
import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;
import simulation.ui.components.CardPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.io.Serial;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Right-hand inspector panel listing all deployed beacons and showing details for the selected one.
 */
public class BeaconInspectorPanel extends CardPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Callback invoked when a beacon row is selected. */
    private final Consumer<Beacon> onBeaconSelected;
    /** Container holding clickable beacon list rows. */
    private final JPanel beaconRows;
    /** Label displaying the selected beacon's identifier. */
    private final JLabel selectedName;
    /** Label displaying the selected beacon's movement type. */
    private final JLabel selectedType;
    /** Label displaying the selected beacon's current activity state. */
    private final JLabel selectedState;
    /** Label displaying the selected beacon's current coordinates. */
    private final JLabel selectedPosition;
    /** Label displaying remaining memory capacity. */
    private final JLabel selectedCapacity;
    /** Label listing onboard sensor names. */
    private final JLabel selectedSensors;
    /** Label displaying the number of stored measures. */
    private final JLabel selectedMeasureCount;
    /** HTML label showing the latest reading per sensor. */
    private final JLabel selectedMeasures;
    /** Progress bar visualizing memory fill ratio. */
    private final JProgressBar measureProgress;
    /** Button opening the full measures table dialog. */
    private final JButton viewDataButton;

    /**
     * Creates the beacon inspector panel wired to selection and measures-dialog callbacks.
     *
     * @param onBeaconSelected  callback invoked when the user clicks a beacon row
     * @param onViewAllMeasures callback invoked when the user clicks "Toutes les mesures"
     */
    public BeaconInspectorPanel(Consumer<Beacon> onBeaconSelected, Runnable onViewAllMeasures) {
        super(SimulationTheme.PANEL, SimulationTheme.BORDER);
        this.onBeaconSelected = Objects.requireNonNull(onBeaconSelected, "onBeaconSelected must not be null");
        Objects.requireNonNull(onViewAllMeasures, "onViewAllMeasures must not be null");

        setPreferredSize(new Dimension(340, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        beaconRows = new JPanel();
        beaconRows.setOpaque(false);
        beaconRows.setLayout(new BoxLayout(beaconRows, BoxLayout.Y_AXIS));

        selectedName = SimulationTheme.valueLabel("—");
        selectedType = SimulationTheme.valueLabel("—");
        selectedState = SimulationTheme.valueLabel("—");
        selectedPosition = SimulationTheme.valueLabel("—");
        selectedCapacity = SimulationTheme.valueLabel("—");
        selectedSensors = SimulationTheme.valueLabel("—");
        selectedMeasureCount = SimulationTheme.valueLabel("0 mesure");
        selectedMeasures = SimulationTheme.valueLabel("Aucune donnée disponible");
        measureProgress = new JProgressBar(0, 100);
        viewDataButton = new JButton("Toutes les mesures");

        buildLayout(onViewAllMeasures);
    }

    private void buildLayout(Runnable onViewAllMeasures) {
        addSideItem(SimulationTheme.label("BALISES", 11, SimulationTheme.MUTED, true));
        add(Box.createVerticalStrut(9));

        JScrollPane rowsScroll = new JScrollPane(beaconRows);
        rowsScroll.setOpaque(false);
        rowsScroll.getViewport().setOpaque(false);
        rowsScroll.setBorder(BorderFactory.createEmptyBorder());
        rowsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rowsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowsScroll.setPreferredSize(new Dimension(300, 225));
        rowsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        add(rowsScroll);
        add(Box.createVerticalStrut(13));

        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SimulationTheme.BORDER));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        add(divider);
        add(Box.createVerticalStrut(13));

        addSideItem(SimulationTheme.label("BALISE SÉLECTIONNÉE", 10, SimulationTheme.MUTED, true));
        add(Box.createVerticalStrut(9));

        JPanel identity = new JPanel(new BorderLayout(10, 0));
        identity.setOpaque(false);
        selectedName.setFont(new Font("SansSerif", Font.BOLD, 19));
        identity.add(selectedName, BorderLayout.WEST);
        identity.add(selectedType, BorderLayout.CENTER);
        addSideItem(identity);

        add(Box.createVerticalStrut(12));
        addSideItem(detailRow("Activité", selectedState));
        add(Box.createVerticalStrut(10));
        addSideItem(detailRow("Position X · Y", selectedPosition));
        add(Box.createVerticalStrut(10));
        addSideItem(detailRow("Données collectées", selectedMeasureCount));

        measureProgress.setOpaque(true);
        measureProgress.setForeground(SimulationTheme.GOLD);
        measureProgress.setBackground(SimulationTheme.PROGRESS_TRACK_BG);
        measureProgress.setBorderPainted(false);
        measureProgress.setPreferredSize(new Dimension(100, 6));
        measureProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        measureProgress.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(Box.createVerticalStrut(7));
        add(measureProgress);

        add(Box.createVerticalStrut(10));
        addSideItem(detailRow("Capacité restante", selectedCapacity));
        add(Box.createVerticalStrut(10));
        addSideItem(detailRow("Capteurs", selectedSensors));
        add(Box.createVerticalStrut(8));

        selectedMeasures.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedMeasures.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        add(selectedMeasures);
        add(Box.createVerticalStrut(12));

        SimulationTheme.styleButton(viewDataButton, false);
        viewDataButton.addActionListener(event -> onViewAllMeasures.run());
        addSideItem(viewDataButton);
    }

    /**
     * Rebuilds the clickable list of beacons.
     *
     * @param beacons        list of beacons to display
     * @param selectedBeacon currently selected beacon (highlighted), or {@code null}
     * @param colorProvider  function resolving each beacon's display accent color
     */
    public void refreshBeaconList(
            List<Beacon> beacons,
            Beacon selectedBeacon,
            Function<Beacon, Color> colorProvider
    ) {
        beaconRows.removeAll();
        for (int i = 0; i < beacons.size(); i++) {
            Beacon beacon = beacons.get(i);
            Color color = colorProvider.apply(beacon);
            String movement = SimulationFormatter.movementName(beacon.getMovementStrategy());
            String colorHex = SimulationTheme.toHex(color);

            JButton row = new JButton("<html><div style='padding:4px 2px'><span style='color:"
                    + colorHex + "'>●</span>&nbsp;&nbsp;<b>" + beacon.getLabel()
                    + "</b>&nbsp;&nbsp;<span style='color:#91a7b7'>" + movement
                    + "</span></div></html>");
            row.setHorizontalAlignment(SwingConstants.LEFT);
            row.setForeground(SimulationTheme.TEXT);
            row.setFont(new Font("SansSerif", Font.PLAIN, 11));
            row.setBackground(beacon == selectedBeacon ? SimulationTheme.ROW_SELECTED_BG : SimulationTheme.PANEL);
            row.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 6));
            row.setFocusPainted(false);
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addActionListener(event -> onBeaconSelected.accept(beacon));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));

            beaconRows.add(row);
            if (i < beacons.size() - 1) {
                beaconRows.add(Box.createVerticalStrut(3));
            }
        }
        beaconRows.revalidate();
        beaconRows.repaint();
    }

    /**
     * Updates the selected beacon details section.
     *
     * @param beacon      selected beacon to inspect, or {@code null} to clear details
     * @param accentColor accent color applied to the beacon name, or {@code null} for default text color
     */
    public void updateSelectedBeacon(Beacon beacon, Color accentColor) {
        if (beacon == null) {
            selectedName.setText("Aucune");
            selectedName.setForeground(SimulationTheme.MUTED);
            selectedType.setText("—");
            selectedState.setText("—");
            selectedPosition.setText("—");
            selectedCapacity.setText("—");
            selectedSensors.setText("Aucun");
            selectedMeasureCount.setText("0 mesure");
            measureProgress.setMaximum(100);
            measureProgress.setValue(0);
            selectedMeasures.setText("Aucune donnée disponible");
            viewDataButton.setEnabled(false);
            return;
        }

        viewDataButton.setEnabled(true);
        selectedName.setText(beacon.getLabel());
        selectedName.setForeground(accentColor != null ? accentColor : SimulationTheme.TEXT);
        selectedType.setText(SimulationFormatter.movementName(beacon.getMovementStrategy()));
        selectedState.setText(SimulationFormatter.stateName(beacon.getState()));
        selectedPosition.setText(SimulationFormatter.formatPosition(beacon.getPosition()));

        List<Measure> measures = beacon.getMeasures();
        int capacity = Math.max(0, beacon.getCapacity());
        int remainingCapacity = Math.max(0, capacity - measures.size());

        selectedCapacity.setText(SimulationFormatter.formatMeasureCount(remainingCapacity));
        selectedMeasureCount.setText(SimulationFormatter.formatMeasureCount(measures.size()));
        measureProgress.setMaximum(Math.max(1, capacity));
        measureProgress.setValue(Math.min(measures.size(), Math.max(1, capacity)));

        List<Sensor> sensors = beacon.getSensors();
        selectedSensors.setText(formatSensorNames(sensors));
        selectedMeasures.setText(formatLatestReadingsHtml(sensors, measures));
    }

    private String formatSensorNames(List<Sensor> sensors) {
        if (sensors == null || sensors.isEmpty()) {
            return "Aucun";
        }
        StringBuilder sensorNames = new StringBuilder();
        for (Sensor sensor : sensors) {
            if (!sensorNames.isEmpty()) {
                sensorNames.append(", ");
            }
            sensorNames.append(sensor.getLabel());
        }
        return sensorNames.toString();
    }

    private String formatLatestReadingsHtml(List<Sensor> sensors, List<Measure> measures) {
        StringBuilder readings = new StringBuilder("<html>");
        if (sensors == null || sensors.isEmpty() || measures.isEmpty()) {
            readings.append("Aucune donnée disponible");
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
            boolean firstReading = true;
            for (int i = 0; i < sensors.size(); i++) {
                if (latestBySensor[i] != null) {
                    if (!firstReading) {
                        readings.append("<br>");
                    }
                    readings.append(sensors.get(i).getLabel())
                            .append(" : ")
                            .append(SimulationFormatter.formatMeasureValue(latestBySensor[i].getValue()));
                    firstReading = false;
                }
            }
        }
        return readings.append("</html>").toString();
    }

    private void addSideItem(JComponent component) {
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
}
