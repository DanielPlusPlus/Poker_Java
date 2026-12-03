package consoletest;
import console.Player;
import console.Card;
import console.Dealer;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DealerTest {
    private Dealer dealer;
    private Player g1;
    private Player g2;

    @Before
    public void setUp() {
        dealer = new Dealer();
        g1 = new Player("Ruby",1000);
        g2 = new Player("Luke", 2000);
    }

    @Test
    public void testDeal() {
        dealer.deal(g1, g2);

        assertEquals(5, g1.hand.size());
        assertEquals(5, g2.hand.size());
    }

    @Test
    public void testDealAdditional() {
        g1.hand.add(new Card("c", "A"));
        g1.hand.add(new Card("c", "K"));

        dealer.dealAdditional(g1);

        assertEquals(5, g1.hand.size());
    }

    @Test
    public void testWhoWinsG1() {
        g1.hand.add(new Card("h", "A"));
        g1.hand.add(new Card("h", "2"));
        g1.hand.add(new Card("h", "3"));
        g1.hand.add(new Card("h", "4"));
        g1.hand.add(new Card("h", "5"));

        g2.hand.add(new Card("h", "A"));
        g2.hand.add(new Card("d", "2"));
        g2.hand.add(new Card("c", "3"));
        g2.hand.add(new Card("s", "4"));
        g2.hand.add(new Card("h", "5"));

        int result = dealer.determineWinner(g1, g2);

        assertEquals(1, result);
    }

    @Test
    public void testWhoWinsG2() {
        g1.hand.add(new Card("h", "A"));
        g1.hand.add(new Card("d", "2"));
        g1.hand.add(new Card("c", "3"));
        g1.hand.add(new Card("s", "4"));
        g1.hand.add(new Card("h", "5"));

        g2.hand.add(new Card("h", "A"));
        g2.hand.add(new Card("h", "2"));
        g2.hand.add(new Card("h", "3"));
        g2.hand.add(new Card("h", "4"));
        g2.hand.add(new Card("h", "5"));

        int result = dealer.determineWinner(g1, g2);

        assertEquals(2, result);
    }

    @Test
    public void testTie() {
        g1.hand.add(new Card("h", "A"));
        g1.hand.add(new Card("d", "2"));
        g1.hand.add(new Card("c", "3"));
        g1.hand.add(new Card("s", "4"));
        g1.hand.add(new Card("h", "5"));

        g2.hand.add(new Card("h", "A"));
        g2.hand.add(new Card("d", "2"));
        g2.hand.add(new Card("c", "3"));
        g2.hand.add(new Card("s", "4"));
        g2.hand.add(new Card("h", "5"));

        int result = dealer.determineWinner(g1, g2);

        assertEquals(0, result);
    }
}