package graphics;

import org.junit.jupiter.api.Test;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

class MultiplayerControllerTest {
    @Test
    void statusUpdatesAreSafeToRequestOffTheSwingThread() throws Exception {
        PokerPanel panel = mock(PokerPanel.class);
        MultiplayerController controller = new MultiplayerController(panel);

        assertDoesNotThrow(controller::setStatusWaiting);
        SwingUtilities.invokeAndWait(() -> {});
    }
}