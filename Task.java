import java.time.LocalDateTime;

// ---------- A TASK ----------
// Everything we need to remember about one task
public class Task {
    String title;          // no longer "final", so Edit can fix a typo
    LocalDateTime start;
    LocalDateTime end;
    boolean done = false; // every task starts out not done

    Task(String title, LocalDateTime start, LocalDateTime end) {
        this.title = title;
        this.start = start;
        this.end = end;
    }
}