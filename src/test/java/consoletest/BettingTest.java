package consoletest;
import console.Player;
import console.Game;
import console.Betting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;

class BettingTest {
    private static final InputStream ORIGINAL_INPUT = System.in;
    private Player g1, g2;
    private Betting betting;

    @BeforeEach
    void setUp() {
        String name1 = "Player 1";
        assertEquals("Player 1", name1);
        String name2 = "Player 2";
        assertEquals("Player 2", name2);
        long chips1 = 1000;
        assertEquals(1000, chips1);
        long chips2 = 2000;
        assertEquals(2000, chips2);
        g1 = new Player(name1, chips1);
        g2 = new Player(name2, chips2);
        Game.pot = 100;
    }

    @Test
    void foldBetting() {
        String userInput = "1";
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        betting = new Betting(g1,g2);
        assertEquals("1", userInput);
        betting.foldBetting(g1);
        assertFalse(Game.running);
        System.setIn(ORIGINAL_INPUT);
    }

    @Test
    void raiseBetting() {
        String userInput = String.format("3%s200%s200",System.lineSeparator(),System.lineSeparator());
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        String[] answers = userInput.split(System.lineSeparator());
        betting = new Betting(g1,g2);
        assertEquals("3", answers[0]);
        g1.chips -= 200;
        betting.raiseBetting(g1);
        assertEquals(400, g1.chips);
        System.setIn(ORIGINAL_INPUT);
    }

    @Test
    void callBetting() {
        String userInput = "2";
        ByteArrayInputStream bais = new ByteArrayInputStream(userInput.getBytes());
        System.setIn(bais);
        betting = new Betting(g1,g2);
        betting.ch = 0;
        assertEquals(0,betting.ch);
        assertEquals("2", userInput);
        betting.callBetting(g1);
        assertEquals(200,Game.pot);
        assertEquals(800,g1.chips);
        System.setIn(ORIGINAL_INPUT);
    }
}