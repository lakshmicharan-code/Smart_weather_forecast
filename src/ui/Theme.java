package ui;

import java.awt.*;
import javax.swing.*;

public class Theme {

    public static Color BACKGROUND, CARD, SIDEBAR;
    public static Color ACCENT_1, ACCENT_2;
    public static Color TEXT, TEXT_MUTED, ON_ACCENT;

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font BODY  = new Font("Segoe UI", Font.PLAIN, 14);

    private static boolean dark = true;

    static {
        apply(true);
    }

    public static boolean isDark() {
        return dark;
    }

    public static void toggle() {
        apply(!dark);
    }

    private static void apply(boolean useDark) {
        dark = useDark;
        if (useDark) {
            // CYBERPUNK NEON (dark)
            BACKGROUND = Color.decode("#0D0221");
            CARD       = Color.decode("#1A0B3B");
            SIDEBAR    = Color.decode("#080117");
            ACCENT_1   = Color.decode("#FF2E97");
            ACCENT_2   = Color.decode("#00E5FF");
            TEXT       = Color.decode("#F6E9FF");
            TEXT_MUTED = Color.decode("#B9A6D9");
            ON_ACCENT  = Color.decode("#0D0221");
        } else {
            // NEON LIGHT
            BACKGROUND = Color.decode("#F6F0FF");
            CARD       = Color.decode("#FFFFFF");
            SIDEBAR    = Color.decode("#E9DDFF");
            ACCENT_1   = Color.decode("#E0157F");
            ACCENT_2   = Color.decode("#0097B2");
            TEXT       = Color.decode("#1A0B3B");
            TEXT_MUTED = Color.decode("#6B5A8E");
            ON_ACCENT  = Color.decode("#FFFFFF");
        }
    }

    // Panel with a pink -> cyan gradient (for header bars)
    public static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, ACCENT_1, getWidth(), 0, ACCENT_2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // Neon button style
    public static void styleButton(JButton b) {
        b.setBackground(ACCENT_1);
        b.setForeground(ON_ACCENT);
        b.setFont(BODY.deriveFont(Font.BOLD));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}