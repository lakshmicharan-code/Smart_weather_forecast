package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {

    private static final Properties props = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("config.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Cannot read config.properties: " + e.getMessage());
        }
    }

    public static String get(String key) {
        return props.getProperty(key, "").trim();
    }

    public static String getApiKey() {
        return get("api.key");
    }
}