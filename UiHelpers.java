import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Small helpers that build the little pieces of the screen (labels, text boxes...)
public class UiHelpers {

    private UiHelpers() { }

    // ---------- LOOK HELPERS ----------

    // A text box that shows grey hint text while it's empty
    public static JTextField createField(String hint) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Only show the hint if nothing is typed and the box isn't being used
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Theme.MUTED);
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(hint, getInsets().left,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
        field.setFont(Theme.FONT_BODY);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(9, 12, 9, 12)));

        // Redraw when the box is clicked or left, so the hint appears/disappears at the right time
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { field.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e)   { field.repaint(); }
        });
        return field;
    }

    // Puts one item into the START/END line.
    // "weight" decides how much of the extra space it gets, so dates end up wider than times.
    public static void addToRow(JPanel row, JComponent item, int column, double weight) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;                       // its position in the line (0, 1, 2...)
        c.weightx = weight;                     // how wide it is compared to the others
        c.fill = GridBagConstraints.HORIZONTAL; // stretch to fill its spot
        // A little gap on the left, and a slightly bigger one before "END"
        c.insets = new Insets(0, column == 0 ? 0 : (column == 3 ? 16 : 8), 0, 0);
        row.add(item, c);
    }

    // Small grey label, right-aligned (like "START")
    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.MUTED);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    // Small grey heading, left-aligned (like "NEW TASK")
    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.GRAY);
        return label;
    }

    // If someone types "<" or "&" in a task, we escape it so it shows up as text
    // instead of messing with the HTML the label uses
    public static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}