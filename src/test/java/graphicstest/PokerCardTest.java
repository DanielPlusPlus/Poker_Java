package graphicstest;

import graphics.PokerCard;
import org.junit.Test;

import static org.junit.Assert.*;

public class PokerCardTest {
    @Test
    public void testPokerCardCreation() {
        String imagePath = "assets/images/cards/4_c.png";
        int x = 10;
        int y = 20;

        PokerCard pokerCard = new PokerCard(imagePath, x, y);

        assertNotNull(pokerCard.getIcon());
        assertFalse(pokerCard.isFocusable());
        assertNull(pokerCard.getBorder());
        assertEquals(x, pokerCard.getX());
        assertEquals(y, pokerCard.getY());
        assertEquals(65, pokerCard.getWidth());
        assertEquals(90, pokerCard.getHeight());
    }
}