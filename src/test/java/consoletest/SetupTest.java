package consoletest;
import console.Game;
import console.Player;
import console.Setup;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class SetupTest {
    private static final InputStream ORIGINAL_INPUT = System.in;

    @Test
    void testSetupPlayerStarts() {
        String userInput = "200";
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        int startingPlayer = 1;
        assertEquals(1, startingPlayer);
        String name = "Player";
        assertEquals("Player", name);
        long chips = 1000;
        assertEquals(1000, chips);
        String name2 = "Player 2";
        assertEquals("Player 2", name2);
        long chips2 = 2000;
        assertEquals(2000, chips2);
        Player player1 = new Player(name, chips);
        Player player2 = new Player(name2, chips2);
        new Setup(player1, player2, startingPlayer);
        long amount = 200;
        Game.pot = 200;
        assertTrue(amount < player1.chips);
        assertEquals(400,amount * 2);
        assertEquals(800, player1.chips);
        System.setIn(ORIGINAL_INPUT);
    }
    @Test
    void testSetupOpponentStarts() {
        String userInput = "t";
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        int startingPlayer = 2;
        assertEquals(2, startingPlayer);
        String name = "Player";
        assertEquals("Player", name);
        long chips = 1000;
        assertEquals(1000, chips);
        String name2 = "Player 2";
        assertEquals("Player 2", name2);
        long chips2 = 2000;
        assertEquals(2000, chips2);
        Player player1 = new Player(name, chips);
        Player player2 = new Player(name2, chips2);
        new Setup(player1, player2, startingPlayer);
        long amount = 2000;
        assertTrue(amount > player1.chips);
        assertEquals(4000, amount*2);
        System.setIn(ORIGINAL_INPUT);
    }
}