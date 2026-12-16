package simulation.ui.dialogs;

import core.common.Position;
import core.elements.Beacon;
import core.elements.Measure;
import core.elements.Sensor;
import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;
import java.util.Locale;

/**
 * Modal dialog displaying all measures currently stored in a beacon's memory.
 */
public final class MeasuresDialog {

    private MeasuresDialog() {
    }

    /**
     * Opens the modal table dialog for the given beacon.
     *
     * @param owner  parent frame
     * @param beacon beacon whose collected data should be displayed
     */
    public static void show(Frame owner, Beacon beacon) {
        if (beacon == null) {
            return;
        }
        List<Measure> measures = beacon.getMeasures();
        List<Sensor> sensors = beacon.getSensors();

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
            String sensorName = measure.getSensorLabel();
            if (sensorName == null) {
                sensorName = sensors.isEmpty() ? "Inconnu" : sensors.get(i % sensors.size()).getLabel();
            }
            model.addRow(new Object[]{
                    i + 1,
                    String.format(Locale.FRANCE, "%.2f", measure.getTime()),
                    sensorName,
                    SimulationFormatter.formatMeasureValue(measure.getValue()),
                    SimulationFormatter.formatPosition(position)
            });
        }

        JTable table = createStyledTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(SimulationTheme.SURFACE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        SimulationTheme.RoundedPanel tableCard = new SimulationTheme.RoundedPanel(
                SimulationTheme.ITEM_RADIUS, SimulationTheme.SURFACE, SimulationTheme.BORDER, 6);
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(SimulationTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        content.add(
                SimulationTheme.label(
                        SimulationFormatter.formatMeasureCount(measures.size())
                                + (measures.size() <= 1 ? " collectée par " : " collectées par ")
                                + beacon.getLabel(),
                        13, SimulationTheme.TEXT, true),
                BorderLayout.NORTH
        );
        content.add(tableCard, BorderLayout.CENTER);

        JDialog dialog = new JDialog(owner, "Mesures — " + beacon.getLabel(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JButton closeButton = new SimulationTheme.RoundedButton("Fermer", true);
        closeButton.addActionListener(event -> dialog.dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(closeButton);
        content.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setSize(740, 420);
        dialog.setMinimumSize(new Dimension(560, 280));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(SimulationTheme.BORDER);
        table.setSelectionBackground(SimulationTheme.ROW_SELECTED_BG);
        table.setSelectionForeground(SimulationTheme.TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font(SimulationTheme.FONT_SANS, Font.BOLD, 11));
        table.getTableHeader().setBackground(SimulationTheme.SURFACE_ALT);
        table.getTableHeader().setForeground(SimulationTheme.TEXT_SECONDARY);

        DefaultTableCellRenderer zebraRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? SimulationTheme.SURFACE : SimulationTheme.SURFACE_ALT);
                    setForeground(SimulationTheme.TEXT);
                }
                return this;
            }
        };
        for (int col = 0; col < model.getColumnCount(); col++) {
            table.getColumnModel().getColumn(col).setCellRenderer(zebraRenderer);
        }
        return table;
    }
}
