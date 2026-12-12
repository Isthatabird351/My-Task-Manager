import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DateFormatter;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Helpers for the time pickers (spinners)
public class TimeHelpers {

    private TimeHelpers() { }

    // ---------- DATE AND TIME HELPERS ----------

    // A time picker. Click the hour, minutes, or AM/PM, then use the arrows.
    // You can also type in it, but only things that belong in a time
    // (digits, ":" and AM/PM). Letters like "hello" are blocked, and so are
    // mixed-up endings like "MA", "MP" or "AP". Typing "a" or "p" finishes itself to AM/PM.
    public static JSpinner createTimeSpinner() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);

        // Show the value the way we want, like "9:30 AM"
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "h:mm a");
        spinner.setEditor(editor);

        JFormattedTextField tf = editor.getTextField();

        // Our own formatter, so we can control what the box accepts while typing.
        // (A plain document filter would get replaced by Swing as soon as the box is
        // clicked, so the filter has to live inside the formatter.)
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.US);
        DateFormatter formatter = new DateFormatter(timeFormat) {
            @Override
            protected DocumentFilter getDocumentFilter() {
                final DocumentFilter base = super.getDocumentFilter();
                return new DocumentFilter() {
                    // What a time can look like while it is being typed:
                    // up to 2 digits, a colon, up to 2 digits, then a space and A, AM, P or PM.
                    // Nothing else fits, so "MA", "MP", "AP", "AA" and so on are never allowed.
                    private final String PARTIAL = "\\d{0,2}(:\\d{0,2})?( ?([AP]M?)?)?";

                    @Override
                    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                            throws BadLocationException {
                        replace(fb, offset, 0, text, attr);
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                            throws BadLocationException {
                        if (text == null) text = "";
                        text = text.toUpperCase(Locale.US); // a/p become A/P

                        String current = fb.getDocument().getText(0, fb.getDocument().getLength());

                        // Typing just "A" or "P" right after a digit: add the space for them
                        if (text.matches("[AP]") && offset > 0
                                && Character.isDigit(current.charAt(offset - 1))) {
                            text = " " + text;
                        }

                        String result = current.substring(0, offset) + text
                                + current.substring(offset + length);

                        // Typing the end of the text? Finish "A" or "P" into "AM" or "PM" automatically
                        boolean atEnd = offset + length == current.length();
                        if (atEnd && !text.isEmpty() && (result.endsWith("A") || result.endsWith("P"))) {
                            text += "M";
                            result += "M";
                        }

                        // Only let the edit through if the text is still a possible time
                        if (result.matches(PARTIAL)) {
                            base.replace(fb, offset, length, text, attrs);
                        }
                    }

                    @Override
                    public void remove(FilterBypass fb, int offset, int length)
                            throws BadLocationException {
                        base.remove(fb, offset, length);
                    }
                };
            }
        };
        tf.setFormatterFactory(new DefaultFormatterFactory(formatter));

        // If what was typed isn't a real time (like "99:99"), go back to the last good time
        tf.setFocusLostBehavior(JFormattedTextField.COMMIT_OR_REVERT);

        // Make it match the other input boxes
        tf.setFont(Theme.FONT_BODY);
        tf.setForeground(Theme.TEXT);
        tf.setHorizontalAlignment(SwingConstants.CENTER);
        spinner.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        spinner.setPreferredSize(new Dimension(100, 40)); // same height as the text box

        // You can also just scroll the mouse wheel over it
        spinner.addMouseWheelListener(e -> {
            Object next = e.getWheelRotation() < 0 ? spinner.getNextValue() : spinner.getPreviousValue();
            if (next != null) spinner.setValue(next);
        });
        return spinner;
    }

    // Saves what was typed into any spinners we hand it (the Add form and the Edit window both use it),
    // or puts the last good time back if what was typed isn't a valid time
    public static void commitSpinners(JSpinner... spinners) {
        for (JSpinner spinner : spinners) {
            try {
                spinner.commitEdit();
            } catch (java.text.ParseException ex) {
                // Not a valid time: put the last good value back into the box
                spinner.setValue(spinner.getValue());
            }
        }
    }

    // Reads just the time out of a spinner (cutting off the seconds)
    public static LocalTime spinnerToTime(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault())
                .toLocalTime().truncatedTo(ChronoUnit.MINUTES);
    }

    // Spinners only understand the old Date class,
    // so this converts our newer date/time into one
    public static Date toDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}