import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// All the colors and fonts of the app live here.
public class Theme {

    private Theme() { } // nobody should make a Theme object, it is just a box of constants

    // ---------- COLORS AND FONTS ----------
    // All the colors live here, so if I want a new look
    // I only have to change them in this one spot.
    // new Color(red, green, blue): each number goes from 0 to 255.
    public static final Color BG          = new Color(245, 236, 220); // soft sand behind everything
    public static final Color CARD        = new Color(255, 252, 247); // warm cream for the boxes
    public static final Color ACCENT      = new Color(93, 58, 38);    // chocolate (header + Add Task button)
    public static final Color ACCENT_DARK = new Color(62, 39, 26);    // dark chocolate, for when the mouse is on a button
    public static final Color GREEN       = new Color(92, 112, 52);   // olive green (Complete button + the check mark)
    public static final Color GREEN_DARK  = new Color(70, 88, 40);
    public static final Color RED         = new Color(166, 61, 40);   // terracotta (Delete button)
    public static final Color RED_DARK    = new Color(130, 45, 30);
    public static final Color OCHRE       = new Color(176, 125, 40);  // golden ochre (Edit button)
    public static final Color OCHRE_DARK  = new Color(140, 98, 28);
    public static final Color GRAY        = new Color(125, 100, 82);  // mocha (Clear All button + small headings)
    public static final Color GRAY_DARK   = new Color(92, 71, 56);
    public static final Color TEXT        = new Color(50, 33, 24);    // espresso, almost black
    public static final Color MUTED       = new Color(128, 103, 84);  // soft brown-grey text
    public static final Color BORDER      = new Color(222, 203, 175); // thin sandy lines
    public static final Color SELECTED    = new Color(238, 224, 200); // highlight on a selected task
    public static final Color HOVER_BG    = new Color(248, 241, 228); // highlight when the mouse is on a date box

    // Picks the nicest font this computer has. Swing's default "SansSerif"
    // looks dated, so we look for a modern one first and fall back if needed.
    public static final String FONT_FAMILY = pickFontFamily();

    private static String pickFontFamily() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String[] favorites = {"Segoe UI", "Helvetica Neue", "Inter", "Roboto", "SF Pro Text", "Arial"};
        for (String name : favorites) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    // Fonts like Segoe UI have no emoji in them, so the 🎀 needs its own font.
    // This finds one that really has the ribbon emoji (Windows, Mac and Linux each have one).
    public static final String EMOJI_FAMILY = pickEmojiFamily();

    private static String pickEmojiFamily() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String[] candidates = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Segoe UI Symbol"};
        for (String name : candidates) {
            if (installed.contains(name) && new Font(name, Font.PLAIN, 12).canDisplay(0x1F380)) {
                return name;
            }
        }
        return Font.SANS_SERIF; // Java will try its own fallback
    }

    public static final Font FONT_TITLE    = new Font(FONT_FAMILY, Font.BOLD, 40);
    public static final Font FONT_EMOJI    = new Font(EMOJI_FAMILY, Font.PLAIN, 38);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 17);
    public static final Font FONT_BODY     = new Font(FONT_FAMILY, Font.PLAIN, 15);
    public static final Font FONT_BOLD     = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_TASK     = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SMALL    = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_LABEL    = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_STATS    = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font FONT_BUTTON   = new Font(FONT_FAMILY, Font.BOLD, 15);
}