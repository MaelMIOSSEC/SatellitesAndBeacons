package simulation;

import core.elements.Beacon;
import core.exceptions.PositionInvalidException;
import simulation.engine.SimulationEngine;
import simulation.engine.SimulationListener;
import simulation.ui.SimulationTheme;
import simulation.ui.dialogs.MeasuresDialog;
import simulation.ui.panels.BeaconInspectorPanel;
import simulation.ui.panels.ControlBarPanel;
import simulation.ui.panels.HeaderPanel;
import simulation.ui.panels.SimulationMapPanel;

import javax.swing.*;
import java.awt.*;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main application window coordinating the {@link SimulationEngine} and the Swing dashboard panels.
 */
public class BeaconDashboard implements SimulationListener {
    private static final int FRAME_DELAY_MS = 60;
    private static final double BASE_TIME_STEP_SECONDS = 0.06;

    private final SimulationEngine engine;
    private final Map<Beacon, Color> beaconColors = new IdentityHashMap<>();

    private final JFrame frame;
    private final HeaderPanel headerPanel;
    private final SimulationMapPanel mapPanel;
    private final BeaconInspectorPanel inspectorPanel;
    private final ControlBarPanel controlBarPanel;
    private final Timer timer;

    private Beacon selectedBeacon;
    private boolean running;

    /**
     * Creates a dashboard backed by a fresh default {@link SimulationEngine}.
     */
    public BeaconDashboard() {
        this(new SimulationEngine());
    }

    /**
     * Creates a dashboard bound to the specified {@link SimulationEngine}.
     *
     * @param engine simulation engine driving the dashboard
     */
    public BeaconDashboard(SimulationEngine engine) {
        this.engine = engine;
        this.engine.addListener(this);

        assignBeaconColors();
        this.selectedBeacon = firstBeaconOrNull();

        headerPanel = new HeaderPanel();
        mapPanel = new SimulationMapPanel(
                engine,
                this::colorForBeacon,
                () -> selectedBeacon,
                this::selectBeacon
        );
        inspectorPanel = new BeaconInspectorPanel(
                this::selectBeacon,
                this::openMeasuresDialog
        );
        controlBarPanel = new ControlBarPanel(
                this::togglePlayback,
                this::resetSimulation
        );

        frame = buildFrame();
        timer = new Timer(FRAME_DELAY_MS, event -> advanceSimulation());
        timer.setCoalesce(true);

        refreshAllViews();
    }

    private JFrame buildFrame() {
        JFrame window = new JFrame("Pelagia | Suivi des balises");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setMinimumSize(new Dimension(1120, 760));

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(SimulationTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        root.add(headerPanel, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);
        content.add(mapPanel, BorderLayout.CENTER);
        content.add(inspectorPanel, BorderLayout.EAST);
        root.add(content, BorderLayout.CENTER);
        root.add(controlBarPanel, BorderLayout.SOUTH);

        window.setContentPane(root);
        window.setSize(1380, 860);
        window.setLocationRelativeTo(null);
        return window;
    }

    /**
     * Displays the application window and starts the simulation timer.
     */
    public void show() {
        frame.setVisible(true);
        timer.start();
        running = true;
    }

    private void advanceSimulation() {
        double dt = BASE_TIME_STEP_SECONDS * controlBarPanel.getSpeedMultiplier();
        engine.step(dt);
    }

    private void togglePlayback() {
        if (running) {
            timer.stop();
            running = false;
            controlBarPanel.setPlayButtonText("Reprendre");
            controlBarPanel.setStatus("Simulation en pause", SimulationTheme.MUTED);
        } else {
            timer.start();
            running = true;
            controlBarPanel.setPlayButtonText("Pause");
            controlBarPanel.setStatus("Simulation active", SimulationTheme.TEAL);
        }
    }

    private void resetSimulation() {
        timer.stop();
        running = false;
        engine.reset();
    }

    private void selectBeacon(Beacon beacon) {
        selectedBeacon = beacon;
        inspectorPanel.refreshBeaconList(engine.getBeacons(), selectedBeacon, this::colorForBeacon);
        inspectorPanel.updateSelectedBeacon(selectedBeacon, colorForBeacon(selectedBeacon));
        mapPanel.repaint();
    }

    private void openMeasuresDialog() {
        MeasuresDialog.show(frame, selectedBeacon);
    }

    private void assignBeaconColors() {
        beaconColors.clear();
        List<Beacon> beacons = engine.getBeacons();
        for (int i = 0; i < beacons.size(); i++) {
            beaconColors.put(beacons.get(i), SimulationTheme.beaconColorForIndex(i));
        }
    }

    private Color colorForBeacon(Beacon beacon) {
        if (beacon == null) {
            return SimulationTheme.TEXT;
        }
        return beaconColors.computeIfAbsent(beacon,
                b -> SimulationTheme.beaconColorForIndex(beaconColors.size()));
    }

    private Beacon firstBeaconOrNull() {
        List<Beacon> beacons = engine.getBeacons();
        return beacons.isEmpty() ? null : beacons.get(0);
    }

    private void refreshAllViews() {
        headerPanel.updateMetrics(
                engine.getBeacons().size(),
                engine.countMovingBeacons(),
                engine.getSatellites().size()
        );
        inspectorPanel.refreshBeaconList(engine.getBeacons(), selectedBeacon, this::colorForBeacon);
        inspectorPanel.updateSelectedBeacon(selectedBeacon, colorForBeacon(selectedBeacon));
        controlBarPanel.setElapsedSeconds(engine.getElapsedSeconds());
        mapPanel.repaint();
    }

    @Override
    public void onSimulationStepped() {
        headerPanel.updateMetrics(
                engine.getBeacons().size(),
                engine.countMovingBeacons(),
                engine.getSatellites().size()
        );
        controlBarPanel.setElapsedSeconds(engine.getElapsedSeconds());
        inspectorPanel.updateSelectedBeacon(selectedBeacon, colorForBeacon(selectedBeacon));
        mapPanel.repaint();
    }

    @Override
    public void onSimulationReset() {
        assignBeaconColors();
        selectedBeacon = firstBeaconOrNull();
        controlBarPanel.setPlayButtonText("Démarrer");
        controlBarPanel.setStatus("Simulation réinitialisée", SimulationTheme.MUTED);
        refreshAllViews();
    }

    @Override
    public void onPositionInvalid(PositionInvalidException exception) {
        timer.stop();
        running = false;
        controlBarPanel.setPlayButtonText("Reprendre");
        controlBarPanel.setStatus("Limite du plateau atteinte", SimulationTheme.GOLD);
        mapPanel.repaint();
    }

    /**
     * Launches the Pelagia beacon and satellite simulation dashboard on the Swing EDT.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BeaconDashboard().show());
    }
}
