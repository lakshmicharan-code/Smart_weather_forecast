package util;

import java.awt.Image;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import javax.swing.ImageIcon;
import javax.swing.SwingWorker;
import javax.imageio.ImageIO;

public class IconLoader {

    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

    public static void load(String code, int size, Consumer<ImageIcon> onLoaded) {
        if (code == null || code.isBlank()) {
            return;
        }

        String key = code + "@" + size;
        ImageIcon cached = CACHE.get(key);
        if (cached != null) {
            onLoaded.accept(cached);
            return;
        }

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                String url = "https://openweathermap.org/img/wn/" + code + "@2x.png";
                Image img = ImageIO.read(URI.create(url).toURL());
                if (img == null) {
                    return null;
                }
                return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        CACHE.put(key, icon);
                        onLoaded.accept(icon);
                    }
                } catch (Exception e) {
                    // icon is optional
                }
            }
        }.execute();
    }
}