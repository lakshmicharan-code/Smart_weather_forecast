package ui;

import java.awt.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import api.WeatherAPIClient;
import api.WeatherApiException;
import database.FavoriteDao;
import database.HistoryDao;
import database.ObservationDao;
import model.WeatherData;
import util.IconLoader;

public class DashboardPanel extends JPanel {

    private static final Font VALUE_FONT = Theme.BODY.deriveFont(Font.BOLD, 16f);

    private final FavoriteDao favDao = new FavoriteDao();
    private final HistoryDao histDao = new HistoryDao();
    private final ObservationDao obsDao = new ObservationDao();

    private final JTextField searchField = new JTextField();
    private final JButton searchButton = new JButton("Search");
    private final JButton saveButton = new JButton("\u2606 Save");
    private final JLabel statusLabel = makeLabel(" ", Theme.BODY, Theme.TEXT_MUTED);

    private final JLabel cityLabel = makeLabel("Search a city", Theme.TITLE, Theme.TEXT);
    private final JLabel descLabel = makeLabel(" ", Theme.BODY, Theme.TEXT_MUTED);
    private final JLabel tempLabel = makeLabel("--", Theme.TITLE.deriveFont(56f), Theme.ACCENT_2);
    private final JLabel iconLabel = new JLabel();

    private final JLabel feelsValue = makeLabel("--", VALUE_FONT, Theme.TEXT);
    private final JLabel humidityValue = makeLabel("--", VALUE_FONT, Theme.TEXT);
    private final JLabel windValue = makeLabel("--", VALUE_FONT, Theme.TEXT);
    private final JLabel pressureValue = makeLabel("--", VALUE_FONT, Theme.TEXT);
    private final JLabel visibilityValue = makeLabel("--", VALUE_FONT, Theme.TEXT);

    private String lastCity = "";
    private String currentCity = "";
    private String currentIcon = "";

    public DashboardPanel() {
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(makeLabel("Current weather", Theme.TITLE, Theme.ACCENT_1));
        top.add(Box.createVerticalStrut(15));
        top.add(buildSearchRow());
        top.add(Box.createVerticalStrut(8));
        top.add(statusLabel);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(buildCard(), BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(wrap, BorderLayout.CENTER);

        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());   // Enter key
        saveButton.addActionListener(e -> toggleFavorite());
    }

    // ---------- public helpers ----------

    public String getLastCity() {
        return lastCity;
    }

    public void searchCity(String city) {
        searchField.setText(city);
        search();
    }

    // ---------- UI building ----------

