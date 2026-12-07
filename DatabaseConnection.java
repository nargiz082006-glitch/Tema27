package restaurant;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() throws RestaurantException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RestaurantException("Файл db.properties не найден в src/main/resources.");
            }
            props.load(input);
            this.url = props.getProperty("db.url");
            this.user = props.getProperty("db.user");
            this.password = props.getProperty("db.password", "");
        } catch (IOException e) {
            throw new RestaurantException("Ошибка чтения настроек БД: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() throws RestaurantException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws RestaurantException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RestaurantException("Не удалось подключиться к PostgreSQL: " + e.getMessage());
        }
    }
}