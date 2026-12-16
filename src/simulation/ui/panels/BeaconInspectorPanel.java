package simulation.ui.panels;

import core.elements.Beacon;
import core.elements.Measure;
import core.elements.Sensor;
import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.Serial;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Side inspector panel listing deployed beacons and displaying essential details
 * (state, position, memory usage, sensors, and latest readings) for the selected beacon.
 */
public class BeaconInspectorPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Callback invoked when a beacon row is selected. */
    private final Consumer<Beacon> onBeaconSelected;
    /** Container holding clickable beacon list rows. */
    private final JPanel beaconRows;
    /** Label displaying the selected beacon's identifier. */
    private final JLabel selectedName;
    /** Label displaying the selected beacon's movement strategy. */
    private final JLabel selectedMovement;
    /** Label displaying the selected beacon's current lifecycle state. */
    private final JLabel selectedState;
    /** Label displaying the selected beacon's current coordinates. */
    private final JLabel selectedPosition;
    /** Label displaying stored measures against memory capacity. */
    private final JLabel selectedMemory;
    /** Label listing onboard sensor names. */
    private final JLabel selectedSensors;
    /** HTML label showing the latest reading per sensor. */
    private final JLabel selectedMeasures;
    /** Progress bar visualizing memory fill ratio. */
    private final JProgressBar memoryBar;
    /** Button opening the full measures table dialog. */
    private final JButton viewDataButton;

    /**
     * Creates the beacon inspector panel wired to selection and measures-dialog callbacks.
     *
     * @param onBeaconSelected  callback invoked when the user clicks a beacon row
     * @param onViewAllMeasures callback invoked when the user clicks "Voir les mesures"
     */
    public BeaconInspectorPanel(Consumer<Beacon> onBeaconSelected, Runnable onViewAllMeasures) {
        this.onBeaconSelected = Objects.requireNonNull(onBeaconSelected, "onBeaconSelected must not be null");
        Objects.requireNonNull(onViewAllMeasures, "onViewAllMeasures must not be null");

        SimulationTheme.stylePanel(this, 14);
        setPreferredSize(new Dimension(300, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        beaconRows = new JPanel();
        beaconRows.setOpaque(false);
        beaconRows.setLayout(new BoxLayout(beaconRows, BoxLayout.Y_AXIS));

        selectedName = SimulationTheme.label("—", 16, SimulationTheme.TEXT, true);
        selectedMovement = SimulationTheme.label("—", 11, SimulationTheme.MUTED, false);
        selectedState = SimulationTheme.valueLabel("—");
        selectedPosition = SimulationTheme.valueLabel("—");
        selectedMemory = SimulationTheme.valueLabel("0 / 0");
        selectedSensors = SimulationTheme.valueLabel("—");
        selectedMeasures = SimulationTheme.valueLabel("Aucune mesure");
        memoryBar = new JProgressBar(0, 100);
        viewDataButton = new JButton("Voir les mesures");

        buildLayout(onViewAllMeasures);
    }

    private void buildLayout(Runnable onViewAllMeasures) {
        addSectionItem(SimulationTheme.label("BALISES", 11, SimulationTheme.MUTED, true));
        add(Box.createVerticalStrut(8));

        JScrollPane rowsScroll = new JScrollPane(beaconRows);
        rowsScroll.setBorder(BorderFactory.createEmptyBorder());
        rowsScroll.getViewport().setBackground(SimulationTheme.SURFACE);
        rowsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rowsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowsScroll.setPreferredSize(new Dimension(260, 190));
        rowsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        add(rowsScroll);
        add(Box.createVerticalStrut(12));

        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SimulationTheme.BORDER));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        add(divider);
        add(Box.createVerticalStrut(12));

        addSectionItem(SimulationTheme.label("BALISE SÉLECTIONNÉE", 11, SimulationTheme.MUTED, true));
        add(Box.createVerticalStrut(6));
        addSectionItem(selectedName);
        addSectionItem(selectedMovement);
        add(Box.createVerticalStrut(10));

        addSectionItem(detailRow("État", selectedState));
        add(Box.createVerticalStrut(6));
        addSectionItem(detailRow("Position", selectedPosition));
        add(Box.createVerticalStrut(6));
        addSectionItem(detailRow("Mémoire", selectedMemory));

        memoryBar.setForeground(SimulationTheme.ACCENT);
        memoryBar.setBackground(SimulationTheme.BACKGROUND);
        memoryBar.setBorderPainted(false);
        memoryBar.setPreferredSize(new Dimension(100, 6));
        memoryBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        memoryBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(Box.createVerticalStrut(5));
        add(memoryBar);

        add(Box.createVerticalStrut(10));
        addSectionItem(detailRow("Capteurs", selectedSensors));
        add(Box.createVerticalStrut(8));

        selectedMeasures.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedMeasures.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        add(selectedMeasures);
        add(Box.createVerticalStrut(12));

        SimulationTheme.styleButton(viewDataButton, false);
        viewDataButton.addActionListener(event -> onViewAllMeasures.run());
        addSectionItem(viewDataButton);
    }

    /**
     * Rebuilds the clickable list of beacons.
     *
     * @param beacons        list of beacons to display
     * @param selectedBeacon currently selected beacon (highlighted), or {@code null}
     * @param colorProvider  function resolving each beacon's display color
     */
    public void refreshBeaconList(
            List<Beacon> beacons,
            Beacon selectedBeacon,
            Function<Beacon, Color> colorProvider
    ) {
        beaconRows.removeAll();
        for (int i = 0; i < beacons.size(); i++) {
            Beacon beacon = beacons.get(i);
            boolean selected = beacon == selectedBeacon;
            String label = beacon.getLabel() + " — " + SimulationFormatter.movementName(beacon.getMovementStrategy());

            JButton row = new JButton(label, createColorDotIcon(colorProvider.apply(beacon)));
            row.setHorizontalAlignment(SwingConstants.LEFT);
            row.setIconTextGap(8);
            row.setFont(new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 12));
            row.setForeground(SimulationTheme.TEXT);
            row.setBackground(selected ? SimulationTheme.ROW_SELECTED_BG : SimulationTheme.SURFACE);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected ? SimulationTheme.ACCENT : SimulationTheme.BORDER),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)));
            row.setFocusPainted(false);
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addActionListener(event -> onBeaconSelected.accept(beacon));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            beaconRows.add(row);
            if (i < beacons.size() - 1) {
                beaconRows.add(Box.createVerticalStrut(4));
            }
        }
        beaconRows.revalidate();
        beaconRows.repaint();
    }

    /**
     * Updates the selected beacon details section.
     *
     * @param beacon      selected beacon to inspect, or {@code null} to clear details
     * @param accentColor unused color parameter retained for caller compatibility
     */
    public void updateSelectedBeacon(Beacon beacon, Color accentColor) {
        if (beacon == null) {
            selectedName.setText("Aucune");
            selectedMovement.setText("—");
            selectedState.setText("—");
            selectedPosition.setText("—");
            selectedMemory.setText("0 / 0");
            memoryBar.setMaximum(100);
            memoryBar.setValue(0);
            selectedSensors.setText("Aucun");
            selectedMeasures.setText("Aucune mesure");
            viewDataButton.setEnabled(false);
            return;
        }

        viewDataButton.setEnabled(true);
        selectedName.setText(beacon.getLabel());
        selectedMovement.setText(SimulationFormatter.movementName(beacon.getMovementStrategy()));
        selectedState.setText(SimulationFormatter.stateName(beacon.getState()));
        selectedPosition.setText(SimulationFormatter.formatPosition(beacon.getPosition()));

        List<Measure> measures = beacon.getMeasures();
        int capacity = Math.max(0, beacon.getCapacity());
        selectedMemory.setText(measures.size() + " / " + capacity);
        memoryBar.setMaximum(Math.max(1, capacity));
        memoryBar.setValue(Math.min(measures.size(), Math.max(1, capacity)));

        List<Sensor> sensors = beacon.getSensors();
        selectedSensors.setText(formatSensorNames(sensors));
        selectedMeasures.setText(formatLatestReadingsHtml(sensors, measures));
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
            readings.append("Aucune mesure");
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
                    readings.append(sensors.get(i).getLabel())
                            .append(" : ")
                            .append(SimulationFormatter.formatMeasureValue(latestBySensor[i].getValue()));
                    first = false;
                }
            }
        }
        return readings.append("</html>").toString();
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

    private Icon createColorDotIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, 10, 10);
                g2.setColor(new Color(15, 23, 42, 80));
                g2.drawOval(x, y, 9, 9);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 10;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        };
    }
}
