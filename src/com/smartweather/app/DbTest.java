package com.smartweather.app;

import api.WeatherAPIClient;
import database.Db;
import database.FavoriteDao;
import database.HistoryDao;
import database.ObservationDao;
import model.WeatherData;

public class DbTest {

    public static void main(String[] args) {
        try {
            try (var con = Db.connect()) {
                System.out.println("1. MySQL connected: " + con.getCatalog());
            }

            FavoriteDao fav = new FavoriteDao();
            fav.add("Db Test City");
            fav.add("Db Test City");   // duplicate, should be ignored
            System.out.println("2. Favourites: " + fav.getAll());
            fav.remove("Db Test City");
            System.out.println("3. After remove: " + fav.getAll());

            HistoryDao hist = new HistoryDao();
            hist.add("Anantapur");
            hist.add("Hyderabad");
            System.out.println("4. Recent searches: " + hist.getRecent(5));
            hist.clear();   // clears the test rows
            System.out.println("5. After clear: " + hist.getRecent(5));

            // real weather from the API, saved to the database
            WeatherData w = WeatherData.fromJson(WeatherAPIClient.fetchCurrentWeather("Anantapur"));
            ObservationDao obs = new ObservationDao();
            obs.save(w);
            System.out.println("6. Saved observation. Latest: " + obs.getRecent(1));

            System.out.println("DB OK");
        } catch (Throwable t) {
            System.out.println("FAILED: " + t);
            t.printStackTrace();
        }
        System.exit(0);
    }
}