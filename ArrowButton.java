import javax.swing.JButton;
import java.awt.*;

// The < and > buttons for changing months.
// The arrow is drawn with two lines, so there's no special character to go missing.
public class ArrowButton extends JButton {
    private final boolean pointsLeft;

    ArrowButton(boolean pointsLeft) {
        this.pointsLeft = pointsLeft;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(36, 30));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(getModel().isRollover() ? Theme.ACCENT : Theme.TEXT);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        if (pointsLeft) {
            g2.drawLine(cx + 3, cy - 6, cx - 3, cy);
            g2.drawLine(cx - 3, cy, cx + 3, cy + 6);
        } else {
            g2.drawLine(cx - 3, cy - 6, cx + 3, cy);
            g2.drawLine(cx + 3, cy, cx - 3, cy + 6);
        }
        g2.dispose();
    }
}