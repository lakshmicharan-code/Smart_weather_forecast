package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.WeatherData;

public class ObservationDao {

    // One saved reading. Unknown values are null (never made-up numbers).
    public record Observation(String city, double temperature, Integer humidity,
                              Double windSpeed, String description, Timestamp time) { }

    public void save(WeatherData w) throws SQLException {
        String sql = "INSERT INTO weather_observations "
                   + "(city_name, temperature, humidity, wind_speed, description) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, w.city);
            ps.setDouble(2, w.temperature);

            if (w.humidity < 0) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, w.humidity);

            if (Double.isNaN(w.windSpeed)) ps.setNull(4, Types.DOUBLE);
            else ps.setDouble(4, w.windSpeed);

            ps.setString(5, w.description);
            ps.executeUpdate();
        }
    }

    public List<Observation> getRecent(int limit) throws SQLException {
        List<Observation> list = new ArrayList<>();
        String sql = "SELECT city_name, temperature, humidity, wind_speed, description, observed_at "
                   + "FROM weather_observations ORDER BY observed_at DESC, id DESC LIMIT ?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Observation(
                            rs.getString("city_name"),
                            rs.getDouble("temperature"),
                            (Integer) rs.getObject("humidity"),
                            (Double) rs.getObject("wind_speed"),
                            rs.getString("description"),
                            rs.getTimestamp("observed_at")));
                }
            }
        }
        return list;
    }
}