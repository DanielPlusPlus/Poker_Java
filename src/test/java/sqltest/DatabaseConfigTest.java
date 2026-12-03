package sqltest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sql.DatabaseConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseConfigTest {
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
    void systemPropertiesOverrideOtherConfigurationSources() {
        for(int i = 0; i < PROPERTY_NAMES.length; ++i) {
            oldValues[i] = System.getProperty(PROPERTY_NAMES[i]);
        }

        System.setProperty("poker.db.url", "jdbc:test:override");
        System.setProperty("poker.db.username", "test-user");
        System.setProperty("poker.db.password", "test-password");

        assertEquals("jdbc:test:override", DatabaseConfig.url());
        assertEquals("test-user", DatabaseConfig.username());
        assertEquals("test-password", DatabaseConfig.password());
    }
}