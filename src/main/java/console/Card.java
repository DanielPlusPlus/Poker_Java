package console;
import java.io.Serializable;

public class Card implements Serializable {
    public String suit;
    public String rank;
    public boolean visible = true;

    public Card(String suit, String rank) {
        setSuit(suit);
        setRank(rank);
    }

    public void setSuit(String suit) {
        this.suit = suit;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public void flip() {
        this.visible = !this.visible;
    }

    @Override
    public String toString() {
        String res;
        if(this.visible) {
            res = this.rank+this.suit;
        }
        else {
            res = "XX";
        }
        return res;
    }
}