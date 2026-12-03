package main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void configuresThisProcessAsTheLocalServer() {
        String previousValue = System.getProperty("poker.server.start");
        try {
            System.setProperty("poker.server.start", "false");

            Main.configureServerMode();

            assertEquals("true", System.getProperty("poker.server.start"));
        } finally {
            restoreProperty(previousValue);
        }
    }

    private void restoreProperty(String value) {
        if(value == null) System.clearProperty("poker.server.start");
        else System.setProperty("poker.server.start", value);
    }
}