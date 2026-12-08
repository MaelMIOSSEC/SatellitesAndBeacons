package simulation;

import core.common.Direction;
import core.common.Position;
import core.elements.*;
import core.exceptions.PositionInvalidException;
import core.movements.*;
import core.sensors.OceanCurrentSensor;
import core.sensors.SalinitySensor;
import core.sensors.TemperatureSensor;
import core.sensors.TurbiditySensor;
import core.values.CurrentValue;
import core.values.ScalarValue;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.Serial;
import java.util.*;
import java.util.List;

public class BeaconDashboard {
    private static final Double SATELLITE_SPEED = 1.5;

    private static final Color BACKGROUND = new Color(9, 20, 33);
    private static final Color PANEL = new Color(16, 34, 51);
    private static final Color BORDER = new Color(35, 57, 75);
    private static final Color TEXT = new Color(237, 245, 249);
    private static final Color MUTED = new Color(145, 167, 183);
    private static final Color TEAL = new Color(88, 225, 209);
    private static final Color GOLD = new Color(255, 197, 108);
    private static final Color[] BEACON_COLORS = {
            new Color(255, 190, 105),
            new Color(103, 224, 211),
            new Color(140, 180, 255),
            new Color(225, 151, 255),
            new Color(255, 133, 151)
    };

    private final JFrame frame;
    private final Board board;
    private final List<Satellite> satellites;
    private final Map<Object, List<Position>> trails = new IdentityHashMap<Object, List<Position>>();
    private final Map<Beacon, Color> beaconColors = new IdentityHashMap<Beacon, Color>();
    private final BeaconMap map;
    private final JPanel beaconRows;
    private final JLabel selectedName;
    private final JLabel selectedType;
    private final JLabel selectedPosition;
    private final JLabel selectedCapacity;
    private final JLabel selectedSensors;
    private final JLabel selectedMeasureCount;
    private final JLabel selectedMeasures;
    private final JProgressBar measureProgress;
    private final JButton viewDataButton;
    private final JLabel clockLabel;
    private final JLabel statusLabel;
    private final JLabel speedLabel;
    private final JButton playButton;
    private final JSlider speedSlider;
    private final Timer timer;

    private List<Beacon> beacons;
    private Beacon selectedBeacon;
    private double elapsedSeconds;
    private boolean running;

