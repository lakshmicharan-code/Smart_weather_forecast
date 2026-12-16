package ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import database.HistoryDao;
import database.ObservationDao;

public class HistoryPage extends JPanel {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH);

    private final HistoryDao histDao = new HistoryDao();
    private final ObservationDao obsDao = new ObservationDao();
    private final Consumer<String> opener;

    private final JLabel status = new JLabel(" ");
    private final JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"City", "Temp", "Humidity", "Wind", "Weather", "Saved at"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private static class Data {
        final List<String> recent;
        final List<ObservationDao.Observation> readings;

        Data(List<String> recent, List<ObservationDao.Observation> readings) {
            this.recent = recent;
            this.readings = readings;
        }
    }

    public HistoryPage(Consumer<String> opener) {
        this.opener = opener;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("History");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT_1);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        status.setFont(Theme.BODY);
        status.setForeground(Theme.TEXT_MUTED);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel recentTitle = sectionLabel("Recent searches");
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(title);
        top.add(Box.createVerticalStrut(8));
        top.add(status);
        top.add(Box.createVerticalStrut(12));
        top.add(recentTitle);
        top.add(chips);
        top.add(Box.createVerticalStrut(8));
        top.add(sectionLabel("Saved readings"));

        add(top, BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JScrollPane buildTable() {
        JTable table = new JTable(model);
        table.setBackground(Theme.CARD);
        table.setForeground(Theme.TEXT);
        table.setFont(Theme.BODY);
        table.setRowHeight(30);
        table.setGridColor(Theme.BACKGROUND);
        table.setSelectionBackground(Theme.ACCENT_1);
        table.setSelectionForeground(Theme.ON_ACCENT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(Theme.SIDEBAR);
        table.getTableHeader().setForeground(Theme.ACCENT_2);
        table.getTableHeader().setFont(Theme.BODY.deriveFont(Font.BOLD));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CARD);
        return scroll;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.BODY.deriveFont(Font.BOLD, 16f));
        l.setForeground(Theme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // Reloads from MySQL
    public void refresh() {
        status.setForeground(Theme.TEXT_MUTED);
        status.setText("Loading...");

        new SwingWorker<Data, Void>() {
            @Override
            protected Data doInBackground() throws Exception {
                return new Data(histDao.getRecent(8), obsDao.getRecent(15));
            }

            @Override
            protected void done() {
                try {
                    show(get());
                } catch (Exception e) {
                    e.printStackTrace();
                    status.setForeground(Theme.ACCENT_1);
                    status.setText("Could not load history. Is MySQL running?");
                }
            }
        }.execute();
    }

    private void show(Data d) {
        status.setText(" ");

        chips.removeAll();
        if (d.recent.isEmpty()) {
            JLabel none = new JLabel("No searches yet.");
            none.setFont(Theme.BODY);
            none.setForeground(Theme.TEXT_MUTED);
            chips.add(none);
        } else {
            for (String city : d.recent) {
                JButton chip = new JButton(city);
                Theme.styleButton(chip);
                chip.addActionListener(e -> opener.accept(city));
                chips.add(chip);
            }
            JButton clear = new JButton("Clear history");
            Theme.styleButton(clear);
            clear.setBackground(Theme.ACCENT_2);
            clear.addActionListener(e -> clearHistory());
            chips.add(clear);
        }
        chips.revalidate();
        chips.repaint();

        model.setRowCount(0);
        for (ObservationDao.Observation o : d.readings) {
            model.addRow(new Object[] {
                    o.city(),
                    String.format("%.1f\u00B0C", o.temperature()),
                    o.humidity() == null ? "N/A" : o.humidity() + " %",
                    o.windSpeed() == null ? "N/A" : String.format("%.1f m/s", o.windSpeed()),
                    o.description() == null ? "N/A" : o.description(),
                    o.time() == null ? "N/A" : o.time().toLocalDateTime().format(TIME_FMT)
            });
        }
    }

    private void clearHistory() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                histDao.clear();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    refresh();
                } catch (Exception e) {
                    e.printStackTrace();
                    status.setForeground(Theme.ACCENT_1);
                    status.setText("Could not clear history.");
                }
            }
        }.execute();
    }
}