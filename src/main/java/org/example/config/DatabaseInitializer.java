package org.example.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.example.config.SchemaSql.*;

public class DatabaseInitializer {
    public static boolean initializeDatabase() {
        try(Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement()) {

            statement.execute(CREATE_USERS_TABLE);
            statement.execute(CREATE_PROJECTS_TABLE);
            statement.execute(CREATE_TASKS_TABLE);

            return true;
        }
        catch(SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            return false;
        }
    }
}
