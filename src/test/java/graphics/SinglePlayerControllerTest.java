package graphics;

import console.Player;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SinglePlayerControllerTest {
    @Test
    void rendersThePlayerHandWhenCardsAreEnabled() {
        PokerPanel panel = mock(PokerPanel.class);
        panel.player1 = new Player("Player", 1000);
        panel.player2 = new Player("AI", 1000);
        panel.enabled = true;
        when(panel.getWidth()).thenReturn(800);
        when(panel.getHeight()).thenReturn(600);
        when(panel.scale(anyInt())).thenAnswer(invocation -> invocation.getArgument(0));

        SinglePlayerController controller = new SinglePlayerController(panel);
        BufferedImage canvas = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();
        try {
            assertDoesNotThrow(() -> controller.render(graphics));
        } finally {
            graphics.dispose();
        }
    }
}