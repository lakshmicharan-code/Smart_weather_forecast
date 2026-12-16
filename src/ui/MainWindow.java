package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainWindow extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final DashboardPanel dashboard = new DashboardPanel();
    private final ForecastPanel forecast = new ForecastPanel();
    private final FavouritesPage favourites = new FavouritesPage(city -> openCity(city));
    private final HistoryPage history = new HistoryPage(city -> openCity(city));
    private final List<JButton> navButtons = new ArrayList<>();

    public MainWindow() {
        this("");
    }

    // cityToLoad: re-searches this city (used after switching theme)
    public MainWindow(String cityToLoad) {
        super("SmartWeather");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 680);
        setMinimumSize(new Dimension(780, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());

        JPanel bar = new Theme.GradientPanel();
        bar.setPreferredSize(new Dimension(0, 6));
        add(bar, BorderLayout.NORTH);

        add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(Theme.BACKGROUND);
        content.add(dashboard, "Dashboard");
        content.add(forecast, "Forecast");
        content.add(favourites, "Favourites");
        content.add(history, "History");
        add(content, BorderLayout.CENTER);

        select("Dashboard");
        if (!cityToLoad.isEmpty()) {
            dashboard.searchCity(cityToLoad);
        }
    }

    // Used by the Favourites and History pages: opens a city on the Dashboard
    private void openCity(String city) {
        select("Dashboard");
        dashboard.searchCity(city);
    }

    // ---------- Sidebar ----------

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(190, 0));
        side.setBorder(new EmptyBorder(20, 12, 20, 12));

        JLabel logo = new JLabel("SmartWeather");
        logo.setFont(Theme.TITLE.deriveFont(20f));
        logo.setForeground(Theme.ACCENT_1);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);
        side.add(Box.createVerticalStrut(25));

        for (String name : new String[] {"Dashboard", "Forecast", "Favourites", "History"}) {
            JButton b = navButton(name);
            b.addActionListener(e -> select(name));
            navButtons.add(b);
            side.add(b);
            side.add(Box.createVerticalStrut(6));
        }

        side.add(Box.createVerticalGlue());

        JButton themeBtn = navButton(Theme.isDark() ? "Light mode" : "Dark mode");
        themeBtn.addActionListener(e -> switchTheme());
        side.add(themeBtn);
        return side;
    }

    private JButton navButton(String name) {
        JButton b = new JButton(name);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(Theme.BODY.deriveFont(Font.BOLD, 14f));
        b.setForeground(Theme.TEXT);
        b.setBackground(Theme.SIDEBAR);
        b.setMargin(new Insets(8, 14, 8, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Shows one page and highlights its button
    private void select(String name) {
        cards.show(content, name);
        if (name.equals("Forecast")) {
            forecast.showFor(dashboard.getLastCity());
        } else if (name.equals("Favourites")) {
            favourites.refresh();
        } else if (name.equals("History")) {
            history.refresh();
        }
        for (JButton b : navButtons) {
            boolean active = b.getText().equals(name);
            b.setBackground(active ? Theme.CARD : Theme.SIDEBAR);
            b.setForeground(active ? Theme.ACCENT_2 : Theme.TEXT);
        }
    }

    // ---------- Theme switch ----------

    private void switchTheme() {
        String city = dashboard.getLastCity();
        Theme.toggle();

        MainWindow fresh = new MainWindow(city);
        fresh.setSize(getSize());
        fresh.setLocation(getLocation());
        fresh.setVisible(true);
        dispose();
    }
}