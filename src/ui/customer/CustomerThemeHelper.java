package ui.customer;

import javax.swing.*;
import java.awt.*;

/**
 * Central place for colors, fonts and small styling helpers.
 * Change a color here and every Customer screen updates.
 * (Final + private constructor = utility class, nobody can create or extend it.)
 */
public final class CustomerThemeHelper {

    public static final Color PRIMARY   = new Color(0x1E3A8A);
    public static final Color ACCENT    = new Color(0xF59E0B);
    public static final Color BG        = new Color(0xF3F4F6);
    public static final Color CARD_BG   = Color.WHITE;
    public static final Color TEXT_DARK = new Color(0x111827);
    public static final Color TEXT_MUTED= new Color(0x6B7280);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font BODY_FONT  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT  = new Font("Segoe UI", Font.BOLD, 14);

    private CustomerThemeHelper() { }

    /** Makes a JButton look like a flat colored button. */
    public static void styleButton(JButton button, Color background) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(BOLD_FONT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    /** Creates a title label with the shared title font. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }
}
