package simulation.ui.panels;

import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.Serial;
import java.util.Objects;

/**
 * Rounded bottom playback control bar providing Play/Pause, Reset, speed multiplier slider,
 * active transmission indicator, elapsed simulation clock, and status badge.
 */
public class ControlBarPanel extends SimulationTheme.RoundedPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Button toggling simulation playback. */
    private final JButton playButton;
    /** Slider controlling the simulation speed multiplier. */
    private final JSlider speedSlider;
    /** Label displaying the formatted speed multiplier. */
    private final JLabel speedLabel;
    /** Pill badge indicating the number of active beacon-to-satellite transfers. */
    private final SimulationTheme.PillBadge transferBadge;
    /** Label displaying the formatted elapsed simulation clock. */
    private final JLabel clockLabel;
    /** Pill badge displaying the current simulation status. */
    private final SimulationTheme.PillBadge statusBadge;

    /**
     * Creates the playback control bar wired to play/pause and reset callbacks.
     *
     * @param onTogglePlayback callback invoked when the play/pause button is clicked
     * @param onReset          callback invoked when the reset button is clicked
     */
    public ControlBarPanel(Runnable onTogglePlayback, Runnable onReset) {
        super(SimulationTheme.CARD_RADIUS, SimulationTheme.SURFACE, SimulationTheme.BORDER, 10);
        Objects.requireNonNull(onTogglePlayback, "onTogglePlayback must not be null");
        Objects.requireNonNull(onReset, "onReset must not be null");

        setLayout(new BorderLayout(16, 0));

        playButton = new SimulationTheme.RoundedButton("Pause", true);
        playButton.addActionListener(event -> onTogglePlayback.run());

        JButton resetButton = new SimulationTheme.RoundedButton("Réinitialiser", false);
        resetButton.addActionListener(event -> onReset.run());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(playButton);
        buttons.add(resetButton);

        speedLabel = SimulationTheme.label("1,0×", 12, SimulationTheme.TEXT, true);
        speedSlider = new JSlider(1, 30, 10);
        speedSlider.setOpaque(false);
        speedSlider.setFocusable(false);
        speedSlider.setPreferredSize(new Dimension(160, 24));
        speedSlider.addChangeListener(event ->
                speedLabel.setText(SimulationFormatter.formatSpeedMultiplier(getSpeedMultiplier())));

        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        speedPanel.setOpaque(false);
        speedPanel.add(SimulationTheme.label("Vitesse", 11, SimulationTheme.MUTED, true));
        speedPanel.add(speedSlider);
        speedPanel.add(speedLabel);

        transferBadge = new SimulationTheme.PillBadge("Aucun transfert", SimulationTheme.MUTED);

        clockLabel = SimulationTheme.valueLabel("00:00");
        clockLabel.setFont(new Font(SimulationTheme.FONT_MONO, Font.BOLD, 16));

        statusBadge = new SimulationTheme.PillBadge("Active", SimulationTheme.STATE_COLLECTING);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        info.setOpaque(false);
        info.add(transferBadge);
        info.add(clockLabel);
        info.add(statusBadge);

        add(buttons, BorderLayout.WEST);
        add(speedPanel, BorderLayout.CENTER);
        add(info, BorderLayout.EAST);
    }

    /**
     * Returns the simulation speed multiplier selected on the slider (from {@code 0.1} to {@code 3.0}).
     *
     * @return current speed multiplier
     */
    public double getSpeedMultiplier() {
        return speedSlider.getValue() / 10.0;
    }

    /**
     * Updates the displayed simulation clock.
     *
     * @param seconds total elapsed simulation seconds
     */
    public void setElapsedSeconds(double seconds) {
        clockLabel.setText(SimulationFormatter.formatTime(seconds));
    }

    /**
     * Updates the active data-transfer pill badge.
     *
     * @param activeTransfers number of beacons currently transmitting to a satellite
     */
    public void setActiveTransfers(int activeTransfers) {
        if (activeTransfers > 0) {
            String label = activeTransfers == 1
                    ? "⇄ 1 transfert actif"
                    : "⇄ " + activeTransfers + " transferts actifs";
            transferBadge.setBadge(label, SimulationTheme.STATE_TRANSMITTING);
        } else {
            transferBadge.setBadge("Aucun transfert", SimulationTheme.MUTED);
        }
    }

    /**
     * Updates the label of the play/pause toggle button.
     *
     * @param text new button label
     */
    public void setPlayButtonText(String text) {
        playButton.setText(text);
    }

    /**
     * Updates the status pill badge text and semantic color.
     *
     * @param text  status message to display
     * @param color semantic accent color for the status badge
     */
    public void setStatus(String text, Color color) {
        statusBadge.setBadge(text, color);
    }
}
