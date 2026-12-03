package server_client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerTest {
    private final String previousPort = System.getProperty("poker.server.port");

    @AfterEach
    void restorePort() {
        if(previousPort == null) System.clearProperty("poker.server.port");
        else System.setProperty("poker.server.port", previousPort);
    }

    @Test
    void usesDefaultPortWhenNoOverrideIsConfigured() {
        System.clearProperty("poker.server.port");

        assertEquals(12345, Server.configuredPort());
    }

    @Test
    void honorsConfiguredPort() {
        System.setProperty("poker.server.port", "23456");

        assertEquals(23456, Server.configuredPort());
    }
}