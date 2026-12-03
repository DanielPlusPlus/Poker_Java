package sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection open() throws SQLException {
        String username = DatabaseConfig.username();
        String password = DatabaseConfig.password();
        if(username.isBlank() || password.isBlank()) {
            throw new SQLException("Database credentials are not configured...");
        }
        return DriverManager.getConnection(DatabaseConfig.url(), username, password);
    }
}