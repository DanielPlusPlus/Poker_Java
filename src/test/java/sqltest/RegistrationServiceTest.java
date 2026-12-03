package sqltest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sql.CreateDatabaseSchema;
import sql.DropDatabaseSchema;
import sql.RegistrationService;

import static org.junit.Assert.assertEquals;

public class RegistrationServiceTest {
    private Connection connection;

    @Before
    public void setUp() {
        new CreateDatabaseSchema();
        try {
            String url = "jdbc:oracle:thin:@//localhost:1521/xe";
            String username = "root";
            String password = "root";
            connection = DriverManager.getConnection(url, username, password);
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @After
    public void tearDown() {
        new DropDatabaseSchema();
        try {
            connection.close();
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @Test
    public void testRegistrationServiceSuccessful() {
        new RegistrationService("Danny", "Zuko");
        try(Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            if(resultSet.next()) {
                int count = resultSet.getInt(1);
                assertEquals(3, count);
            }
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @Test
    public void testRegistrationServiceFailed() {
        new RegistrationService("Ruby", "ruby123");
        try(Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            if(resultSet.next()) {
                int count = resultSet.getInt(1);
                assertEquals(2, count);
            }
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }
}