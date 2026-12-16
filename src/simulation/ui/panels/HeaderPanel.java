package simulation.ui.panels;

import simulation.ui.SimulationTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.Serial;

/**
 * Top header displaying the application title, live entity counters, and satellite link badge.
 */
public class HeaderPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Counter displaying total deployed beacons. */
    private final JLabel deployedBeaconsValue;
    /** Counter displaying currently moving beacons. */
    private final JLabel movingBeaconsValue;
    /** Counter displaying active satellites. */
    private final JLabel activeSatellitesValue;

    /**
     * Builds the top header bar with title block, KPI strip, and satellite status badge.
     */
    public HeaderPanel() {
        super(new BorderLayout(22, 0));
        setOpaque(false);

        deployedBeaconsValue = SimulationTheme.label("00", 27, SimulationTheme.GOLD, true);
        movingBeaconsValue = SimulationTheme.label("00", 27, SimulationTheme.TEAL, true);
        activeSatellitesValue = SimulationTheme.label("00", 27, SimulationTheme.SATELLITE_ACCENT, true);

        add(createTitleBlock(), BorderLayout.WEST);
        add(createMetricStrip(), BorderLayout.CENTER);
        add(createLinkStatusBadge(), BorderLayout.EAST);
    }

    /**
     * Updates the header KPI counters.
     *
     * @param beaconCount    total number of deployed beacons
     * @param movingBeacons  number of beacons currently in motion
     * @param satelliteCount total number of active satellites
     */
    public void updateMetrics(int beaconCount, int movingBeacons, int satelliteCount) {
        deployedBeaconsValue.setText(String.format("%02d", beaconCount));
        movingBeaconsValue.setText(String.format("%02d", movingBeacons));
        activeSatellitesValue.setText(String.format("%02d", satelliteCount));
    }

    private JPanel createTitleBlock() {
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel eyebrow = SimulationTheme.label("PELAGIA  /  RÉSEAU OCÉANIQUE", 10, new Color(113, 197, 199), true);
        JLabel title = SimulationTheme.label("Suivi des balises", 28, SimulationTheme.TEXT, true);
        titleBlock.add(eyebrow);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(title);
        return titleBlock;
    }

    private JPanel createMetricStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 3, 24, 0));
        strip.setOpaque(false);
        strip.add(metricCell(deployedBeaconsValue, "Balises déployées"));
        strip.add(metricCell(movingBeaconsValue, "En mouvement"));
        strip.add(metricCell(activeSatellitesValue, "Satellites actifs"));
        return strip;
    }

    private JPanel metricCell(JLabel valueLabel, String caption) {
        JPanel metric = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        metric.setOpaque(false);
        metric.add(valueLabel);
        metric.add(SimulationTheme.label(caption, 11, SimulationTheme.MUTED, false));
        return metric;
    }

    private JPanel createLinkStatusBadge() {
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        status.setOpaque(false);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SimulationTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        status.add(SimulationTheme.label("●", 11, SimulationTheme.TEAL, true));
        status.add(SimulationTheme.label("Liaison satellite", 11, SimulationTheme.TEXT, true));
        status.add(SimulationTheme.label("En ligne", 11, SimulationTheme.MUTED, false));
        return status;
    }
}
