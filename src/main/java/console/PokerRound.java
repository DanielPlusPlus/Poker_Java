package console;

import java.util.Objects;

public final class PokerRound {
    private Player human;
    private Player opponent;
    private Dealer dealer;
    private long pot;

    public PokerRound(Player human, Player opponent, Dealer dealer) {
        this.human = Objects.requireNonNull(human);
        this.opponent = Objects.requireNonNull(opponent);
        this.dealer = Objects.requireNonNull(dealer);
    }

    public void reset() {
        human.clearHand();
        opponent.clearHand();
        pot = 0;
        dealer.newDeal();
    }

    public void reset(Player human, Player opponent, Dealer dealer) {
        this.human = Objects.requireNonNull(human);
        this.opponent = Objects.requireNonNull(opponent);
        this.dealer = Objects.requireNonNull(dealer);
        reset();
    }

    public void dealInitialHands() {
        dealer.deal(human, opponent);
    }

    public int determineWinner() {
        return dealer.determineWinner(human, opponent);
    }

    public Player human() {
        return human;
    }

    public Player opponent() {
        return opponent;
    }

    public Dealer dealer() {
        return dealer;
    }

    public long pot() {
        return pot;
    }

    public void setPot(long pot) {
        if(pot < 0) {
            throw new IllegalArgumentException("Pot cannot be negative");
        }
        this.pot = pot;
    }
}