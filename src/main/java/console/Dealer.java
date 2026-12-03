package console;

public class Dealer extends Deck {
    public int cardCount = 51;

    public Dealer() {
        super();
    }

    public void deal(Player g1, Player g2) {
        for(int i = 0; i < 5; ++i){
            g1.hand.add(cards.get(cardCount));
            --cardCount;
            g2.hand.add(cards.get(cardCount));
            --cardCount;
        }
    }

    public void dealAdditional(Player g) {
        int pom = g.hand.size();
        for(int i = pom; i < 5; ++i) {
            g.hand.add(cards.get(cardCount));
            --cardCount;
        }
    }

    public int determineWinner(Player g1, Player g2) {
        int r1 = g1.calculateScore();
        int r2 = g2.calculateScore();
        if(r1 > r2) return 1;
        else if(r1 < r2) return 2;
        else return 0;
    }

    @Override
    public void newDeal() {
        super.newDeal();
        cardCount = 51;
    }
}