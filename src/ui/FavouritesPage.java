package ui;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import database.FavoriteDao;

public class FavouritesPage extends JPanel {

    private final FavoriteDao dao = new FavoriteDao();
    private final JPanel list = new JPanel();
    private final JLabel status = new JLabel(" ");
    private final Consumer<String> opener;

    public FavouritesPage(Consumer<String> opener) {
        this.opener = opener;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Favourites");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT_1);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        status.setFont(Theme.BODY);
        status.setForeground(Theme.TEXT_MUTED);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(title);
        top.add(Box.createVerticalStrut(8));
        top.add(status);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        JPanel listWrap = new JPanel(new BorderLayout());
        listWrap.setOpaque(false);
        listWrap.add(list, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(listWrap);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    // Reloads the list from MySQL
    public void refresh() {
        status.setForeground(Theme.TEXT_MUTED);
        status.setText("Loading...");

        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return dao.getAll();
            }

            @Override
            protected void done() {
                try {
                    show(get());
                } catch (Exception e) {
                    e.printStackTrace();
                    status.setForeground(Theme.ACCENT_1);
                    status.setText("Could not load favourites. Is MySQL running?");
                }
            }
        }.execute();
    }

    private void show(List<String> cities) {
        list.removeAll();
        status.setForeground(Theme.TEXT_MUTED);
        status.setText(cities.isEmpty()
                ? "No favourites yet. Search a city and click \u2606 Save." : " ");

        for (String city : cities) {
            list.add(row(city));
            list.add(Box.createVerticalStrut(8));
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel row(String city) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Theme.CARD);
        row.setBorder(new EmptyBorder(12, 16, 12, 16));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel name = new JLabel(city);
        name.setFont(Theme.BODY.deriveFont(Font.BOLD, 16f));
        name.setForeground(Theme.TEXT);

        JButton view = new JButton("View");
        Theme.styleButton(view);
        view.addActionListener(e -> opener.accept(city));

        JButton remove = new JButton("Remove");
        Theme.styleButton(remove);
        remove.setBackground(Theme.ACCENT_2);
        remove.addActionListener(e -> remove(city));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(view);
        buttons.add(remove);

        row.add(name, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }

    private void remove(String city) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                dao.remove(city);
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
                    status.setText("Could not remove the city. Is MySQL running?");
                }
            }
        }.execute();
    }
}