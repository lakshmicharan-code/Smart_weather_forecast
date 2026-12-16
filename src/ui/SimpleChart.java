package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

// A small chart that draws itself. Types: LINE, BAR, RANGE (min to max bar).
public class SimpleChart extends JComponent {

    private static final long serialVersionUID = 1L;

    public enum Type { LINE, BAR, RANGE }

    private final Type type;
    private final String unit;
    private final Color color;

    private List<String> labels = new ArrayList<>();
    private double[] values = new double[0];   // main values (min values for RANGE)
    private double[] values2 = new double[0];  // max values (RANGE only)

    public SimpleChart(Type type, String unit, Color color) {
        this.type = type;
        this.unit = unit;
        this.color = color;
        setOpaque(false);
    }

    public void setData(List<String> labels, double[] values, double[] values2) {
        this.labels = labels;
        this.values = values;
        this.values2 = values2 == null ? new double[0] : values2;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Theme.small());
        FontMetrics fm = g2.getFontMetrics();

        int w = getWidth();
        int h = getHeight();
        int left = 48, right = 14, top = 22, bottom = 30;
        int pw = w - left - right;
        int ph = h - top - bottom;
        int n = values.length;

        if (n == 0 || pw <= 0 || ph <= 0) {
            g2.setColor(Theme.textSecondary());
            g2.drawString("No data yet", 10, 24);
            g2.dispose();
            return;
        }

        // ----- value range -----
        double lo = Double.MAX_VALUE;
        double hi = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            lo = Math.min(lo, values[i]);
            hi = Math.max(hi, values[i]);
            if (type == Type.RANGE) {
                hi = Math.max(hi, values2[i]);
            }
        }
        if (type == Type.BAR) {
            lo = Math.min(0, lo);
            hi = hi <= 0 ? 1 : hi * 1.15;
        } else {
            double pad = Math.max((hi - lo) * 0.15, 1);
            lo -= pad;
            hi += pad;
        }
        if (hi - lo < 1e-9) {
            hi = lo + 1;
        }
        double span = hi - lo;

        // ----- grid and y labels -----
        for (int i = 0; i <= 4; i++) {
            double v = lo + span * i / 4.0;
            int y = yOf(v, lo, span, top, ph);
            g2.setColor(Theme.cardBorder());
            g2.drawLine(left, y, left + pw, y);
            g2.setColor(Theme.textSecondary());
            String t = tick(v, span);
            g2.drawString(t, left - 8 - fm.stringWidth(t), y + fm.getAscent() / 2 - 1);
        }

        double slot = pw / (double) n;

        // ----- the data -----
        g2.setColor(color);
        if (type == Type.LINE) {
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < n - 1; i++) {
                int x1 = (int) (left + slot * (i + 0.5));
                int x2 = (int) (left + slot * (i + 1.5));
                g2.drawLine(x1, yOf(values[i], lo, span, top, ph), x2, yOf(values[i + 1], lo, span, top, ph));
            }
            if (n <= 20) {
                for (int i = 0; i < n; i++) {
                    int x = (int) (left + slot * (i + 0.5));
                    g2.fillOval(x - 4, yOf(values[i], lo, span, top, ph) - 4, 8, 8);
                }
            }
        } else if (type == Type.BAR) {
            double bw = Math.max(3, slot * 0.6);
            int base = top + ph;
            for (int i = 0; i < n; i++) {
                double cx = left + slot * (i + 0.5);
                int y = yOf(values[i], lo, span, top, ph);
                g2.fillRoundRect((int) (cx - bw / 2), y, (int) bw, Math.max(2, base - y), 6, 6);
                if (slot >= 34) {
                    drawCentered(g2, fm, valueText(values[i]), cx, y - 5, Theme.textPrimary());
                    g2.setColor(color);
                }
            }
        } else { // RANGE
            double bw = Math.max(4, Math.min(slot * 0.5, 40));
            for (int i = 0; i < n; i++) {
                double cx = left + slot * (i + 0.5);
                int yMax = yOf(values2[i], lo, span, top, ph);
                int yMin = yOf(values[i], lo, span, top, ph);
                g2.fillRoundRect((int) (cx - bw / 2), yMax, (int) bw, Math.max(4, yMin - yMax), 8, 8);
                if (slot >= 34) {
                    drawCentered(g2, fm, valueText(values2[i]), cx, yMax - 5, Theme.textPrimary());
                    drawCentered(g2, fm, valueText(values[i]), cx, yMin + fm.getAscent() + 3, Theme.textSecondary());
                    g2.setColor(color);
                }
            }
        }

        // ----- x labels (skip some if too crowded) -----
        int maxLabels = Math.max(1, pw / 70);
        int step = (int) Math.ceil(n / (double) maxLabels);
        for (int i = 0; i < n && i < labels.size(); i += step) {
            drawCentered(g2, fm, labels.get(i), left + slot * (i + 0.5), h - 8, Theme.textSecondary());
        }

        g2.dispose();
    }

    private int yOf(double v, double lo, double span, int top, int ph) {
        return top + ph - (int) ((v - lo) / span * ph);
    }

    private void drawCentered(Graphics2D g2, FontMetrics fm, String text, double cx, int baseline, Color c) {
        g2.setColor(c);
        g2.drawString(text, (int) (cx - fm.stringWidth(text) / 2.0), baseline);
    }

    private String tick(double v, double span) {
        return span >= 5 ? String.format("%.0f", v) : String.format("%.1f", v);
    }

    private String valueText(double v) {
        return unit.contains("m/s") ? String.format("%.1f", v) : String.format("%.0f", v);
    }
}