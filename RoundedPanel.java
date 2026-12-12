import javax.swing.JPanel;
import java.awt.*;

// A cream panel with rounded corners and a thin border.
// Swing doesn't have one built in, so I made my own.
public class RoundedPanel extends JPanel {
    RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false); // we paint the background ourselves
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}