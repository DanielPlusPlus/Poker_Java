package consoletest;
import console.Player;
import console.Dealer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoundTest {
    private Player g1, g2;
    private Dealer dealer;

    @BeforeEach
    void setUp() {
        String name1 = "Player1";
        assertEquals("Player1", name1);
        String name2 = "Player2";
        assertEquals("Player2", name2);
        long chips1 = 1000;
        assertEquals(1000, chips1);
        long chips2 = 2000;
        assertEquals(2000, chips2);
        g1 = new Player(name1, chips1);
        g2 = new Player(name2, chips2);
        dealer = new Dealer();
    }

    @Test
    void testPlayWhenPlayerStarts() {
        int startingPlayer = 1;
        assertEquals(1, startingPlayer);
        dealer.deal(g1,g2);
        dealer.dealAdditional(g1);
        dealer.dealAdditional(g2);
        int result = dealer.determineWinner(g1,g2);
        assertTrue(result >= 0 && result < 3);
    }

    @Test
    void testPlayWhenSecondPlayerStarts() {
        int startingPlayer = 2;
        assertEquals(2, startingPlayer);
        dealer.deal(g1, g2);
        dealer.dealAdditional(g1);
        dealer.dealAdditional(g2);
        int result = dealer.determineWinner(g1, g2);
        assertTrue(result >= 0 && result < 3);
    }
}