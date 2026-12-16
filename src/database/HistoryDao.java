package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HistoryDao {

    public void add(String city) throws SQLException {
        String sql = "INSERT INTO search_history (city_name) VALUES (?)";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            ps.executeUpdate();
        }
    }

    // Latest searches, each city once, newest first
    public List<String> getRecent(int limit) throws SQLException {
        List<String> cities = new ArrayList<>();
        String sql = "SELECT city_name, MAX(searched_at) AS last_time "
                   + "FROM search_history GROUP BY city_name "
                   + "ORDER BY last_time DESC LIMIT ?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cities.add(rs.getString("city_name"));
                }
            }
        }
        return cities;
    }

    public void clear() throws SQLException {
        try (Connection con = Db.connect();
             Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM search_history");
        }
    }
}