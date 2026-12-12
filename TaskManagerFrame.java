import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

// The main window: builds the screen and handles what the buttons do.
public class TaskManagerFrame extends JFrame {

    // ---------- STUFF ON THE SCREEN ----------
    private DefaultListModel<Task> taskModel; // the actual list of tasks
    private JList<Task> taskList;             // the thing that draws that list
    private JLabel statsLabel;                // "3 tasks · 1 done" up in the header

    private JTextField taskInput;             // where I type the task name
    private DateField startDateField;         // start date picker (click it for a calendar)
    private JSpinner startTimeSpinner;        // start time picker
    private DateField endDateField;           // end date picker (click it for a calendar)
    private JSpinner endTimeSpinner;          // end time picker

    // ---------- BUILDING THE WINDOW ----------
    public TaskManagerFrame() {
        setTitle("My Task Manager🎀");
        setSize(900, 860);
        setMinimumSize(new Dimension(760, 680)); // so nobody can squish it too small
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // puts the window in the middle of the screen

        // This panel holds the whole window
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // Colorful bar at the top
        root.add(buildHeader(), BorderLayout.NORTH);

        // Everything under the header: input box, list, buttons
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 24, 24));
        body.add(buildInputCard(), BorderLayout.NORTH);
        body.add(buildListSection(), BorderLayout.CENTER);
        body.add(buildButtonBar(), BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        updateStats(); // so the header says "0 tasks" right away
        setVisible(true);
    }

    // The chocolate bar at the top: title in the middle, task count on the right
    private JComponent buildHeader() {
        // A normal panel with one solid color behind it
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Theme.ACCENT);
        // Roomier padding, plus a thin darker line along the bottom edge
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Theme.ACCENT_DARK),
                new EmptyBorder(34, 32, 32, 32)));

        // White text is easy to read on the dark header
        // The words use the normal font, the ribbon uses the emoji font
        JLabel titleText = new JLabel("My Task Manager");
        titleText.setFont(Theme.FONT_TITLE);
        titleText.setForeground(Color.WHITE);

        JLabel titleEmoji = new JLabel("\uD83C\uDF80"); // 🎀
        titleEmoji.setFont(Theme.FONT_EMOJI);
        titleEmoji.setForeground(Color.WHITE);

        JPanel title = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        title.setOpaque(false);
        title.add(titleText);
        title.add(titleEmoji);

        JLabel subtitle = new JLabel("Plan your day. Select tasks, then press Complete.", SwingConstants.CENTER);
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Color.WHITE);

        // Title on top, subtitle right under it
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 10));
        center.setOpaque(false);
        center.add(title);
        center.add(subtitle);

        // The task counter on the right side
        statsLabel = new JLabel();
        statsLabel.setFont(Theme.FONT_STATS);
        statsLabel.setForeground(Color.WHITE);
        statsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // Invisible spacer on the left that copies the stats label's width,
        // so the title stays in the true middle of the window
        JLabel spacer = new JLabel() {
            @Override
            public Dimension getPreferredSize() {
                return statsLabel.getPreferredSize();
            }
        };

        header.add(spacer, BorderLayout.WEST);
        header.add(center, BorderLayout.CENTER);
        header.add(statsLabel, BorderLayout.EAST);
        return header;
    }

    // The card where I type a task and pick when it starts and ends
    private JComponent buildInputCard() {
        taskInput = UiHelpers.createField("What do you need to do?");

        startDateField = new DateField();
        startTimeSpinner = TimeHelpers.createTimeSpinner();
        endDateField = new DateField();
        endTimeSpinner = TimeHelpers.createTimeSpinner();
        resetTimes(); // fill the pickers with sensible starting values

        RoundedButton addButton = new RoundedButton("Add Task", Theme.ACCENT, Theme.ACCENT_DARK);

        // Top row: the text box with the Add button next to it
        JPanel taskRow = new JPanel(new BorderLayout(10, 0));
        taskRow.setOpaque(false);
        taskRow.add(taskInput, BorderLayout.CENTER);
        taskRow.add(addButton, BorderLayout.EAST);

        // Bottom row: all the dates and times on a single line
        // START | date | time | END | date | time
        JPanel timeRow = new JPanel(new GridBagLayout());
        timeRow.setOpaque(false);
        UiHelpers.addToRow(timeRow, UiHelpers.createLabel("START"), 0, 0.4);
        UiHelpers.addToRow(timeRow, startDateField,       1, 1.4);
        UiHelpers.addToRow(timeRow, startTimeSpinner,     2, 1.0);
        UiHelpers.addToRow(timeRow, UiHelpers.createLabel("END"),   3, 0.4);
        UiHelpers.addToRow(timeRow, endDateField,         4, 1.4);
        UiHelpers.addToRow(timeRow, endTimeSpinner,       5, 1.0);

        // Stack the two rows on top of each other
        JPanel rows = new JPanel(new BorderLayout(0, 12));
        rows.setOpaque(false);
        rows.add(taskRow, BorderLayout.NORTH);
        rows.add(timeRow, BorderLayout.SOUTH);

        // Wrap it all in a rounded card with a little heading
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.add(UiHelpers.createHeading("NEW TASK"), BorderLayout.NORTH);
        card.add(rows, BorderLayout.CENTER);

        // Clicking Add or hitting Enter both add the task
        addButton.addActionListener(e -> addTask());
        taskInput.addActionListener(e -> addTask());

        return card;
    }

    // The task list, plus the little "YOUR TASKS" heading above it
    private JComponent buildListSection() {
        taskModel = new DefaultListModel<>();

        // Any time the list changes (add, delete, complete), refresh the counter in the header
        taskModel.addListDataListener(new ListDataListener() {
            @Override public void intervalAdded(ListDataEvent e)   { updateStats(); }
            @Override public void intervalRemoved(ListDataEvent e) { updateStats(); }
            @Override public void contentsChanged(ListDataEvent e) { updateStats(); }
        });

        // The list itself. When it's empty I draw a friendly message in the middle
        // so it doesn't just look like a blank box.
        taskList = new JList<Task>(taskModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (taskModel.isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Theme.MUTED);
                    g2.setFont(Theme.FONT_BODY);
                    String message = "No tasks yet. Add your first task above!";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(message, (getWidth() - fm.stringWidth(message)) / 2, getHeight() / 2);
                    g2.dispose();
                }
            }
        };
        taskList.setBackground(Theme.CARD);
        taskList.setFixedCellHeight(64);
        taskList.setCellRenderer(new TaskRenderer());

        // Ctrl-click or Shift-click lets you pick more than one task
        taskList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Bonus: double-clicking a task opens it for editing
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editTask();
                }
            }
        });

        // Scroll bar for when there are lots of tasks
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.CARD);

        // Rounded card around the list
        RoundedPanel listCard = new RoundedPanel(new BorderLayout());
        listCard.setBorder(new EmptyBorder(6, 6, 6, 6));
        listCard.add(scrollPane, BorderLayout.CENTER);

        // Heading on top, card underneath
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);
        section.add(UiHelpers.createHeading("YOUR TASKS"), BorderLayout.NORTH);
        section.add(listCard, BorderLayout.CENTER);
        return section;
    }

    // The four buttons along the bottom
    private JComponent buildButtonBar() {
        RoundedButton completeButton = new RoundedButton("Complete", Theme.GREEN, Theme.GREEN_DARK);
        RoundedButton editButton     = new RoundedButton("Edit", Theme.OCHRE, Theme.OCHRE_DARK);
        RoundedButton deleteButton   = new RoundedButton("Delete", Theme.RED, Theme.RED_DARK);
        RoundedButton clearButton    = new RoundedButton("Clear All", Theme.GRAY, Theme.GRAY_DARK);

        // Four equal-sized buttons in a row
        JPanel bar = new JPanel(new GridLayout(1, 4, 12, 0));
        bar.setOpaque(false);
        bar.add(completeButton);
        bar.add(editButton);
        bar.add(deleteButton);
        bar.add(clearButton);

        // Hook each button up to what it should do
        completeButton.addActionListener(e -> completeTask());
        editButton.addActionListener(e -> editTask());
        deleteButton.addActionListener(e -> deleteTask());
        clearButton.addActionListener(e -> clearTask());
        return bar;
    }

    // ---------- WHAT THE BUTTONS DO ----------

    // Adds a new task, but only if everything checks out
    private void addTask() {
        String title = taskInput.getText().trim();

        // First check: no empty tasks
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a task");
            return;
        }

        // Make sure anything typed in the time boxes is saved before we read it
        commitTimeEdits();

        // Stick each date and its time together so they're easier to compare
        LocalDateTime start = LocalDateTime.of(
                startDateField.getDate(), TimeHelpers.spinnerToTime(startTimeSpinner));
        LocalDateTime end = LocalDateTime.of(
                endDateField.getDate(), TimeHelpers.spinnerToTime(endTimeSpinner));
        LocalDateTime now = LocalDateTime.now();

        // Second check: no scheduling things in the past
        if (!start.isAfter(now)) {
            JOptionPane.showMessageDialog(this, "Start date and time already has passed");
            return;
        }
        if (!end.isAfter(now)) {
            JOptionPane.showMessageDialog(this, "End date and time already has passed");
            return;
        }

        // Third check: a task can't finish before it starts
        if (!end.isAfter(start)) {
            JOptionPane.showMessageDialog(this, "End must be after the start");
            return;
        }

        // All good! Add it and scroll down so the new task is visible
        taskModel.addElement(new Task(title, start, end));
        taskList.ensureIndexIsVisible(taskModel.size() - 1);

        // Get the form ready for the next task
        taskInput.setText("");
        resetTimes();
    }

    // Flips the selected tasks between done and not done
    // (so pressing it twice undoes it)
    private void completeTask() {
        int[] selected = taskList.getSelectedIndices();

        // Nothing picked? Let the user know
        if (selected.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select a task");
            return;
        }

        for (int index : selected) {
            Task task = taskModel.get(index);
            task.done = !task.done;
            // Setting it back into the list is what makes the row redraw
            taskModel.set(index, task);
        }
    }

    // Opens a small window to fix a task's name, start or end
    private void editTask() {
        int[] selected = taskList.getSelectedIndices();

        if (selected.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select a task");
            return;
        }
        if (selected.length > 1) {
            JOptionPane.showMessageDialog(this, "Please select only one task to edit");
            return;
        }

        int index = selected[0];
        Task task = taskModel.get(index);

        // The same kinds of boxes as the "NEW TASK" card, but filled with the task's current info
        JTextField titleField = UiHelpers.createField("What do you need to do?");
        titleField.setText(task.title);
        titleField.setPreferredSize(new Dimension(420, 40));

        DateField startDate = new DateField();
        startDate.setDate(task.start.toLocalDate());
        JSpinner startTime = TimeHelpers.createTimeSpinner();
        startTime.setValue(TimeHelpers.toDate(task.start));

        DateField endDate = new DateField();
        endDate.setDate(task.end.toLocalDate());
        JSpinner endTime = TimeHelpers.createTimeSpinner();
        endTime.setValue(TimeHelpers.toDate(task.end));

        // Lay the boxes out in a grid: TASK / START / END
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0; c.gridx = 0; c.weightx = 0; c.gridwidth = 1;
        form.add(UiHelpers.createLabel("TASK"), c);
        c.gridx = 1; c.weightx = 1; c.gridwidth = 2;
        form.add(titleField, c);

        c.gridwidth = 1; c.weightx = 0;
        c.gridy = 1; c.gridx = 0; form.add(UiHelpers.createLabel("START"), c);
        c.gridx = 1;              form.add(startDate, c);
        c.gridx = 2;              form.add(startTime, c);

        c.gridy = 2; c.gridx = 0; form.add(UiHelpers.createLabel("END"), c);
        c.gridx = 1;              form.add(endDate, c);
        c.gridx = 2;              form.add(endTime, c);

        // Keep showing the window until the info is OK, or the user cancels
        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form, "Edit Task",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return; // cancelled, nothing changes
            }

            TimeHelpers.commitSpinners(startTime, endTime);

            String title = titleField.getText().trim();
            LocalDateTime start = LocalDateTime.of(startDate.getDate(), TimeHelpers.spinnerToTime(startTime));
            LocalDateTime end = LocalDateTime.of(endDate.getDate(), TimeHelpers.spinnerToTime(endTime));

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a task");
                continue;
            }
            // Only this check here: an old task may already be in the past,
            // and we still want to be able to fix its typo
            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(this, "End must be after the start");
                continue;
            }

            // Save the changes. Setting it back into the list makes the row redraw.
            task.title = title;
            task.start = start;
            task.end = end;
            taskModel.set(index, task);
            return;
        }
    }

    // Deletes whichever tasks are selected
    private void deleteTask() {
        int[] selected = taskList.getSelectedIndices();

        if (selected.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select a task");
            return;
        }

        // Going backwards on purpose! If we deleted from the top,
        // the numbers of the other tasks would shift and we'd delete the wrong ones.
        for (int i = selected.length - 1; i >= 0; i--) {
            taskModel.remove(selected[i]);
        }
    }

    // Wipes the whole list, but asks first so nobody does it by accident
    private void clearTask() {
        if (taskModel.isEmpty()) {
            return; // nothing to clear
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all tasks?",
                "Clear tasks",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            taskModel.clear();
        }
    }

    // Refreshes the "3 tasks · 1 done" text in the header
    private void updateStats() {
        int total = taskModel.size();

        // Count how many are done
        int done = 0;
        for (int i = 0; i < total; i++) {
            if (taskModel.get(i).done) {
                done++;
            }
        }

        // (\u00B7 is just a little dot, and the "1 task" vs "2 tasks" bit keeps the grammar right)
        statsLabel.setText(total + (total == 1 ? " task" : " tasks") + "  \u00B7  " + done + " done");
    }

    // If someone typed a time and pressed Add without clicking away first,
    // this saves what they typed (or reverts it if it isn't a valid time)
    private void commitTimeEdits() {
        TimeHelpers.commitSpinners(startTimeSpinner, endTimeSpinner);
    }

    // Start = the next full hour, end = an hour after that.
    // (This also sets the dates, which handles the "it's almost midnight" case.)
    private void resetTimes() {
        LocalDateTime nextHour = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(1);
        LocalDateTime later = nextHour.plusHours(1);

        startDateField.setDate(nextHour.toLocalDate());
        startTimeSpinner.setValue(TimeHelpers.toDate(nextHour));
        endDateField.setDate(later.toLocalDate());
        endTimeSpinner.setValue(TimeHelpers.toDate(later));
    }
}