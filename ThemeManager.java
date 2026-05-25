import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ThemeManager — singleton that controls Night / Light mode.
 *
 * Any panel or component can:
 *   1. Call ThemeManager.get().isDark() to read the current theme.
 *   2. Call ThemeManager.get().addListener(Runnable) to be notified on toggle.
 *   3. Use the colour helpers (bg(), surface(), accent() …) instead of
 *      hard-coded Color literals so they flip automatically.
 */
public class ThemeManager {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static final ThemeManager INSTANCE = new ThemeManager();
    public  static ThemeManager get() { return INSTANCE; }
    private ThemeManager() {}

    // ── State ─────────────────────────────────────────────────────────────────
    private boolean dark = true;   // default: Night mode (matches original palette)
    private final List<Runnable> listeners = new ArrayList<>();

    // ── Toggle ────────────────────────────────────────────────────────────────
    public void toggle() {
        dark = !dark;
        for (Runnable r : listeners)
            SwingUtilities.invokeLater(r);
    }

    public boolean isDark() { return dark; }

    public void addListener(Runnable r) { listeners.add(r); }
    public void removeListener(Runnable r) { listeners.remove(r); }

    // =========================================================================
    //  COLOUR PALETTE
    //  Dark  = original warm-espresso palette
    //  Light = warm cream / parchment palette
    // =========================================================================

    /** Main window / panel background. */
    public Color bg() {
        return dark ? new Color(18, 14, 12) : new Color(245, 240, 234);
    }

    /** Card / table surface. */
    public Color surface() {
        return dark ? new Color(26, 20, 16) : new Color(255, 252, 248);
    }

    /** Alternating table row. */
    public Color rowAlt() {
        return dark ? new Color(22, 17, 13) : new Color(238, 232, 224);
    }

    /** Divider / border colour. */
    public Color border() {
        return dark ? new Color(50, 38, 30) : new Color(210, 195, 178);
    }

    /** Golden amber accent (same in both themes). */
    public Color accent() { return new Color(184, 115, 51); }

    /** Primary text. */
    public Color textPri() {
        return dark ? new Color(232, 221, 212) : new Color(40, 28, 18);
    }

    /** Secondary / muted text. */
    public Color textSec() {
        return dark ? new Color(120, 100, 88) : new Color(140, 115, 95);
    }

    /** Sidebar background. */
    public Color sidebar() {
        return dark ? new Color(12, 9, 7) : new Color(230, 220, 208);
    }

    /** Top-bar background. */
    public Color topBar() {
        return dark ? new Color(14, 11, 9) : new Color(220, 210, 196);
    }

    /** Table header background. */
    public Color tableHeader() {
        return dark ? new Color(14, 11, 9) : new Color(200, 186, 168);
    }

    /** Selection highlight (semi-transparent amber). */
    public Color selection() { return new Color(184, 115, 51, 60); }

    /** Warning / low-stock background. */
    public Color warnBg() {
        return dark ? new Color(60, 38, 10) : new Color(255, 243, 220);
    }

    /** Warning foreground. */
    public Color warnFg() { return new Color(200, 140, 30); }

    // ── Convenience: apply bg colour to any JComponent ────────────────────────
    public void applyBg(JComponent c) {
        c.setBackground(bg());
        c.setForeground(textPri());
    }
}