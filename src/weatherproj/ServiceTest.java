package weatherproj;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import api.WeatherApiException;
import model.ForecastData;
import model.WeatherData;
import service.ForecastService;
import service.WeatherService;

public class ServiceTest {
    public static void main(String[] args) {
        try {
            WeatherService weatherService = new WeatherService();
            ForecastService forecastService = new ForecastService();

            WeatherData w = weatherService.getCurrentWeather("Hyderabad");
            System.out.println("Now: " + w.getCityName() + " " + w.getTemperature()
                    + " C, " + w.getDescription());

            List<ForecastData> forecast = forecastService.getForecast("Hyderabad");
            List<ForecastData> hourly = forecastService.getNextEntries(forecast, 8);
            System.out.println("Hourly entries: " + hourly.size());

            Map<LocalDate, List<ForecastData>> days =
                    forecastService.groupByDay(forecast, w.getTimezoneOffset());
            System.out.println("Days found: " + days.size());

            for (Map.Entry<LocalDate, List<ForecastData>> day : days.entrySet()) {
                System.out.println(day.getKey() + " | min "
                        + forecastService.getDayMin(day.getValue()) + " | max "
                        + forecastService.getDayMax(day.getValue()) + " | entries "
                        + day.getValue().size());
            }
        } catch (WeatherApiException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}