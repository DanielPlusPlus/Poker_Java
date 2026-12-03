package consoletest;
import console.Card;
import org.junit.Test;
import org.junit.Assert;

public class CardTest {
    @Test
    public void testsetSuit() {
        Card card = new Card("h", "A");
        card.setSuit("c");
        Assert.assertEquals("c", card.suit);
    }

    @Test
    public void testsetRank() {
        Card card = new Card("h", "A");
        card.setRank("A");
        Assert.assertEquals("A", card.rank);
    }

    @Test
    public void testVisibleCard() {
        Card card = new Card("h", "A");
        String result = card.toString();
        Assert.assertEquals("Ah", result);
    }

    @Test
    public void testHiddenCard() {
        Card card = new Card("h", "A");
        card.flip();
        String result = card.toString();
        Assert.assertEquals("XX", result);
    }

    @Test
    public void test2xFlipCard() {
        Card card = new Card("h", "A");
        card.flip();
        Assert.assertFalse(card.visible);
        card.flip();
        Assert.assertTrue(card.visible);
    }
}