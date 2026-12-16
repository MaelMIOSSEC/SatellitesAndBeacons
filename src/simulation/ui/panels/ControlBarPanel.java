package simulation.ui.panels;

import simulation.ui.SimulationFormatter;
import simulation.ui.SimulationTheme;
import simulation.ui.components.CardPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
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
 * Bottom playback control bar (Play/Pause, Reset, speed multiplier slider, clock, and status).
 */
public class ControlBarPanel extends CardPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Button toggling simulation playback. */
    private final JButton playButton;
    /** Slider controlling the simulation speed multiplier. */
    private final JSlider speedSlider;
    /** Label displaying the formatted speed multiplier. */
    private final JLabel speedLabel;
    /** Label displaying the formatted elapsed simulation clock. */
    private final JLabel clockLabel;
    /** Colored indicator dot next to the status text. */
    private final JLabel statusDot;
    /** Label displaying the current simulation status message. */
    private final JLabel statusLabel;

    /**
     * Creates the playback control bar wired to play/pause and reset callbacks.
     *
     * @param onTogglePlayback callback invoked when the play/pause button is clicked
     * @param onReset          callback invoked when the reset button is clicked
     */
    public ControlBarPanel(Runnable onTogglePlayback, Runnable onReset) {
        super(SimulationTheme.PANEL, SimulationTheme.BORDER);
        Objects.requireNonNull(onTogglePlayback, "onTogglePlayback must not be null");
        Objects.requireNonNull(onReset, "onReset must not be null");

        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        setPreferredSize(new Dimension(0, 68));

        playButton = new JButton("Pause");
        SimulationTheme.styleButton(playButton, true);
        playButton.addActionListener(event -> onTogglePlayback.run());

        JButton resetButton = new JButton("Réinitialiser");
        SimulationTheme.styleButton(resetButton, false);
        resetButton.addActionListener(event -> onReset.run());

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.add(playButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(resetButton);

        speedLabel = SimulationTheme.valueLabel("1,0×");
        speedSlider = new JSlider(1, 30, 10);
        speedSlider.setOpaque(false);
        speedSlider.setFocusable(false);
        speedSlider.setPreferredSize(new Dimension(160, 28));
        speedSlider.addChangeListener(event ->
                speedLabel.setText(SimulationFormatter.formatSpeedMultiplier(getSpeedMultiplier())));

        JPanel speedPanel = new JPanel(new BorderLayout(10, 0));
        speedPanel.setOpaque(false);
        speedPanel.add(SimulationTheme.label("VITESSE", 9, SimulationTheme.MUTED, true), BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.CENTER);
        speedPanel.add(speedLabel, BorderLayout.EAST);

        clockLabel = SimulationTheme.valueLabel("00:00");
        clockLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        statusDot = SimulationTheme.label("●", 10, SimulationTheme.TEAL, true);
        statusLabel = SimulationTheme.valueLabel("Simulation active");

        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        info.setOpaque(false);
        info.add(clockLabel);
        info.add(statusDot);
        info.add(statusLabel);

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
     * Updates the label of the play/pause toggle button.
     *
     * @param text new button label
     */
    public void setPlayButtonText(String text) {
        playButton.setText(text);
    }

    /**
     * Updates the status indicator text and accent dot color.
     *
     * @param text  status message to display
     * @param color accent color for both the indicator dot and label
     */
    public void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
        statusDot.setForeground(color);
    }
}
