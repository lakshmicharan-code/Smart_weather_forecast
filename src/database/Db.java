package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import util.Config;

public class Db {

    public static Connection connect() throws SQLException {
        String url = Config.get("db.url");
        if (url.isEmpty()) {
            throw new SQLException("db.url is missing in config.properties");
        }
        DriverManager.setLoginTimeout(5);   // fail fast if MySQL is off
        return DriverManager.getConnection(url, Config.get("db.user"), Config.get("db.password"));
    }
}