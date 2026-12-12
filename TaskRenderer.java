import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Controls how each row in the list looks:
// [check circle]  Task title
//                 Dec 3, 2026, 9:00 AM  ->  Dec 3, 2026, 10:00 AM
public class TaskRenderer extends JPanel implements ListCellRenderer<Task> {
    // Turns a date into text like "Dec 3, 2026, 9:30 AM" (now with the year!)
    private final DateTimeFormatter dateTimeFormatter =
            DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a", Locale.US);
    private final CheckCircle circle = new CheckCircle();
    private final JLabel titleLabel = new JLabel();
    private final JLabel timeLabel = new JLabel();

    TaskRenderer() {
        setLayout(new BorderLayout(14, 0));
        // Thin line under each row, plus some breathing room inside
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(8, 14, 8, 14)));

        titleLabel.setFont(Theme.FONT_TASK);
        timeLabel.setFont(Theme.FONT_SMALL);
        timeLabel.setForeground(Theme.GRAY);

        // Title on top, dates under it
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(timeLabel);

        // This little wrapper keeps the circle centered vertically
        JPanel circleHolder = new JPanel(new GridBagLayout());
        circleHolder.setOpaque(false);
        circleHolder.add(circle);

        add(circleHolder, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    // Swing calls this once for every row, so we just fill in that row's info
    @Override
    public Component getListCellRendererComponent(JList<? extends Task> list, Task task,
                                                  int index, boolean isSelected,
                                                  boolean cellHasFocus) {
        circle.setDone(task.done);

        String safe = UiHelpers.escapeHtml(task.title);
        if (task.done) {
            // Finished tasks get greyed out with a line through them
            titleLabel.setText("<html><strike>" + safe + "</strike></html>");
            titleLabel.setForeground(Theme.MUTED);
        } else {
            titleLabel.setText("<html>" + safe + "</html>");
            titleLabel.setForeground(Theme.TEXT);
        }

        // (\u2192 is an arrow)
        timeLabel.setText(task.start.format(dateTimeFormatter)
                + "  \u2192  " + task.end.format(dateTimeFormatter));

        setBackground(isSelected ? Theme.SELECTED : Theme.CARD);
        return this;
    }
}