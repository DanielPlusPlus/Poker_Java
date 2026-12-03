package sql;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateDatabaseSchemaStartupTest {
    @Test
    void reportsDatabaseConnectionFailureToStartup() {
        String oldUrl = System.getProperty("poker.db.url");
        String oldUsername = System.getProperty("poker.db.username");
        String oldPassword = System.getProperty("poker.db.password");
        try {
            System.setProperty("poker.db.url", "jdbc:invalid:poker-test");
            System.setProperty("poker.db.username", "test-user");
            System.setProperty("poker.db.password", "test-password");

            assertThrows(SQLException.class, CreateDatabaseSchema::createIfMissing);
        } finally {
            restoreProperty("poker.db.url", oldUrl);
            restoreProperty("poker.db.username", oldUsername);
            restoreProperty("poker.db.password", oldPassword);
        }
    }

    private void restoreProperty(String name, String value) {
        if(value == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, value);
        }
    }
}