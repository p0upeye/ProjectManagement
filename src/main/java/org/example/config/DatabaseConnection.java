package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    static {
        if(URL == null || USER == null || PASSWORD == null) {
            throw new RuntimeException("Environment variables not set!");
        }
    }

    /**
     * Встановлює та повертає з'єднання з базою даних.
     * @return Об'єкт Connection для взаємодії з базою даних.
     * @throws SQLException У разі помилки під час встановлення з'єднання.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    /**
     * Тестує з'єднання з базою даних.
     * @return true, якщо з'єднання встановлено успішно, інакше false.
     */
    public static boolean testConnection() {
        try(Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        }
        catch(SQLException e) {
            return false;
        }
    }
}
