package console;
import java.io.Serializable;

public class Player extends Hand implements Serializable {
    public long chips;
    public String name;

    public Player(String name, long chips) {
        this.name = name;
        this.chips = chips;
    }

    public void clearHand() {
        hand.clear();
    }

    public boolean fold() {
        hand.clear();
        return false;
    }

    public long call(long bet) {
        bet *= 2;
        return bet;
    }

    public long raise(long bet, long raiseAmount) {
        bet += raiseAmount;
        return bet;
    }
}