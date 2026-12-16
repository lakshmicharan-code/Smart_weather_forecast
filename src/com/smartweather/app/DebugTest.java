package com.smartweather.app;

import api.WeatherAPIClient;
import model.ForecastData;
import model.WeatherData;

public class DebugTest {

    public static void main(String[] args) {
        long t0 = System.currentTimeMillis();
        try {
            System.out.println("1. Calling fetchCurrentWeather...");
            String json = WeatherAPIClient.fetchCurrentWeather("Anantapur");
            System.out.println("2. Got JSON, length " + json.length()
                    + " (" + (System.currentTimeMillis() - t0) + " ms)");

            WeatherData w = WeatherData.fromJson(json);
            System.out.println("3. Parsed: " + w.city + ", " + w.temperature
                    + " C, " + w.description);

            String fj = WeatherAPIClient.fetchForecast("Anantapur");
            ForecastData f = ForecastData.fromJson(fj);
            System.out.println("4. Forecast: " + f.hourly.size() + " hourly slots, "
                    + f.daily.size() + " days");

            System.out.println("ALL OK (" + (System.currentTimeMillis() - t0) + " ms)");
        } catch (Throwable t) {
            System.out.println("FAILED: " + t);
            t.printStackTrace();
        }
        System.exit(0);
    }
}