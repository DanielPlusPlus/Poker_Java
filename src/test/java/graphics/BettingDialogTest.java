package graphics;

import console.Card;
import console.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;

class BettingDialogTest {
    private final BettingDialog dialog = new BettingDialog(mock(PokerPanel.class));

    @Test
    void selectsThreeCardsForHighCardHand() {
        Player player = playerWith("2", "4", "6", "8", "10");

        assertArrayEquals(
                new boolean[]{true, true, true, false, false},
                dialog.selectOpponentCards(player)
        );
    }

    @Test
    void selectsTwoCardsForOnePair() {
        Player player = playerWith("2", "2", "4", "8", "10");

        assertArrayEquals(
                new boolean[]{true, true, false, false, false},
                dialog.selectOpponentCards(player)
        );
    }

    @Test
    void keepsCardsForStrongHand() {
        Player player = playerWith("3", "3", "3", "8", "10");

        assertArrayEquals(
                new boolean[]{false, false, false, false, false},
                dialog.selectOpponentCards(player)
        );
    }

    private Player playerWith(String... ranks) {
        Player player = new Player("Opponent", 1000);
        String[] suits = {"c", "d", "h", "s", "c"};
        for(int i = 0; i < ranks.length; ++i) {
            player.hand.add(new Card(suits[i], ranks[i]));
        }
        return player;
    }
}