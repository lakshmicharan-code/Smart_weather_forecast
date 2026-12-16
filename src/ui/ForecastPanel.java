package ui;

import java.awt.*;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import api.WeatherAPIClient;
import api.WeatherApiException;
import model.ForecastData;
import util.IconLoader;

public class ForecastPanel extends JPanel {

    private static final DateTimeFormatter HOUR_FMT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_FMT =
            DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH);

    private final JLabel statusLabel = label(" ", Theme.BODY, Theme.TEXT_MUTED);
    private final JPanel hourlyRow = new JPanel(new GridLayout(1, 8, 8, 0));
    private final JPanel dailyList = new JPanel(new GridLayout(0, 1, 0, 8));
    private String loadedCity = "";

    public ForecastPanel() {
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // title + status
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(label("Forecast", Theme.TITLE, Theme.ACCENT_1));
        top.add(Box.createVerticalStrut(8));
        top.add(statusLabel);

        hourlyRow.setOpaque(false);
        dailyList.setOpaque(false);

        // hourly section
        JPanel hourlySection = new JPanel(new BorderLayout(0, 10));
        hourlySection.setOpaque(false);
        hourlySection.add(label("Next 24 hours", Theme.BODY.deriveFont(Font.BOLD, 16f),
                Theme.TEXT), BorderLayout.NORTH);
        hourlySection.add(hourlyRow, BorderLayout.CENTER);

        // daily section
        JPanel dailyWrap = new JPanel(new BorderLayout());
        dailyWrap.setOpaque(false);
        dailyWrap.add(dailyList, BorderLayout.NORTH);

        JPanel dailySection = new JPanel(new BorderLayout(0, 10));
        dailySection.setOpaque(false);
        dailySection.add(label("5-day forecast", Theme.BODY.deriveFont(Font.BOLD, 16f),
                Theme.TEXT), BorderLayout.NORTH);
        dailySection.add(dailyWrap, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(hourlySection, BorderLayout.NORTH);
        body.add(dailySection, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    // Called by MainWindow whenever the Forecast tab is opened
    public void showFor(String city) {
        if (city == null || city.isEmpty()) {
            clear();
            showError("Search a city on the Dashboard first.");
            return;
        }
        if (city.equalsIgnoreCase(loadedCity)) {
            return;                       // already showing this city
        }

        statusLabel.setForeground(Theme.TEXT_MUTED);
        statusLabel.setText("Loading forecast...");

        new SwingWorker<ForecastData, Void>() {
            @Override
            protected ForecastData doInBackground() throws Exception {
                return ForecastData.fromJson(WeatherAPIClient.fetchForecast(city));
            }

            
            @Override
            protected void done() {
                try {
                    ForecastData f = get();
                    loadedCity = city;
                    render(f);
                } catch (ExecutionException e) {
                    e.printStackTrace();
                    loadedCity = "";
                    clear();
                    Throwable cause = e.getCause();
                    showError(cause instanceof WeatherApiException
                            ? cause.getMessage() : "Something went wrong: " + cause);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Throwable t) {
                    t.printStackTrace();
                    loadedCity = "";
                    showError("Could not display forecast: " + t);
                }
            }
        }.execute();
    }

    // ---------- drawing the data ----------

    private void render(ForecastData f) {
        clear();

        for (ForecastData.Hourly h : f.hourly) {
            hourlyRow.add(hourCard(h));
        }

        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (ForecastData.Daily d : f.daily) {
            lo = Math.min(lo, d.min);
            hi = Math.max(hi, d.max);
        }
        for (ForecastData.Daily d : f.daily) {
            dailyList.add(dayRow(d, lo, hi));
        }

        statusLabel.setForeground(Theme.TEXT_MUTED);
        statusLabel.setText("Forecast for " + f.city + " (times are the city's local time)");
        revalidate();
        repaint();
    }

    private void clear() {
        hourlyRow.removeAll();
        dailyList.removeAll();
        revalidate();
        repaint();
    }

    private void showError(String message) {
        statusLabel.setForeground(Theme.ACCENT_1);
        statusLabel.setText(message);
    }

    private JPanel hourCard(ForecastData.Hourly h) {
        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBackground(Theme.CARD);
        c.setBorder(new EmptyBorder(12, 6, 12, 6));

        c.add(centered(label(h.time.format(HOUR_FMT), Theme.BODY.deriveFont(12f),
                Theme.TEXT_MUTED)));
        c.add(centered(label(String.format("%.0f\u00B0", h.temp),
                Theme.TITLE.deriveFont(22f), Theme.ACCENT_2)));
        c.add(Box.createVerticalStrut(4));
        c.add(centered(label("<html><div style='text-align:center;width:70px'>"
                + capitalize(h.description) + "</div></html>",
                Theme.BODY.deriveFont(12f), Theme.TEXT)));
        c.add(Box.createVerticalStrut(4));
        c.add(centered(label(h.rainChance < 0 ? "Rain N/A" : "Rain " + h.rainChance + "%",
                Theme.BODY.deriveFont(12f), Theme.TEXT_MUTED)));
        return c;
    }

    private JPanel dayRow(ForecastData.Daily d, double lo, double hi) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Theme.CARD);
        row.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(190, 40));
        left.add(label(d.date.format(DAY_FMT), Theme.BODY.deriveFont(Font.BOLD, 14f),
                Theme.TEXT));
        left.add(label(capitalize(d.description), Theme.BODY.deriveFont(12f),
                Theme.TEXT_MUTED));

        JPanel right = new JPanel(new BorderLayout(10, 0));
        right.setOpaque(false);
        right.add(label(String.format("%.0f\u00B0", d.min), Theme.BODY.deriveFont(Font.BOLD, 14f),
                Theme.ACCENT_2), BorderLayout.WEST);
        right.add(new RangeBar(d.min, d.max, lo, hi), BorderLayout.CENTER);
        right.add(label(String.format("%.0f\u00B0", d.max), Theme.BODY.deriveFont(Font.BOLD, 14f),
                Theme.ACCENT_1), BorderLayout.EAST);

        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.CENTER);
        return row;
    }

    // ---------- helpers ----------

    private static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel centered(JLabel l) {
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private static String capitalize(String s) {
        return (s == null || s.isEmpty()) ? "" : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // Bar showing one day's min-max inside the 5-day overall range
    private static class RangeBar extends JComponent {
        private final double min, max, lo, hi;

        RangeBar(double min, double max, double lo, double hi) {
            this.min = min;
            this.max = max;
            this.lo = lo;
            this.hi = hi;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int h = 8, w = getWidth(), y = (getHeight() - h) / 2;
            g2.setColor(Theme.BACKGROUND);
            g2.fillRoundRect(0, y, w, h, h, h);

            double span = Math.max(0.1, hi - lo);
            int x1 = (int) ((min - lo) / span * w);
            int x2 = Math.max((int) ((max - lo) / span * w), x1 + h);
            g2.setPaint(new GradientPaint(x1, 0, Theme.ACCENT_2, x2, 0, Theme.ACCENT_1));
            g2.fillRoundRect(x1, y, x2 - x1, h, h, h);
            g2.dispose();
        }
    }
}