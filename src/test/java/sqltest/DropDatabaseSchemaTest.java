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

import static org.junit.Assert.assertEquals;

public class DropDatabaseSchemaTest {
    private Connection connection;

    @Before
    public void setUp() {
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
        try {
            connection.close();
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @Test
    public void testDroptable() {
        new CreateDatabaseSchema();
        new DropDatabaseSchema();
        try(Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM user_tables WHERE table_name = 'USERS'");
            if(resultSet.next()) {
                int count = resultSet.getInt(1);
                assertEquals(0, count);
            }
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }

    @Test
    public void testDropSequence() {
        new CreateDatabaseSchema();
        new DropDatabaseSchema();
        try(Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM user_sequences WHERE sequence_name = 'USER_ID'");
            if(resultSet.next()) {
                int count = resultSet.getInt(1);
                assertEquals(0, count);
            }
        } catch(SQLException e) {
            throw new AssertionError("Database integration test failed.", e);
        }
    }
}