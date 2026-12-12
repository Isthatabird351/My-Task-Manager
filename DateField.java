import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// The date box. It looks like "Dec 3, 2026 ▾" and when you click it,
// a little calendar pops open underneath so you can click a day.
public class DateField extends JButton {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private LocalDate date = LocalDate.now();

    DateField() {
        setFont(Theme.FONT_BODY);
        setForeground(Theme.TEXT);
        setBackground(Theme.CARD);
        setOpaque(true);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setHorizontalAlignment(SwingConstants.CENTER);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Extra space on the right so the text doesn't run into the arrow
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(0, 0, 0, 22)));
        setPreferredSize(new Dimension(140, 40));
        refreshText();

        // Light highlight while the mouse is over it, so it feels clickable
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBackground(Theme.HOVER_BG); }
            @Override public void mouseExited(MouseEvent e)  { setBackground(Theme.CARD); }
        });

        addActionListener(e -> showCalendar());
    }

    LocalDate getDate() {
        return date;
    }

    void setDate(LocalDate date) {
        this.date = date;
        refreshText();
    }

    private void refreshText() {
        setText(date.format(FORMAT));
    }

    // Draws the little down arrow on the right with lines,
    // so it works on every computer (no special character needed)
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.MUTED);
        int x = getWidth() - 18;
        int y = getHeight() / 2;
        g2.drawLine(x - 4, y - 2, x, y + 2);
        g2.drawLine(x, y + 2, x + 4, y - 2);
        g2.dispose();
    }

    // Opens the calendar just below the box
    private void showCalendar() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        popup.add(new CalendarPanel(date, picked -> {
            setDate(picked);
            popup.setVisible(false);
        }));
        popup.show(this, 0, getHeight() + 4);
    }
}