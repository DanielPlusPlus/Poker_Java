package consoletest;

import console.Dealer;
import console.Game;
import console.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {
    private static final InputStream ORIGINAL_INPUT = System.in;
    private static final PrintStream ORIGINAL_OUTPUT = System.out;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        player1 = new Player("Player1", 1000);
        player2 = new Player("Player2", 2000);
        Game.player1 = player1;
        Game.player2 = player2;
        Game.pot = 100;
        Game.running = true;
    }

    @AfterEach
    void restoreProcessStreams() {
        System.setIn(ORIGINAL_INPUT);
        System.setOut(ORIGINAL_OUTPUT);
    }

    @Test
    void showCardsPrintsBothHands() {
        Dealer dealer = new Dealer();
        dealer.deal(player1, player2);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Game.showCards();

        String[] lines = output.toString(StandardCharsets.UTF_8).split(System.lineSeparator());
        assertEquals("Opponent cards: " + player2, lines[0]);
        assertEquals("Player cards Player1: " + player1, lines[1]);
    }

    @Test
    void aiFoldStopsTheGameAndClearsOpponentHand() {
        player2.hand.add(new console.Card("c", "A"));

        Game.aiBetting(1);

        assertFalse(Game.running);
        assertEquals(0, player2.hand.size());
    }

    @Test
    void aiCallAddsEnteredAmountToPot() {
        System.setIn(new ByteArrayInputStream("75".getBytes(StandardCharsets.UTF_8)));
        setGameField("scanner", new Scanner(System.in));

        Game.aiBetting(2);

        assertEquals(175, Game.pot);
    }

    @Test
    void aiRaiseAddsRandomAmountWithinItsConfiguredRange() {
        setGameField("random", new Random(1));

        Game.aiBetting(3);

        assertTrue(Game.pot >= 100 && Game.pot < 200);
    }

    private static void setGameField(String name, Object value) {
        try {
            Field field = Game.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch(ReflectiveOperationException exception) {
            throw new AssertionError("Could not configure Game test state.", exception);
        }
    }
}