package consoletest;
import java.util.ArrayList;

import console.Card;
import console.Hand;
import org.junit.Assert;
import org.junit.Test;

public class HandTest {
    @Test
    public void testGiveCards() {
        Hand hand = new Hand();
        ArrayList<Card> cards = new ArrayList<>();
        cards.add(new Card("h", "A"));
        cards.add(new Card("d", "2"));
        cards.add(new Card("c", "3"));
        cards.add(new Card("s", "4"));
        cards.add(new Card("h", "5"));
        hand.hand = cards;

        boolean[] arr = {true, false, true, false, true};
        hand.discardCards(arr);

        Assert.assertEquals(2, hand.hand.size());
    }

    @Test
    public void testCalculatePoints() {
        Hand hand = new Hand();
        ArrayList<Card> cards = new ArrayList<>();
        cards.add(new Card("h", "10"));
        cards.add(new Card("h", "J"));
        cards.add(new Card("h", "Q"));
        cards.add(new Card("h", "K"));
        cards.add(new Card("h", "A"));
        hand.hand = cards;

        int points = hand.calculateScore();

        Assert.assertEquals(10000000, points);
    }

    @Test
    public void testFlipAll() {
        Hand hand = new Hand();
        ArrayList<Card> cards = new ArrayList<>();
        cards.add(new Card("h", "A"));
        cards.add(new Card("d", "2"));
        cards.add(new Card("c", "3"));
        cards.add(new Card("s", "4"));
        cards.add(new Card("h", "5"));
        hand.hand = cards;

        hand.flipAll();

        String handString = hand.toString();

        Assert.assertEquals("XX XX XX XX XX", handString);
    }

    @Test
    public void testToString() {
        Hand hand = new Hand();
        ArrayList<Card> cards = new ArrayList<>();
        cards.add(new Card("h", "A"));
        cards.add(new Card("d", "2"));
        cards.add(new Card("c", "3"));
        cards.add(new Card("s", "4"));
        cards.add(new Card("h", "5"));
        hand.hand = cards;

        String handString = hand.toString();

        Assert.assertEquals("Ah 2d 3c 4s 5h", handString);
    }
}