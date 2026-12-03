package graphicstest;
import javax.swing.*;

import graphics.PokerFrame;
import org.junit.Test;
import sql.CreateDatabaseSchema;
import sql.DropDatabaseSchema;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PokerFrameTest {
    @Test
    public void testPokerFrameCreation() throws Exception {
        PokerFrame pokerFrame = null;
        try {
            new CreateDatabaseSchema();
            pokerFrame = new PokerFrame(1);
            assertEquals("Poker", pokerFrame.getTitle());
            assertTrue(pokerFrame.isResizable());
            assertTrue(pokerFrame.isVisible());
            assertEquals(JFrame.EXIT_ON_CLOSE, pokerFrame.getDefaultCloseOperation());
            assertTrue(pokerFrame.getMinimumSize().width >= 640);
            assertTrue(pokerFrame.getMinimumSize().height >= 360);
        } finally {
            if(pokerFrame != null) {
                pokerFrame.dispose();
            }
            new DropDatabaseSchema();
        }
    }
}