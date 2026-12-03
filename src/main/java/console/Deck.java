package console;
import java.util.ArrayList;
import java.util.Collections;

public class Deck{
    final String[] suits = {"h", "d", "c", "s"};
    final String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    public ArrayList<Card> cards = new ArrayList<>();

    public Deck() {
        initDeck();
        shuffleDeck();
    }

    public void newDeal() {
        cards.clear();
        initDeck();
        shuffleDeck();
    }

    void initDeck() {
        for(int i = 0; i < 4; ++i) {
            for(int j = 0; j < 13; ++j) {
                cards.add(new Card(suits[i], ranks[j]));
            }
        }
    }

    public void shuffleDeck() {
        Collections.shuffle(cards);
    }

    @Override
    public String toString() {
        String res;
        res = "" + cards.get(0);
        for(int i = 1; i < 52; ++i)
            res = res + " "+ cards.get(i);
        return res;
    }
}