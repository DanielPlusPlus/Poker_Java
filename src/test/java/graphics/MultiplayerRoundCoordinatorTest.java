package graphics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class MultiplayerRoundCoordinatorTest {
    @Test
    void resetsRoundViewBeforeStartingMultiplayer() {
        PokerPanel panel = mock(PokerPanel.class);
        panel.running = false;
        panel.isRunning = false;
        panel.enabled = false;
        panel.enabled2 = true;
        panel.changeableWhite = false;
        panel.changeableGreen = true;
        panel.changeableRed = true;

        MultiplayerRoundCoordinator coordinator =
                new MultiplayerRoundCoordinator(panel, new BettingDialog(panel));

        coordinator.resetView();

        assertTrue(panel.running);
        assertTrue(panel.isRunning);
        assertTrue(panel.enabled);
        assertFalse(panel.enabled2);
        assertTrue(panel.changeableWhite);
        assertFalse(panel.changeableGreen);
        assertFalse(panel.changeableRed);
    }
}