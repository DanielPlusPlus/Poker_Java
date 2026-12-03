package sqltest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AccountDeletionServiceTest {
    private Connection connection;

    @Before
    public void setUp() {
        String url = "jdbc:oracle:thin:@//localhost:1521/xe";
        String username = "root";
        String password = "root";
        try {
            connection = DriverManager.getConnection(url, username, password);
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE table users_test(" +
                    "id_user NUMBER CONSTRAINT id_user_test_pk PRIMARY KEY, " +
                    "username VARCHAR2(30) CONSTRAINT username_uq UNIQUE, " +
                    "password VARCHAR2(30), " +
                    "chips NUMBER)");

            statement.executeUpdate("INSERT INTO users_test VALUES(1, 'Ruby' , 'ruby123', 1000)");
            statement.executeUpdate("INSERT INTO users_test VALUES(2, 'Luke' , 'luke', 2000)");
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }

        String delete = "DELETE FROM users_test WHERE username = 'Ruby' AND password = 'ruby123'";
        try(Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(delete);
        } catch(SQLException e) {
            throw new AssertionError("Could not delete the test account.", e);
        }
    }

    @After
    public void tearDown() {
        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP table users_test");
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
        try {
            connection.close();
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @Test
    public void testDeleteUser() {
        try(Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users_test WHERE username = 'Ruby'");
            if(resultSet.next()) {
                int count = resultSet.getInt(1);
                assertEquals(0, count);
            }
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }
}