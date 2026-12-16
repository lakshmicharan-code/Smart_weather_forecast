package weatherproj;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import api.WeatherApiException;
import database.FavoriteCityDAO;
import database.SearchHistoryDAO;
import database.WeatherHistoryDAO;
import model.City;
import model.ForecastData;
import model.WeatherData;
import service.ForecastService;
import service.WeatherService;

public class BackendTest {

    public static void main(String[] args) {
        WeatherService weatherService = new WeatherService();
        ForecastService forecastService = new ForecastService();
        FavoriteCityDAO favoriteDao = new FavoriteCityDAO();
        SearchHistoryDAO searchDao = new SearchHistoryDAO();
        WeatherHistoryDAO weatherDao = new WeatherHistoryDAO();

        // Test 1: valid city, full flow
        System.out.println("=== Test 1: valid city (Mumbai) ===");
        try {
            WeatherData w = weatherService.getCurrentWeather("Mumbai");
            searchDao.addSearch("Mumbai");
            weatherDao.saveIfDue(w, 30);

            System.out.println(w.getCityName() + ", " + w.getCountryCode() + " | "
                    + w.getTemperature() + " C | " + w.getDescription());
            System.out.println("Pressure: " + w.getPressure() + " hPa | Visibility: "
                    + (w.getVisibility() < 0 ? "N/A" : w.getVisibility() + " m"));

            List<ForecastData> forecast = forecastService.getForecast("Mumbai");
            Map<LocalDate, List<ForecastData>> days =
                    forecastService.groupByDay(forecast, w.getTimezoneOffset());
            System.out.println("Forecast days: " + days.size()
                    + ", hourly entries: " + forecastService.getNextEntries(forecast, 8).size());

            City city = new City(w.getCityName(), w.getCountryCode());
            favoriteDao.addFavorite(city);
            System.out.println("Favorite saved: " + favoriteDao.isFavorite(city));
        } catch (WeatherApiException e) {
            System.out.println("API ERROR: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("DATABASE ERROR: " + e.getMessage());
        }

        // Test 2: invalid city
        System.out.println("\n=== Test 2: invalid city ===");
        try {
            weatherService.getCurrentWeather("Xyzabcnotacity");
            System.out.println("UNEXPECTED: no error");
        } catch (WeatherApiException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        // Test 3: empty input
        System.out.println("\n=== Test 3: empty input ===");
        try {
            weatherService.getCurrentWeather("   ");
            System.out.println("UNEXPECTED: no error");
        } catch (WeatherApiException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        // Test 4: lists from database
        System.out.println("\n=== Test 4: database lists ===");
        try {
            System.out.println("Favorites: " + favoriteDao.getFavorites());
            System.out.println("Recent searches: " + searchDao.getRecentSearches(5));
        } catch (SQLException e) {
            System.out.println("DATABASE ERROR: " + e.getMessage());
        }

        System.out.println("\nBackend test finished.");
    }
}