package simulation;

import core.elements.Beacon;
import core.eventHandler.EventHandler;
import core.events.PositionInvalidEvent;
import core.events.SimulationResetEvent;
import core.events.SimulationSteppedEvent;
import core.interfaces.SatellitesAndBeaconsListener;
import core.states.TransmittingState;
import simulation.engine.SimulationEngine;
import simulation.ui.SimulationTheme;
import simulation.ui.dialogs.MeasuresDialog;
import simulation.ui.panels.BeaconInspectorPanel;
import simulation.ui.panels.ControlBarPanel;
import simulation.ui.panels.SimulationMapPanel;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main application window coordinating the {@link SimulationEngine} and the Swing dashboard panels.
 */
public class BeaconDashboard implements SatellitesAndBeaconsListener {
    private static final int FRAME_DELAY_MS = 60;
    private static final double BASE_TIME_STEP_SECONDS = 0.06;

    private final SimulationEngine engine;
    private final Map<Beacon, Color> beaconColors = new IdentityHashMap<>();

    private final JFrame frame;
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

        EventHandler bus = this.engine.getEventHandler();
        bus.registerListener(SimulationSteppedEvent.class, this);
        bus.registerListener(SimulationResetEvent.class, this);
        bus.registerListener(PositionInvalidEvent.class, this);

        assignBeaconColors();
        this.selectedBeacon = firstBeaconOrNull();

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
        JFrame window = new JFrame("Satellites et balises");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setMinimumSize(new Dimension(1020, 660));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(SimulationTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.add(mapPanel, BorderLayout.CENTER);
        root.add(inspectorPanel, BorderLayout.EAST);
        root.add(controlBarPanel, BorderLayout.SOUTH);

        window.setContentPane(root);
        window.setSize(1240, 760);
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
            controlBarPanel.setStatus("En pause", SimulationTheme.MUTED);
        } else {
            timer.start();
            running = true;
            controlBarPanel.setPlayButtonText("Pause");
            controlBarPanel.setStatus("Active", SimulationTheme.STATE_COLLECTING);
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

    private int countActiveTransfers() {
        int count = 0;
        for (Beacon beacon : engine.getBeacons()) {
            if (beacon.getState() instanceof TransmittingState tx && tx.getTargetSatellite() != null) {
                count++;
            }
        }
        return count;
    }

    private void refreshAllViews() {
        inspectorPanel.refreshBeaconList(engine.getBeacons(), selectedBeacon, this::colorForBeacon);
        inspectorPanel.refreshSatelliteList(engine.getSatellites());
        inspectorPanel.updateSelectedBeacon(selectedBeacon, colorForBeacon(selectedBeacon));
        controlBarPanel.setActiveTransfers(countActiveTransfers());
        controlBarPanel.setElapsedSeconds(engine.getElapsedSeconds());
        mapPanel.repaint();
    }

    @Override
    public void simulationStepped(SimulationSteppedEvent event) {
        controlBarPanel.setElapsedSeconds(event.getElapsedSeconds());
        controlBarPanel.setActiveTransfers(countActiveTransfers());
        inspectorPanel.updateLiveIndicators(engine.getBeacons(), engine.getSatellites());
        inspectorPanel.updateSelectedBeacon(selectedBeacon, colorForBeacon(selectedBeacon));
        mapPanel.repaint();
    }

    @Override
    public void simulationReset(SimulationResetEvent event) {
        assignBeaconColors();
        selectedBeacon = firstBeaconOrNull();
        controlBarPanel.setPlayButtonText("Démarrer");
        controlBarPanel.setStatus("Réinitialisée", SimulationTheme.MUTED);
        refreshAllViews();
    }

    @Override
    public void positionInvalid(PositionInvalidEvent event) {
        timer.stop();
        running = false;
        controlBarPanel.setPlayButtonText("Reprendre");
        controlBarPanel.setStatus("Limite atteinte", SimulationTheme.STATE_WAITING);
        mapPanel.repaint();
    }

    /**
     * Launches the simulation dashboard on the Swing EDT.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BeaconDashboard().show());
    }
}
