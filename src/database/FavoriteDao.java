package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDao {

    // Adds a city. Saving the same city twice is ignored (city_name is UNIQUE).
    public void add(String city) throws SQLException {
        String sql = "INSERT IGNORE INTO favorite_cities (city_name) VALUES (?)";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            ps.executeUpdate();
        }
    }

    public void remove(String city) throws SQLException {
        String sql = "DELETE FROM favorite_cities WHERE city_name = ?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            ps.executeUpdate();
        }
    }

    public boolean exists(String city) throws SQLException {
        String sql = "SELECT 1 FROM favorite_cities WHERE city_name = ?";
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String> getAll() throws SQLException {
        List<String> cities = new ArrayList<>();
        String sql = "SELECT city_name FROM favorite_cities ORDER BY added_at DESC";
        try (Connection con = Db.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cities.add(rs.getString("city_name"));
            }
        }
        return cities;
    }
}