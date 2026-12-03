package sqltest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sql.CreateDatabaseSchema;
import sql.DropDatabaseSchema;
import sql.LeaderboardService;

import static org.junit.Assert.assertEquals;

public class LeaderboardServiceTest {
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
    public void testLeaderboardService() {
        new LeaderboardService();
        assertEquals("         Luke \t\t      2000\n         Ruby \t\t      1000\n", LeaderboardService.result);
    }
}