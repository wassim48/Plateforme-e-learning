package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnect {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("APP_DB_URL");
        String user = System.getenv("APP_DB_USER");
        String password = System.getenv("APP_DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new SQLException("Configure APP_DB_URL, APP_DB_USER, and APP_DB_PASSWORD");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
