package model;

import org.json.JSONException;
import org.json.JSONObject;

import api.WeatherApiException;

public class WeatherData {

    public final String city;
    public final String country;
    public final String description;
    public final String iconCode;
    public final double temperature;
    public final double feelsLike;
    public final double windSpeed;   // NaN = not provided
    public final int humidity;       // -1 = not provided
    public final int pressure;       // -1 = not provided
    public final int visibility;     // -1 = not provided (metres)

    private WeatherData(String city, String country, String description,
                        String iconCode, double temperature, double feelsLike,
                        double windSpeed, int humidity, int pressure, int visibility) {
        this.city = city;
        this.country = country;
        this.description = description;
        this.iconCode = iconCode;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.windSpeed = windSpeed;
        this.humidity = humidity;
        this.pressure = pressure;
        this.visibility = visibility;
    }

    // Converts the raw JSON text from the API into a WeatherData object
    public static WeatherData fromJson(String json) throws WeatherApiException {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject main = root.getJSONObject("main");
            JSONObject w = root.getJSONArray("weather").getJSONObject(0);
            JSONObject wind = root.optJSONObject("wind");
            JSONObject sys = root.optJSONObject("sys");

            return new WeatherData(
                    root.getString("name"),
                    sys != null ? sys.optString("country", "") : "",
                    w.getString("description"),
                    w.getString("icon"),
                    main.getDouble("temp"),
                    main.getDouble("feels_like"),
                    wind != null ? wind.optDouble("speed", Double.NaN) : Double.NaN,
                    main.optInt("humidity", -1),
                    main.optInt("pressure", -1),
                    root.optInt("visibility", -1));
        } catch (JSONException e) {
            throw new WeatherApiException("Could not read weather data.", e);
        }
    }
}