package main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemporarySecondPlayerTest {
    @Test
    void configuresThisProcessAsAClient() {
        String previousValue = System.getProperty("poker.server.start");
        try {
            System.setProperty("poker.server.start", "true");

            TemporarySecondPlayer.configureClientMode();

            assertEquals("false", System.getProperty("poker.server.start"));
        } finally {
            if(previousValue == null) System.clearProperty("poker.server.start");
            else System.setProperty("poker.server.start", previousValue);
        }
    }
}