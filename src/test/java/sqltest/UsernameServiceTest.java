package sqltest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sql.CreateDatabaseSchema;
import sql.DropDatabaseSchema;
import sql.UsernameService;

import static org.junit.Assert.assertEquals;

public class UsernameServiceTest {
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
    public void testUsernameService() {
        new UsernameService(1);
        assertEquals("Ruby", UsernameService.name);
    }
}