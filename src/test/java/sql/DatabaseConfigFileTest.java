package sql;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseConfigFileTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsInstallerGeneratedConfigurationFile() throws Exception {
        Path configFile = temporaryDirectory.resolve(".env");
        Files.writeString(configFile,
                """
                        POKER_DB_URL=jdbc:oracle:thin:@//dbhost:1521/pdb1
                        POKER_DB_USERNAME=poker_user
                        POKER_DB_PASSWORD=test-secret
                        """);

        String oldPath = System.getProperty("poker.env.file");
        try {
            System.setProperty("poker.env.file", configFile.toString());

            Map<String, String> values = DatabaseConfig.loadDotEnv();

            assertEquals("jdbc:oracle:thin:@//dbhost:1521/pdb1", values.get("POKER_DB_URL"));
            assertEquals("poker_user", values.get("POKER_DB_USERNAME"));
            assertEquals("test-secret", values.get("POKER_DB_PASSWORD"));
        } finally {
            if(oldPath == null) {
                System.clearProperty("poker.env.file");
            } else {
                System.setProperty("poker.env.file", oldPath);
            }
        }
    }
}