import javax.swing.JButton;
import java.awt.*;

// One day in the calendar grid
public class DayButton extends JButton {
    private final boolean isSelected;
    private final boolean isToday;
    private final boolean isPast;

    DayButton(int number, boolean inMonth, boolean isPast, boolean isSelected, boolean isToday) {
        super(String.valueOf(number));
        this.isSelected = isSelected;
        this.isToday = isToday;
        this.isPast = isPast;

        setFont(Theme.FONT_BODY);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(38, 34));
        setEnabled(!isPast); // past days can't be clicked

        if (isSelected) {
            setForeground(Color.WHITE);
        } else if (isPast) {
            setForeground(new Color(196, 178, 156)); // faded: these days are not pickable
        } else if (!inMonth) {
            setForeground(Theme.MUTED);               // days from the next/previous month
        } else {
            setForeground(Theme.TEXT);
        }
        if (!isPast) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (isSelected) {
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
        } else if (getModel().isRollover() && !isPast) {
            g2.setColor(Theme.SELECTED);
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
        }
        if (isToday && !isSelected) {
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        }
        g2.dispose();

        // Draw the number ourselves so a disabled button keeps its faded color
        // (Swing normally swaps in its own grey for disabled buttons)
        Graphics2D t = (Graphics2D) g.create();
        t.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        t.setFont(getFont());
        t.setColor(getForeground());
        FontMetrics fm = t.getFontMetrics();
        t.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        t.dispose();
    }
}