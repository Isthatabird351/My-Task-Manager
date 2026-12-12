import javax.swing.JComponent;
import java.awt.*;

// The little circle next to each task:
// empty when it's not done, green with a check mark when it is
public class CheckCircle extends JComponent {
    private boolean done = false;

    CheckCircle() {
        setPreferredSize(new Dimension(26, 26));
    }

    void setDone(boolean done) {
        this.done = done;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (done) {
            // Green circle, then draw the check mark with two white lines
            g2.setColor(Theme.GREEN);
            g2.fillOval(1, 1, 24, 24);
            g2.setColor(Color.WHITE);
            g2.drawLine(8, 13, 12, 17);
            g2.drawLine(12, 17, 19, 9);
        } else {
            // Just an empty ring (darker than before so it's easy to see)
            g2.setColor(Theme.MUTED);
            g2.drawOval(2, 2, 22, 22);
        }
        g2.dispose();
    }
}