package consoletest;
import console.Player;
import console.Card;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assert;

public class PlayerTest {
    private Player player;

    @Before
    public void setUp() {
        player = new Player("Player", 1000);
    }

    @Test
    public void testClearHand() {
        player.hand.add(new Card("h", "A"));
        player.hand.add(new Card("d", "K"));
        player.clearHand();
        Assert.assertTrue(player.hand.isEmpty());
    }

    @Test
    public void testFold() {
        player.hand.add(new Card("h", "A"));
        player.hand.add(new Card("d", "K"));
        boolean result = player.fold();
        Assert.assertTrue(player.hand.isEmpty());
        Assert.assertFalse(result);
    }

    @Test
    public void testCall() {
        long bet = 100;
        long result = player.call(bet);
        Assert.assertEquals(bet * 2, result);
    }

    @Test
    public void testRaise() {
        long bet = 100;
        long raiseAmount = 50;
        long result = player.raise(bet, raiseAmount);
        Assert.assertEquals(bet + raiseAmount, result);
    }
}