package simulation.ui.components;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.Serial;

/**
 * Rounded card container with solid fill and subtle border.
 */
public class CardPanel extends JPanel {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Background fill color of the card. */
    private final Color fill;
    /** Border stroke color of the card. */
    private final Color outline;

    /**
     * Creates a rounded card panel with the specified background fill and border colors.
     *
     * @param fill    background fill color
     * @param outline border stroke color
     */
    public CardPanel(Color fill, Color outline) {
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
