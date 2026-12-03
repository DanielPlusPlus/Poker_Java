package consoletest;
import console.Player;
import console.CardDiscard;
import console.Dealer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class CardDiscardTest {
    private static final InputStream ORIGINAL_INPUT = System.in;

    @Test
    void testCardDiscardWithExchange() {
        String userInput = String.format("t%sn%st%st%sn%st", System.lineSeparator(),
                                         System.lineSeparator(), System.lineSeparator(),
                                         System.lineSeparator(), System.lineSeparator());
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        Dealer dealer = new Dealer();
        String name = "Player";
        assertEquals("Player", name);
        long chips = 1000;
        assertEquals(1000, chips);
        Player player = new Player(name, chips);
        Player player2 = new Player("Player 2",2000);
        dealer.deal(player,player2);
        new CardDiscard(player);
        System.setIn(ORIGINAL_INPUT);
    }

    @Test
    void testCardDiscardWithoutExchange() {
        String userInput = "n";
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        String expected = "Hand was left unchanged.";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(baos);
        System.setOut(printStream);
        String name = "Player";
        assertEquals("Player", name);
        long chips = 1000;
        assertEquals(1000, chips);
        Player player = new Player(name, chips);
        new CardDiscard(player);
        String[] answers = baos.toString().split(System.lineSeparator());
        String actual = answers[1];
        assertEquals(expected, actual);
        System.setIn(ORIGINAL_INPUT);

    }
}