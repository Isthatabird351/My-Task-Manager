import javax.swing.SwingUtilities;

// my task manager!
// Add a task with a start and end, tick it off when it's done,
// and delete it when you don't need it anymore.
// (Main only starts the app. The rest lives in the other classes.)
public class Main {
    // ---------- START THE APP ----------
    public static void main(String[] args) {
        // Swing windows are supposed to be created this way (on the right thread)
        SwingUtilities.invokeLater(TaskManagerFrame::new);
    }
}