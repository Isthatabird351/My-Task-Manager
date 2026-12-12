import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;

// The calendar itself: month name with arrows, a row of weekday names,
// and a grid of days. Click a day to pick it.
public class CalendarPanel extends JPanel {
    private YearMonth month;                 // which month we're showing right now
    private final LocalDate selected;        // the date that was picked before opening
    private final Consumer<LocalDate> onPick; // what to do when a day is clicked
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel grid = new JPanel(new GridLayout(7, 7, 2, 2));

    CalendarPanel(LocalDate selected, Consumer<LocalDate> onPick) {
        super(new BorderLayout(0, 8));
        this.selected = selected;
        this.onPick = onPick;
        this.month = YearMonth.from(selected);

        setBackground(Theme.CARD);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top: [<]  December 2026  [>]
        JButton prev = new ArrowButton(true);
        JButton next = new ArrowButton(false);
        prev.addActionListener(e -> { month = month.minusMonths(1); refresh(); });
        next.addActionListener(e -> { month = month.plusMonths(1);  refresh(); });

        monthLabel.setFont(Theme.FONT_BOLD);
        monthLabel.setForeground(Theme.TEXT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(prev, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);

        // Bottom: a quick "Today" shortcut
        JButton today = new JButton("Today");
        today.setFont(Theme.FONT_LABEL);
        today.setForeground(Theme.ACCENT);
        today.setContentAreaFilled(false);
        today.setBorderPainted(false);
        today.setFocusPainted(false);
        today.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        today.addActionListener(e -> onPick.accept(LocalDate.now()));

        grid.setOpaque(false);

        add(top, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(today, BorderLayout.SOUTH);
        refresh();
    }

    // Rebuilds the grid for whatever month we're on
    private void refresh() {
        monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.US)
                + " " + month.getYear());
        grid.removeAll();

        // Weekday names across the top (Sunday first)
        String[] names = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String name : names) {
            JLabel l = new JLabel(name, SwingConstants.CENTER);
            l.setFont(Theme.FONT_LABEL);
            l.setForeground(Theme.MUTED);
            grid.add(l);
        }

        // Work out which date goes in the top-left box.
        // getValue() is 1 for Monday ... 7 for Sunday, and % 7 turns Sunday into 0.
        LocalDate first = month.atDay(1);
        LocalDate cell = first.minusDays(first.getDayOfWeek().getValue() % 7);
        LocalDate today = LocalDate.now();

        // 6 rows of 7 days is always enough to show any month
        for (int i = 0; i < 42; i++) {
            final LocalDate day = cell;
            boolean inMonth = YearMonth.from(day).equals(month);
            boolean isPast = day.isBefore(today);

            DayButton button = new DayButton(day.getDayOfMonth(), inMonth, isPast,
                    day.equals(selected), day.equals(today));
            if (!isPast) {
                button.addActionListener(e -> onPick.accept(day));
            }
            grid.add(button);
            cell = cell.plusDays(1);
        }
        grid.revalidate();
        grid.repaint();
    }
}