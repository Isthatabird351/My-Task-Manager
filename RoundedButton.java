import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// A rounded button that gets darker when you hover over it.
// Same story here: the normal Swing button looks pretty dated, so I painted my own.
public class RoundedButton extends JButton {
    private final Color normal;
    private final Color hover;

    RoundedButton(String text, Color normal, Color hover) {
        super(text);
        this.normal = normal;
        this.hover = hover;
        setFont(Theme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false); // turn off the default look, we draw it below
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(12, 22, 12, 22));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Darker shade when the mouse is on it or it's being pressed
        g2.setColor(getModel().isRollover() || getModel().isPressed() ? hover : normal);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g); // then the text goes on top
    }
}