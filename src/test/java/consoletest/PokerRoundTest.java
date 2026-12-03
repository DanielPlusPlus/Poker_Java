package consoletest;

import console.Card;
import console.Dealer;
import console.Player;
import console.PokerRound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

class PokerRoundTest {
    @Test
    void resetClearsBothHandsAndPotAndRestoresTheDeck() {
        Player human = new Player("Human", 1000);
        Player opponent = new Player("Opponent", 1000);
        Dealer dealer = new Dealer();
        PokerRound round = new PokerRound(human, opponent, dealer);
        round.dealInitialHands();
        round.setPot(150);

        round.reset();

        assertEquals(0, round.pot());
        assertEquals(0, human.hand.size());
        assertEquals(0, opponent.hand.size());
        assertEquals(51, dealer.cardCount);
    }

    @Test
    void determineWinnerDelegatesToDealer() {
        Player human = new Player("Human", 1000);
        Player opponent = new Player("Opponent", 1000);
        Dealer dealer = new Dealer();
        PokerRound round = new PokerRound(human, opponent, dealer);
        addHand(human, "c", "10", "J", "Q", "K", "A");
        addHand(opponent, "d", "2", "4", "6", "8", "10");

        assertEquals(1, round.determineWinner());
    }

    @Test
    void resetCanReplacePlayersAndDealer() {
        PokerRound round = new PokerRound(
                new Player("First", 1000),
                new Player("Other", 1000),
                new Dealer()
        );
        Player human = new Player("New human", 2000);
        Player opponent = new Player("New opponent", 2000);
        Dealer dealer = new Dealer();

        round.setPot(50);
        round.reset(human, opponent, dealer);

        assertSame(human, round.human());
        assertSame(opponent, round.opponent());
        assertSame(dealer, round.dealer());
        assertEquals(0, round.pot());
    }

    @Test
    void rejectsNegativePot() {
        PokerRound round = new PokerRound(
                new Player("Human", 1000),
                new Player("Opponent", 1000),
                new Dealer()
        );

        assertThrows(IllegalArgumentException.class, () -> round.setPot(-1));
        assertEquals(0, round.pot());
    }

    private static void addHand(Player player, String suit, String... ranks) {
        for(String rank : ranks) {
            player.hand.add(new Card(suit, rank));
        }
    }
}