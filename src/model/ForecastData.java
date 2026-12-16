package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import api.WeatherApiException;

public class ForecastData {

    public static class Hourly {
        public final LocalDateTime time;   // city's local time
        public final double temp;
        public final String description;
        public final String iconCode;
        public final int rainChance;       // %, -1 = not provided

        Hourly(LocalDateTime time, double temp, String description,
               String iconCode, int rainChance) {
            this.time = time;
            this.temp = temp;
            this.description = description;
            this.iconCode = iconCode;
            this.rainChance = rainChance;
        }
    }

    public static class Daily {
        public final LocalDate date;
        public final double min;
        public final double max;
        public final String description;
        public final String iconCode;

        Daily(LocalDate date, double min, double max, String description, String iconCode) {
            this.date = date;
            this.min = min;
            this.max = max;
            this.description = description;
            this.iconCode = iconCode;
        }
    }

    public final String city;
    public final List<Hourly> hourly;
    public final List<Daily> daily;

    private ForecastData(String city, List<Hourly> hourly, List<Daily> daily) {
        this.city = city;
        this.hourly = hourly;
        this.daily = daily;
    }

    public static ForecastData fromJson(String json) throws WeatherApiException {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject cityObj = root.getJSONObject("city");
            ZoneOffset zone = ZoneOffset.ofTotalSeconds(cityObj.optInt("timezone", 0));
            JSONArray list = root.getJSONArray("list");

            List<Hourly> hourly = new ArrayList<>();
            Map<LocalDate, double[]> range = new LinkedHashMap<>();   // [min, max]
            Map<LocalDate, String> desc = new HashMap<>();
            Map<LocalDate, String> icons = new HashMap<>();
            Map<LocalDate, Integer> bestGap = new HashMap<>();

            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                JSONObject main = item.getJSONObject("main");
                JSONObject w = item.getJSONArray("weather").getJSONObject(0);
                String d = w.getString("description");
                String ic = w.optString("icon", "");
                double temp = main.getDouble("temp");
                LocalDateTime t = LocalDateTime.ofEpochSecond(item.getLong("dt"), 0, zone);
                int pop = item.has("pop") ? (int) Math.round(item.getDouble("pop") * 100) : -1;

                if (hourly.size() < 8) {                 // 8 slots x 3 h = 24 h
                    hourly.add(new Hourly(t, temp, d, ic, pop));
                }

                LocalDate day = t.toLocalDate();
                double lo = main.optDouble("temp_min", temp);
                double hi = main.optDouble("temp_max", temp);
                double[] r = range.get(day);
                if (r == null) {
                    range.put(day, new double[] {lo, hi});
                } else {
                    r[0] = Math.min(r[0], lo);
                    r[1] = Math.max(r[1], hi);
                }

                // the slot closest to noon describes the day
                int gap = Math.abs(t.getHour() - 12);
                if (!bestGap.containsKey(day) || gap < bestGap.get(day)) {
                    bestGap.put(day, gap);
                    desc.put(day, d);
                    icons.put(day, ic);
                }
            }

            List<Daily> daily = new ArrayList<>();
            for (Map.Entry<LocalDate, double[]> e : range.entrySet()) {
                if (daily.size() == 5) break;
                daily.add(new Daily(e.getKey(), e.getValue()[0], e.getValue()[1],
                                    desc.get(e.getKey()), icons.get(e.getKey())));
            }

            return new ForecastData(cityObj.optString("name", ""), hourly, daily);

        } catch (JSONException e) {
            throw new WeatherApiException("Could not read forecast data.", e);
        }
    }
}