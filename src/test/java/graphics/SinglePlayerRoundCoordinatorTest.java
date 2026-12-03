package graphics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class SinglePlayerRoundCoordinatorTest {
    @Test
    void canBeCreatedWithPanelAndBettingDialogDependencies() {
        PokerPanel panel = mock(PokerPanel.class);

        SinglePlayerRoundCoordinator coordinator =
                new SinglePlayerRoundCoordinator(panel, new BettingDialog(panel));

        assertNotNull(coordinator);
    }
}