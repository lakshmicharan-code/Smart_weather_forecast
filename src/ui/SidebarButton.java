package ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

public class SidebarButton extends JButton {

    private static final long serialVersionUID = 1L;

    private boolean selected = false;
    private boolean hover = false;

    public SidebarButton(String text) {
        super(text);
        setFont(Theme.body());
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(190, 44));
        setMaximumSize(new Dimension(190, 44));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setSelectedButton(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (selected) {
            g2.setColor(Theme.accentBlue());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            setForeground(java.awt.Color.WHITE);
        } else {
            if (hover) {
                g2.setColor(Theme.cardFill());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
            setForeground(Theme.textSecondary());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}