    private JPanel buildSearchRow() {
        searchField.setBackground(Theme.CARD);
        searchField.setForeground(Theme.TEXT);
        searchField.setCaretColor(Theme.ACCENT_2);
        searchField.setFont(Theme.BODY.deriveFont(16f));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(Theme.ACCENT_2, 1),
                new EmptyBorder(8, 10, 8, 10)));

        Theme.styleButton(searchButton);
        searchButton.setPreferredSize(new Dimension(100, 40));

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        row.add(searchField, BorderLayout.CENTER);
        row.add(searchButton, BorderLayout.EAST);
        return row;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // city name + save button
        Theme.styleButton(saveButton);
        saveButton.setEnabled(false);
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        header.add(cityLabel, BorderLayout.CENTER);
        header.add(saveButton, BorderLayout.EAST);
        card.add(header);

        card.add(descLabel);

        // temperature + icon side by side
        JPanel tempRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tempRow.setOpaque(false);
        tempRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        tempRow.add(tempLabel);
        tempRow.add(iconLabel);
        card.add(tempRow);
        card.add(Box.createVerticalStrut(15));

        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.add(statBox("Feels like", feelsValue));
        grid.add(statBox("Humidity", humidityValue));
        grid.add(statBox("Wind", windValue));
        grid.add(statBox("Pressure", pressureValue));
        grid.add(statBox("Visibility", visibilityValue));
        card.add(grid);
        return card;
    }

    private JPanel statBox(String title, JLabel value) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Theme.BACKGROUND);
        box.setBorder(new EmptyBorder(10, 12, 10, 12));
        box.add(makeLabel(title, Theme.BODY.deriveFont(12f), Theme.TEXT_MUTED));
        box.add(value);
        return box;
    }

    private static JLabel makeLabel(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ---------- Search logic ----------

    private void search() {
        String city = searchField.getText().trim();
        if (city.isEmpty()) {
            showError("Please enter a city name.");
            return;
        }

        lastCity = city;
        setBusy(true);

        new SwingWorker<WeatherData, Void>() {
            @Override
            protected WeatherData doInBackground() throws Exception {
                return WeatherData.fromJson(WeatherAPIClient.fetchCurrentWeather(city));
            }

            @Override
            protected void done() {
                try {
                    showWeather(get());
                } catch (ExecutionException e) {
                    e.printStackTrace();
                    Throwable cause = e.getCause();
                    showError(cause instanceof WeatherApiException
                            ? cause.getMessage() : "Something went wrong: " + cause);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Throwable t) {
                    t.printStackTrace();
                    showError("Could not display weather: " + t);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        searchButton.setEnabled(!busy);
        if (busy) {
            statusLabel.setForeground(Theme.TEXT_MUTED);
            statusLabel.setText("Loading...");
        }
    }

    private void showError(String message) {
        statusLabel.setForeground(Theme.ACCENT_1);
        statusLabel.setText(message);
    }

    private void showWeather(WeatherData w) {
        statusLabel.setText(" ");
        currentCity = w.city;

        cityLabel.setText(w.city + (w.country.isEmpty() ? "" : ", " + w.country));
        descLabel.setText(capitalize(w.description));
        tempLabel.setText(String.format("%.1f\u00B0C", w.temperature));
        feelsValue.setText(String.format("%.1f\u00B0C", w.feelsLike));

        // Missing values show N/A, never fake numbers
        humidityValue.setText(w.humidity < 0 ? "N/A" : w.humidity + " %");
        windValue.setText(Double.isNaN(w.windSpeed) ? "N/A"
                : String.format("%.1f m/s", w.windSpeed));
        pressureValue.setText(w.pressure < 0 ? "N/A" : w.pressure + " hPa");
        visibilityValue.setText(w.visibility < 0 ? "N/A"
                : String.format("%.1f km", w.visibility / 1000.0));

        // Weather icon (downloads in the background)
        currentIcon = w.iconCode;
        iconLabel.setIcon(null);
        IconLoader.load(w.iconCode, 64, icon -> {
            if (w.iconCode.equals(currentIcon)) {
                iconLabel.setIcon(icon);
            }
        });

        saveToDatabase(w);
    }

    // ---------- Database ----------

    // Saves search history + this reading, then checks if the city is a favourite
    private void saveToDatabase(WeatherData w) {
        setSaved(false);
        saveButton.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    histDao.add(w.city);
                    obsDao.save(w);
                    return favDao.exists(w.city);
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;            // database problem
                }
            }

            @Override
            protected void done() {
                try {
                    Boolean fav = get();
                    if (fav == null) {
                        statusLabel.setForeground(Theme.TEXT_MUTED);
                        statusLabel.setText("Database unavailable: weather shown but not saved.");
                    } else {
                        saveButton.setEnabled(true);
                        setSaved(fav);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void toggleFavorite() {
        if (currentCity.isEmpty()) {
            return;
        }
        String city = currentCity;
        saveButton.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                if (favDao.exists(city)) {
                    favDao.remove(city);
                    return false;
                }
                favDao.add(city);
                return true;
            }

            @Override
            protected void done() {
                try {
                    setSaved(get());
                } catch (Exception e) {
                    e.printStackTrace();
                    showError("Could not update favourites. Is MySQL running?");
                } finally {
                    saveButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void setSaved(boolean saved) {
        saveButton.setText(saved ? "\u2605 Saved" : "\u2606 Save");
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}