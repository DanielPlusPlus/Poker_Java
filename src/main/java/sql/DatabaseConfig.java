package sql;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:oracle:thin:@//localhost:1521/xepdb1";

    private DatabaseConfig() {}

    public static String url() {
        return value("Poker_DB_URL", "poker.db.url", DEFAULT_URL);
    }

    public static String username() {
        return value("Poker_DB_USERNAME", "poker.db.username", "");
    }

    public static String password() {
        return value("Poker_DB_PASSWORD", "poker.db.password", "");
    }

    private static String value(String environmentName, String propertyName, String defaultValue) {
        String property = System.getProperty(propertyName);
        if(property != null && !property.isBlank()) {
            return property;
        }
        String environment = System.getenv(environmentName);
        if(environment != null && !environment.isBlank()) {
            return environment;
        }
        String dotEnvValue = loadDotEnv().get(environmentName);
        return dotEnvValue == null || dotEnvValue.isBlank() ? defaultValue : dotEnvValue;
    }

    static Map<String, String> loadDotEnv() {
        String configuredPath = System.getProperty("poker.env.file");
        if(configuredPath == null || configuredPath.isBlank()) {
            configuredPath = System.getenv("Poker_ENV_FILE");
        }
        if(configuredPath == null || configuredPath.isBlank()) {
            configuredPath = defaultEnvFile().toString();
        }
        Path path = Path.of(configuredPath);
        if(!Files.isRegularFile(path)) {
            return Map.of();
        }

        Map<String, String> values = new HashMap<>();
        try {
            for(String line : Files.readAllLines(path)) {
                String trimmed = line.trim();
                if(trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int separator = trimmed.indexOf('=');
                if(separator <= 0) {
                    continue;
                }
                String name = trimmed.substring(0, separator).trim().replace("\uFEFF", "");
                String value = trimmed.substring(separator + 1).trim();
                values.put(name, unquote(value));
            }
        } catch(IOException exception) {
            throw new IllegalStateException("Could not read database configuration file: " + path, exception);
        }
        return Map.copyOf(values);
    }

    private static Path defaultEnvFile() {
        Path applicationConfig = applicationDirectory().resolve(".env");
        if(Files.isRegularFile(applicationConfig)) {
            return applicationConfig;
        }

        String appData = System.getenv("APPDATA");
        if(appData != null && !appData.isBlank()) {
            Path userConfig = Path.of(appData, "Poker", ".env");
            if(Files.isRegularFile(userConfig)) {
                return userConfig;
            }
        }
        return Path.of(".env");
    }

    private static Path applicationDirectory() {
        try {
            Path location = Path.of(DatabaseConfig.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).toAbsolutePath();
            return Files.isRegularFile(location) ? location.getParent() : location;
        } catch(java.net.URISyntaxException exception) {
            throw new IllegalStateException("Could not locate application configuration.", exception);
        }
    }

    private static String unquote(String value) {
        if(value.length() >= 2 &&((value.startsWith("\"") &&
           value.endsWith("\"")) ||(value.startsWith("'") &&
           value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}