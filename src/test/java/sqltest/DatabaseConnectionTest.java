package sqltest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sql.DatabaseConnection;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseConnectionTest {
    private static final String[] PROPERTY_NAMES = {
            "poker.db.url", "poker.db.username", "poker.db.password"
    };
    private final String[] oldValues = new String[PROPERTY_NAMES.length];

    @BeforeEach
    void captureProperties() {
        for(int i = 0; i < PROPERTY_NAMES.length; ++i) {
            oldValues[i] = System.getProperty(PROPERTY_NAMES[i]);
        }
    }

    @AfterEach
    void restoreProperties() {
        for(int i = 0; i < PROPERTY_NAMES.length; ++i) {
            if(oldValues[i] == null) System.clearProperty(PROPERTY_NAMES[i]);
            else System.setProperty(PROPERTY_NAMES[i], oldValues[i]);
        }
    }

    @Test
    void rejectsUnsupportedDatabaseUrlAfterCredentialValidation() {
        for(int i = 0; i < PROPERTY_NAMES.length; ++i) {
            oldValues[i] = System.getProperty(PROPERTY_NAMES[i]);
        }

        System.setProperty("poker.db.url", "jdbc:unsupported:test");
        System.setProperty("poker.db.username", "unit-test");
        System.setProperty("poker.db.password", "unit-test");

        SQLException exception = assertThrows(SQLException.class, DatabaseConnection::open);
        assertFalse(exception.getMessage().contains("credentials are not configured"));
    }
}