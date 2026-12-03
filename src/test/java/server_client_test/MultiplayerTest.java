package server_client_test;
import console.Player;
import console.Dealer;
import org.junit.Before;
import org.junit.Test;
import server_client.Multiplayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class MultiplayerTest {
    private Player player1;
    private Player player2;
    private Dealer dealer;

    @Before
    public void setUp() {
        player1 = new Player("Ruby",1000);
        player2 = new Player("Danny",1000);
        dealer = new Dealer();
        Multiplayer.player1 = player1;
        Multiplayer.player2 = player2;
        Multiplayer.dealer = dealer;
    }

    @Test
    public void testRefresh() {
        dealer.deal(player1, player2);
        Multiplayer.bet = 1000;
        Multiplayer.refresh(player1, player2, dealer);

        assertNotNull(player1.hand);
        assertEquals(0, player1.hand.size());
        assertNotNull(player2.hand);
        assertEquals(0, player2.hand.size());
        assertEquals(0, Multiplayer.bet);
        dealer.newDeal();
    }
}