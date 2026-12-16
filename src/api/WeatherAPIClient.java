package api;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import util.Config;

public class WeatherAPIClient {

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    // One shared client for the whole app
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .build();

    private WeatherAPIClient() {
    }

    // Current weather as JSON text
    public static String fetchCurrentWeather(String city) throws WeatherApiException {
        return sendRequest("weather", city);
    }

    // 5-day forecast (every 3 hours) as JSON text
    public static String fetchForecast(String city) throws WeatherApiException {
        return sendRequest("forecast", city);
    }

    private static String sendRequest(String endpoint, String city) throws WeatherApiException {
        String apiKey = Config.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new WeatherApiException("API key is missing. Check config.properties.");
        }
        if (city == null || city.isBlank()) {
            throw new WeatherApiException("Please enter a city name.");
        }

        String encodedCity = URLEncoder.encode(city.trim(), StandardCharsets.UTF_8);
        String url = BASE_URL + endpoint + "?q=" + encodedCity
                + "&units=metric&appid=" + apiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<String> response = CLIENT
                    .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .get(12, TimeUnit.SECONDS);
            return handleResponse(response);

        } catch (TimeoutException e) {
            throw new WeatherApiException(
                    "Timed out. Check your internet, VPN or proxy.", e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof HttpTimeoutException) {
                throw new WeatherApiException("The request timed out. Please try again.", e);
            }
            throw new WeatherApiException(
                    "No internet connection or server unreachable.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("The request was interrupted.", e);
        }
    }

    private static String handleResponse(HttpResponse<String> response)
            throws WeatherApiException {
        int status = response.statusCode();

        switch (status) {
            case 200:
                return response.body();
            case 400:
                throw new WeatherApiException("Invalid search. Please check the city name.");
            case 401:
                throw new WeatherApiException(
                        "Invalid API key. It may still be activating (can take up to 2 hours).");
            case 404:
                throw new WeatherApiException("City not found. Please check the spelling.");
            case 429:
                throw new WeatherApiException("Too many requests. Please wait and try again.");
            default:
                if (status >= 500) {
                    throw new WeatherApiException(
                            "Weather server problem (code " + status + "). Try again later.");
                }
                throw new WeatherApiException("Unexpected response (code " + status + ").");
        }
    }
}