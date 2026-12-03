package consoletest;
import java.util.HashSet;
import java.util.Set;

import console.Card;
import console.Deck;
import org.junit.Test;
import org.junit.Assert;

public class DeckTest {
    @Test
    public void testNewDeal() {
        Deck cards = new Deck();
        cards.newDeal();
        Assert.assertEquals(52, cards.cards.size());
    }

    @Test
    public void testInitDeck() {
        Deck cards = new Deck();
        Assert.assertEquals(52, cards.cards.size());
        Set<String> uniqueCards = new HashSet<>();
        for(Card card : cards.cards) {
            String cardString = card.toString();
            uniqueCards.add(cardString);
        }
        Assert.assertEquals(52, uniqueCards.size());
    }

    @Test
    public void testShuffleDeck() {
        Deck cards1 = new Deck();
        Deck cards2 = new Deck();
        Assert.assertNotEquals(cards1.toString(), cards2.toString());

        cards1.shuffleDeck();
        cards2.shuffleDeck();

        Assert.assertNotEquals(cards1.toString(), cards2.toString());
    }
}