    public BeaconDashboard() {
        this.beacons = createBeacons();
        List<BoardElement> elements = new ArrayList<BoardElement>(beacons);
        this.board = new Board(120, 60, elements, Collections.emptyList());
        this.satellites = createSatellites();
        this.selectedBeacon = beacons.get(0);

        frame = new JFrame("Pelagia | Suivi des balises");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1120, 760));

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        root.add(createHeader(), BorderLayout.NORTH);

        map = new BeaconMap();
        beaconRows = new JPanel();
        beaconRows.setOpaque(false);
        beaconRows.setLayout(new BoxLayout(beaconRows, BoxLayout.Y_AXIS));
        selectedName = valueLabel("B-01");
        selectedType = valueLabel("Déplacement horizontal");
        selectedPosition = valueLabel("12.0 · 12.0");
        selectedCapacity = valueLabel("100 unités");
        selectedSensors = valueLabel("Température, Courant");
        selectedMeasureCount = valueLabel("0 mesure");
        selectedMeasures = valueLabel("Aucune mesure");
        measureProgress = new JProgressBar(0, 100);
        viewDataButton = new JButton("Toutes les mesures");
        JPanel sidePanel = createSidePanel();

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);
        content.add(map, BorderLayout.CENTER);
        content.add(sidePanel, BorderLayout.EAST);
        root.add(content, BorderLayout.CENTER);

        clockLabel = valueLabel("00:00");
        statusLabel = valueLabel("Simulation active");
        speedLabel = valueLabel("1,0×");
        playButton = new JButton("Pause");
        speedSlider = new JSlider(1, 30, 10);
        root.add(createControls(), BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setSize(1380, 860);
        frame.setLocationRelativeTo(null);

        timer = new Timer(60, event -> advanceSimulation());
        timer.setCoalesce(true);
        initializeTrailsAndColors();
        refreshBeacons();
        updateSelection();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(22, 0));
        header.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel eyebrow = label("PELAGIA  /  RÉSEAU OCÉANIQUE", 10, new Color(113, 197, 199), true);
        JLabel title = label("Suivi des balises", 28, TEXT, true);
        titleBlock.add(eyebrow);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(title);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        status.setOpaque(false);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        status.add(label("●", 11, TEAL, true));
        status.add(label("Liaison satellite", 11, TEXT, true));
        status.add(label("En ligne", 11, MUTED, false));

        header.add(titleBlock, BorderLayout.WEST);
        header.add(createMetricStrip(), BorderLayout.CENTER);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel createMetricStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 3, 24, 0));
        strip.setOpaque(false);
        int movingBeacons = 0;
        for (Beacon beacon : beacons) {
            if (!(beacon.getMovementStrategy() instanceof StationaryMovement)) {
                movingBeacons++;
            }
        }
        strip.add(metric(String.format("%02d", beacons.size()), "Balises déployées", GOLD));
        strip.add(metric(String.format("%02d", movingBeacons), "En mouvement", TEAL));
        strip.add(metric(String.format("%02d", satellites.size()), "Satellites actifs",
                new Color(151, 184, 255)));
        return strip;
    }

    private JPanel metric(String value, String caption, Color color) {
        JPanel metric = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        metric.setOpaque(false);
        metric.add(label(value, 27, color, true));
        metric.add(label(caption, 11, MUTED, false));
        return metric;
    }

    private JPanel createSidePanel() {
        JPanel side = new CardPanel(PANEL, BORDER);
        side.setPreferredSize(new Dimension(340, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        addSideItem(side, label("BALISES", 11, MUTED, true));
        side.add(Box.createVerticalStrut(9));
        beaconRows.setAlignmentX(Component.LEFT_ALIGNMENT);
        beaconRows.setMaximumSize(new Dimension(Integer.MAX_VALUE, beacons.size() * 41
                + Math.max(0, beacons.size() - 1) * 3));
        side.add(beaconRows);
        side.add(Box.createVerticalStrut(13));

        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        side.add(divider);
        side.add(Box.createVerticalStrut(13));
        addSideItem(side, label("BALISE SÉLECTIONNÉE", 10, MUTED, true));
        side.add(Box.createVerticalStrut(9));

        JPanel identity = new JPanel(new BorderLayout(10, 0));
        identity.setOpaque(false);
        selectedName.setFont(new Font("SansSerif", Font.BOLD, 19));
        identity.add(selectedName, BorderLayout.WEST);
        identity.add(selectedType, BorderLayout.CENTER);
        addSideItem(side, identity);
        side.add(Box.createVerticalStrut(15));
        addSideItem(side, detailRow("Position X · Y", selectedPosition));
        side.add(Box.createVerticalStrut(11));
        addSideItem(side, detailRow("Données collectées", selectedMeasureCount));

        measureProgress.setOpaque(true);
        measureProgress.setForeground(GOLD);
        measureProgress.setBackground(new Color(28, 45, 65));
        measureProgress.setBorderPainted(false);
        measureProgress.setPreferredSize(new Dimension(100, 6));
        measureProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        measureProgress.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(Box.createVerticalStrut(7));
        side.add(measureProgress);
        side.add(Box.createVerticalStrut(11));
        addSideItem(side, detailRow("Capacité restante", selectedCapacity));
        side.add(Box.createVerticalStrut(11));
        addSideItem(side, detailRow("Capteurs", selectedSensors));
        side.add(Box.createVerticalStrut(8));
        selectedMeasures.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedMeasures.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        side.add(selectedMeasures);
        side.add(Box.createVerticalStrut(12));
        styleButton(viewDataButton, false);
        viewDataButton.addActionListener(event -> showCollectedData());
        addSideItem(side, viewDataButton);
        return side;
    }

    private void addSideItem(JPanel panel, JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension preferredSize = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferredSize.height));
        panel.add(component);
    }

    private JPanel detailRow(String caption, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(label(caption, 11, MUTED, false), BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private JPanel createControls() {
        JPanel controls = new CardPanel(PANEL, BORDER);
        controls.setLayout(new BorderLayout(16, 0));
        controls.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        controls.setPreferredSize(new Dimension(0, 68));

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        styleButton(playButton, true);
        JButton resetButton = new JButton("Réinitialiser");
        styleButton(resetButton, false);
        playButton.addActionListener(event -> togglePlayback());
        resetButton.addActionListener(event -> resetSimulation());
        buttons.add(playButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(resetButton);

        JPanel speed = new JPanel(new BorderLayout(10, 0));
        speed.setOpaque(false);
        speed.add(label("VITESSE", 9, MUTED, true), BorderLayout.WEST);
        speedSlider.setOpaque(false);
        speedSlider.setFocusable(false);
        speedSlider.setPreferredSize(new Dimension(160, 28));
        speedSlider.addChangeListener(event -> {
            double multiplier = speedSlider.getValue() / 10.0;
            speedLabel.setText(String.format(java.util.Locale.FRANCE, "%.1f×", multiplier));
        });
        speed.add(speedSlider, BorderLayout.CENTER);
        speed.add(speedLabel, BorderLayout.EAST);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        info.setOpaque(false);
        clockLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        info.add(clockLabel);
        info.add(label("●", 10, TEAL, true));
        info.add(statusLabel);

        controls.add(buttons, BorderLayout.WEST);
        controls.add(speed, BorderLayout.CENTER);
        controls.add(info, BorderLayout.EAST);
        return controls;
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setBackground(primary ? TEAL : new Color(27, 47, 65));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void refreshBeacons() {
        beaconRows.removeAll();
        for (int i = 0; i < beacons.size(); i++) {
            Beacon beacon = beacons.get(i);
            Color color = beaconColors.get(beacon);
            String movement = movementName(beacon.getMovementStrategy());
            String colorHex = String.format("#%02x%02x%02x",
                    color.getRed(), color.getGreen(), color.getBlue());
            JButton row = new JButton("<html><div style='padding:4px 2px'><span style='color:"
                    + colorHex + "'>●</span>&nbsp;&nbsp;<b>" + beacon.getLabel()
                    + "</b>&nbsp;&nbsp;<span style='color:#91a7b7'>" + movement
                    + "</span></div></html>");
            row.setHorizontalAlignment(SwingConstants.LEFT);
            row.setForeground(TEXT);
            row.setFont(new Font("SansSerif", Font.PLAIN, 11));
            row.setBackground(beacon == selectedBeacon ? new Color(25, 45, 69) : PANEL);
            row.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 6));
            row.setFocusPainted(false);
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addActionListener(event -> {
                selectedBeacon = beacon;
                refreshBeacons();
                updateSelection();
                map.repaint();
            });
            row.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));
            beaconRows.add(row);
            if (i < beacons.size() - 1) {
                beaconRows.add(Box.createVerticalStrut(3));
            }
        }
        beaconRows.setMaximumSize(new Dimension(Integer.MAX_VALUE, beaconRows.getPreferredSize().height));
        beaconRows.revalidate();
        beaconRows.repaint();
    }

    private void updateSelection() {
        if (selectedBeacon == null) {
            return;
        }
        selectedName.setText(selectedBeacon.getLabel());
        selectedName.setForeground(beaconColors.get(selectedBeacon));
        selectedType.setText(movementName(selectedBeacon.getMovementStrategy()));
        Position position = selectedBeacon.getPosition();
        selectedPosition.setText(String.format(java.util.Locale.FRANCE, "%.1f · %.1f",
                position.getX(), position.getY()));
        List<Measure> measures = selectedBeacon.getMeasures();
        int remainingCapacity = selectedBeacon.getCapacity() - measures.size();
        selectedCapacity.setText(remainingCapacity + (remainingCapacity == 1 ? " mesure" : " mesures"));
        StringBuilder sensorNames = new StringBuilder();
        List<Sensor> sensors = selectedBeacon.getSensors();
        for (Sensor sensor : sensors) {
            if (!sensorNames.isEmpty()) {
                sensorNames.append(", ");
            }
            sensorNames.append(sensor.getLabel());
        }
        selectedSensors.setText(sensorNames.isEmpty() ? "Aucun" : sensorNames.toString());
        selectedMeasureCount.setText(measures.size() + (measures.size() == 1 ? " mesure" : " mesures"));
        measureProgress.setValue(Math.min(measures.size(), selectedBeacon.getCapacity()));

        StringBuilder readings = new StringBuilder("<html>");
        if (sensors.isEmpty() || measures.isEmpty()) {
            readings.append("Aucune donnée disponible");
        } else {
            Measure[] latestBySensor = new Measure[sensors.size()];
            for (int i = 0; i < measures.size(); i++) {
                latestBySensor[i % sensors.size()] = measures.get(i);
            }
            boolean firstReading = true;
            for (int i = 0; i < sensors.size(); i++) {
                if (latestBySensor[i] != null) {
                    if (!firstReading) {
                        readings.append("<br>");
                    }
                    readings.append(sensors.get(i).getLabel()).append(" : ")
                            .append(formatMeasureValue(latestBySensor[i].getValue()));
                    firstReading = false;
                }
            }
        }
        selectedMeasures.setText(readings.append("</html>").toString());
    }

    private String formatMeasureValue(MeasureValue value) {
        if (value instanceof ScalarValue scalar) {
            return String.format(java.util.Locale.FRANCE, "%.1f %s", scalar.getValue(), scalar.getUnit());
        }
        if (value instanceof CurrentValue current) {
            return String.format(java.util.Locale.FRANCE, "%.2f m/s · %s",
                    current.getSpeed(), directionName(current.getDirection()));
        }
        return "Valeur indisponible";
    }

    private String directionName(Direction direction) {
        return switch (direction) {
            case NORTH -> "Nord";
            case SOUTH -> "Sud";
            case EAST -> "Est";
            case WEST -> "Ouest";
            default -> direction.name();
        };
    }

    private void showCollectedData() {
        List<Measure> measures = selectedBeacon.getMeasures();
        List<Sensor> sensors = selectedBeacon.getSensors();
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"#", "Temps (s)", "Capteur", "Valeur", "Position X · Y"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < measures.size(); i++) {
            Measure measure = measures.get(i);
            Position position = measure.getPosition();
            String sensorName = sensors.isEmpty() ? "Inconnu" : sensors.get(i % sensors.size()).getLabel();
            model.addRow(new Object[]{
                    i + 1,
                    String.format(java.util.Locale.FRANCE, "%.2f", measure.getTime()),
                    sensorName,
                    formatMeasureValue(measure.getValue()),
                    String.format(java.util.Locale.FRANCE, "%.1f · %.1f",
                            position.getX(), position.getY())
            });
        }

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(30, 58, 72));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(27, 47, 65));
        table.getTableHeader().setForeground(TEXT);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(PANEL);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(label(measures.size() + " mesures collectées par " + selectedBeacon.getLabel(),
                13, MUTED, false), BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Fermer");
        styleButton(closeButton, true);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(closeButton);
        content.add(footer, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(frame, "Données collectées", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        dialog.setSize(800, 440);
        dialog.setMinimumSize(new Dimension(640, 320));
        dialog.setLocationRelativeTo(frame);
        closeButton.addActionListener(event -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void advanceSimulation() {
        double step = 0.06 * speedSlider.getValue() / 10.0;
        try {
            for (Beacon beacon : beacons) {
                Random random = new Random();
                if (random.nextInt(300) == 0) {
                    beacon.setSpeed(-beacon.getSpeed());
                }
                beacon.move(step, board);
                double now = elapsedSeconds + step;
                if (now - beacon.getLastMeasureTime() >= beacon.getMeasureInterval()) {
                    beacon.getState().update(beacon, step, board);
                    beacon.setLastMeasureTime(now);
                }
                List<Position> trail = trails.get(beacon);
                Position position = beacon.getPosition();
                trail.add(new Position(position.getX(), position.getY()));
                if (trail.size() > 90) {
                    trail.remove(0);
                }
            }
            for (Satellite satellite : satellites) {
                satellite.move(step, board);
            }
            elapsedSeconds += step;
            clockLabel.setText(formatTime(elapsedSeconds));
            updateSelection();
            map.repaint();
        } catch (PositionInvalidException exception) {
            timer.stop();
            running = false;
            playButton.setText("Reprendre");
            statusLabel.setText("Limite du plateau atteinte");
            statusLabel.setForeground(GOLD);
            map.repaint();
        }
    }

    private void togglePlayback() {
        if (running) {
            timer.stop();
            running = false;
            playButton.setText("Reprendre");
            statusLabel.setText("Simulation en pause");
            statusLabel.setForeground(MUTED);
        } else {
            timer.start();
            running = true;
            playButton.setText("Pause");
            statusLabel.setText("Simulation active");
            statusLabel.setForeground(TEAL);
        }
    }

    private void resetSimulation() {
        timer.stop();
        running = false;
        beacons = createBeacons();
        satellites.clear();
        satellites.addAll(createSatellites());
        board.setBoardElements(new ArrayList<BoardElement>(beacons));
        elapsedSeconds = 0;
        selectedBeacon = beacons.get(0);
        initializeTrailsAndColors();
        clockLabel.setText("00:00");
        statusLabel.setText("Simulation réinitialisée");
        statusLabel.setForeground(MUTED);
        playButton.setText("Démarrer");
        refreshBeacons();
        updateSelection();
        map.repaint();
    }

    private void initializeTrailsAndColors() {
        trails.clear();
        beaconColors.clear();
        for (int i = 0; i < beacons.size(); i++) {
            Beacon beacon = beacons.get(i);
            List<Position> trail = new ArrayList<Position>();
            Position position = beacon.getPosition();
            trail.add(new Position(position.getX(), position.getY()));
            trails.put(beacon, trail);
            beaconColors.put(beacon, BEACON_COLORS[i % BEACON_COLORS.length]);
        }
    }

    private List<Beacon> createBeacons() {
        List<Beacon> result = new ArrayList<Beacon>();
        result.add(new Beacon("B-01", new Position(13, 12), new HorizontalMovement(),
                1.8, sensors(new TemperatureSensor("Température"), new OceanCurrentSensor("Courant"))));
        result.add(new Beacon("B-02", new Position(36, 27), new SinusoidalMovement(4.0, 0.12),
                1.35, sensors(new TemperatureSensor("Température"), new SalinitySensor("Salinité"))));
        result.add(new Beacon("B-03", new Position(65, 43), new VerticalMovement(),
                -0.34, sensors(new TurbiditySensor("Turbidité"), new OceanCurrentSensor("Courant"))));
        result.add(new Beacon("B-04", new Position(87, 18), new StationaryMovement(),
                0, sensors(new SalinitySensor("Salinité"))));
        result.add(new Beacon("B-05", new Position(109, 35), new HorizontalMovement(),
                -1.5, sensors(new TemperatureSensor("Température"), new TurbiditySensor("Turbidité"))));
        return result;
    }

    private List<Sensor> sensors(Sensor... sensors) {
        List<Sensor> result = new ArrayList<Sensor>();
        Collections.addAll(result, sensors);
        return result;
    }

    private List<Satellite> createSatellites() {
        List<Satellite> result = new ArrayList<Satellite>();
        Random random = new Random();
        List<Integer> orbitLevels = new ArrayList<Integer>();
        for (int i = 0; i < 4; i++) {
            int orbitLevel;
            boolean separated;
            do {
                orbitLevel = 5 + random.nextInt(51);
                separated = true;
                for (Integer existingLevel : orbitLevels) {
                    if (Math.abs(orbitLevel - existingLevel) < 11) {
                        separated = false;
                        break;
                    }
                }
            } while (!separated);
            orbitLevels.add(orbitLevel);
            double x = 12 + random.nextInt(97);
            result.add(new Satellite(String.format("SAT-%02d", i + 1),
                    new Position(x, orbitLevel), new HorizontalMovement(), -SATELLITE_SPEED, true));
        }
        return result;
    }

    private String movementName(MovementStrategy strategy) {
        if (strategy instanceof HorizontalMovement) {
            return "Déplacement horizontal";
        }
        if (strategy instanceof VerticalMovement) {
            return "Déplacement vertical";
        }
        if (strategy instanceof SinusoidalMovement) {
            return "Trajectoire sinusoïdale";
        }
        return "Position stationnaire";
    }

    private String formatTime(double seconds) {
        int total = (int) seconds;
        return String.format("%02d:%02d", total / 60, total % 60);
    }

    private JLabel label(String text, int size, Color color, boolean bold) {
        JLabel result = new JLabel(text);
        result.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        result.setForeground(color);
        result.setAlignmentX(Component.LEFT_ALIGNMENT);
        return result;
    }

    private JLabel valueLabel(String text) {
        return label(text, 12, TEXT, false);
    }

    public void show() {
        frame.setVisible(true);
        timer.start();
        running = true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BeaconDashboard().show());
    }

    private class BeaconMap extends JPanel {
        private static final int HORIZONTAL_PADDING = 24;
        private static final int VERTICAL_PADDING = 22;
        private static final double SKY_PROPORTION = 0.50;
        private final List<Point> stars = new ArrayList<Point>();
        private boolean dayMode;

        private BeaconMap() {
            setOpaque(false);
            setPreferredSize(new Dimension(780, 500));
            setMinimumSize(new Dimension(560, 420));
            Random starRandom = new Random(73L);
            for (int i = 0; i < 72; i++) {
                stars.add(new Point(starRandom.nextInt(1000), starRandom.nextInt(1000)));
            }
            MouseAdapter interaction = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (isSkyControlAt(event.getX(), event.getY())) {
                        dayMode = !dayMode;
                        setToolTipText(dayMode
                                ? "Cliquer sur le soleil pour repasser en mode nuit"
                                : "Cliquer sur la lune pour passer en mode jour");
                        repaint();
                        return;
                    }
                    Beacon nearest = null;
                    double nearestDistance = 24;
                    for (Beacon beacon : beacons) {
                        Position position = beacon.getPosition();
                        double dx = event.getX() - screenX(position.getX());
                        double dy = event.getY() - screenY(position.getY());
                        double distance = Math.sqrt(dx * dx + dy * dy);
                        if (distance < nearestDistance) {
                            nearest = beacon;
                            nearestDistance = distance;
                        }
                    }
                    if (nearest != null) {
                        selectedBeacon = nearest;
                        refreshBeacons();
                        updateSelection();
                        repaint();
                    }
                }

                @Override
                public void mouseMoved(MouseEvent event) {
                    boolean overSkyControl = isSkyControlAt(event.getX(), event.getY());
                    setCursor(Cursor.getPredefinedCursor(
                            overSkyControl ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    setToolTipText(overSkyControl
                            ? (dayMode
                            ? "Cliquer sur le soleil pour repasser en mode nuit"
                            : "Cliquer sur la lune pour passer en mode jour")
                            : null);
                }
            };
            addMouseListener(interaction);
            addMouseMotionListener(interaction);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            g.setColor(PANEL);
            g.fill(new RoundRectangle2D.Double(0, 0, width - 1, height - 1, 18, 18));
            g.clip(new RoundRectangle2D.Double(0, 0, width, height, 18, 18));

            int left = HORIZONTAL_PADDING;
            int right = width - HORIZONTAL_PADDING;
            int top = VERTICAL_PADDING;
            int bottom = height - VERTICAL_PADDING;
            int surface = surfaceY();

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

            drawSky(g, left, right, top, surface);
            drawOcean(g, left, right, surface, bottom);
            drawSatellites(g, top, surface);
            drawBeacons(g);
            drawMapLabels(g, left, right, surface, bottom);

            g.setClip(null);
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 1, height - 1, 18, 18));
            g.dispose();
        }

        private void drawSky(Graphics2D g, int left, int right, int top, int surface) {
            int skyHeight = surface - top - 36;
            if (!dayMode) {
                for (int i = 0; i < stars.size(); i++) {
                    Point star = stars.get(i);
                    int x = left + star.x * (right - left) / 1000;
                    int y = top + 18 + star.y * skyHeight / 1000;
                    int radius = i % 11 == 0 ? 2 : 1;
                    int alpha = 100 + (i * 37) % 130;
                    g.setColor(new Color(218, 234, 255, alpha));
                    g.fill(new Ellipse2D.Double(x - radius, y - radius,
                            radius * 2 + 1, radius * 2 + 1));
                    if (i % 13 == 0) {
                        g.draw(new Line2D.Double(x - 3, y, x + 3, y));
                        g.draw(new Line2D.Double(x, y - 3, x, y + 3));
                    }
                }
            }

            g.setColor(dayMode
                    ? new Color(34, 81, 110, 75)
                    : new Color(130, 157, 181, 45));
            g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                    1, new float[]{2, 7}, 0));
            for (Satellite satellite : satellites) {
                int y = orbitY(top, surface, satellite);
                g.draw(new Line2D.Double(left + 18, y, right - 16, y));
                g.draw(new Line2D.Double(right - 21, y - 5, right - 16, y));
                g.draw(new Line2D.Double(right - 21, y + 5, right - 16, y));
            }
            if (dayMode) {
                drawSun(g, skyControlX(), skyControlY());
            } else {
                drawMoon(g, skyControlX(), skyControlY());
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(dayMode
                    ? new Color(34, 81, 110, 180)
                    : new Color(130, 157, 181, 180));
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
                double innerRadius = 13;
                double outerRadius = 17;
                g.draw(new Line2D.Double(
                        x + Math.cos(angle) * innerRadius,
                        y + Math.sin(angle) * innerRadius,
                        x + Math.cos(angle) * outerRadius,
                        y + Math.sin(angle) * outerRadius));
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
            for (Satellite satellite : satellites) {
                Position position = satellite.getPosition();
                int x = screenX(position.getX());
                int y = orbitY(top, surface, satellite);
                List<Position> trail = trails.get(satellite);
                if (trail != null && trail.size() > 1) {
                    for (int point = 1; point < trail.size(); point++) {
                        float alpha = 0.08f + 0.60f * point / trail.size();
                        g.setColor(new Color(110, 163, 183, (int) (255 * alpha)));
                        g.setStroke(new BasicStroke(1.8f));
                        Position previous = trail.get(point - 1);
                        Position current = trail.get(point);
                        g.draw(new Line2D.Double(screenX(previous.getX()), y,
                                screenX(current.getX()), y));
                    }
                }
                drawSatellite(g, x, y);
                g.setFont(new Font("SansSerif", Font.BOLD, 9));
                g.setColor(new Color(218, 228, 238));
                int labelWidth = g.getFontMetrics().stringWidth(satellite.getLabel());
                g.drawString(satellite.getLabel(), x - labelWidth / 2, y + 27);
            }
        }

        private void drawSatellite(Graphics2D g, int x, int y) {
            Graphics2D satellite = (Graphics2D) g.create();
            satellite.translate(x, y);
            satellite.setColor(new Color(76, 115, 145));
            satellite.fillRect(-20, -3, 13, 6);
            satellite.fillRect(7, -3, 13, 6);
            satellite.setColor(new Color(157, 180, 203));
            satellite.fillRoundRect(-5, -4, 10, 8, 2, 2);
            satellite.setColor(new Color(224, 232, 241));
            satellite.fillRect(-1, -3, 2, 6);
            satellite.dispose();
        }

        private void drawBeacons(Graphics2D g) {
            for (Beacon beacon : beacons) {
                List<Position> trail = trails.get(beacon);
                Color color = beaconColors.get(beacon);
                if (trail != null && trail.size() > 1) {
                    for (int i = 1; i < trail.size(); i++) {
                        float alpha = 0.08f + 0.60f * i / trail.size();
                        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (255 * alpha)));
                        g.setStroke(new BasicStroke(2.0f));
                        Position previous = trail.get(i - 1);
                        Position current = trail.get(i);
                        g.draw(new Line2D.Double(screenX(previous.getX()), screenY(previous.getY()),
                                screenX(current.getX()), screenY(current.getY())));
                    }
                }
                drawBeacon(g, beacon, color);
            }
        }

        private void drawBeacon(Graphics2D g, Beacon beacon, Color color) {
            Position position = beacon.getPosition();
            int x = screenX(position.getX());
            int y = screenY(position.getY());
            if (beacon == selectedBeacon) {
                g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
                g.fill(new Ellipse2D.Double(x - 18, y - 18, 36, 36));
                g.setColor(color);
                g.setStroke(new BasicStroke(1.5f));
                g.draw(new Ellipse2D.Double(x - 13, y - 13, 26, 26));
            }

            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(7, 34, 49, 220));
            g.draw(new Line2D.Double(x, y - 5, x, y - 15));
            g.draw(new Line2D.Double(x - 5, y - 11, x + 5, y - 11));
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
            int textWidth = g.getFontMetrics(new Font("SansSerif", Font.BOLD, 10)).stringWidth(name);
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(beacon == selectedBeacon ? color : new Color(236, 244, 246));
            g.drawString(name, x - textWidth / 2, y + 25);
        }

        private void drawMapLabels(Graphics2D g, int left, int right, int surface, int bottom) {
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(new Color(237, 255, 247, 185));
            g.drawString("0 m", left + 2, surface - 5);
            for (int i = 1; i <= 4; i++) {
                double depth = board.getHeight() * i / 4.0;
                int y = screenY(depth);
                g.drawString(String.format(java.util.Locale.FRANCE, "%.0f m", depth), left + 2, y - 5);
            }
            g.setColor(new Color(228, 244, 240, 170));
            g.drawString("ZONE OCÉANIQUE", right - 112, surface + 20);
        }

        private int screenX(double x) {
            int usableWidth = getWidth() - HORIZONTAL_PADDING * 2;
            return HORIZONTAL_PADDING + (int) Math.round(x / board.getWidth() * usableWidth);
        }

        private int screenY(double y) {
            int top = surfaceY();
            int bottom = getHeight() - VERTICAL_PADDING - 28;
            return top + (int) Math.round(y / board.getHeight() * (bottom - top));
        }

        private int orbitY(int top, int surface, Satellite satellite) {
            int margin = 20;
            double relativeY = satellite.getPosition().getY() / board.getHeight();
            return top + margin + (int) Math.round(relativeY * (surface - top - margin * 2));
        }

        private int surfaceY() {
            return VERTICAL_PADDING + (int) ((getHeight() - VERTICAL_PADDING * 2) * SKY_PROPORTION);
        }
    }

    private static class CardPanel extends JPanel {
        @Serial
        private static final long serialVersionUID = 1L;
        private final Color fill;
        private final Color outline;

        private CardPanel(Color fill, Color outline) {
            this.fill = fill;
            this.outline = outline;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g.setColor(outline);
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 16, 16));
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
