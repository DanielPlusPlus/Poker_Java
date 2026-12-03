package graphicstest;
import org.junit.jupiter.api.AfterEach;
import server_client.GameSocket;
import graphics.PokerPanel;
import console.Player;
import console.Dealer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sql.*;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PokerPanelTest {
    private PokerPanel pokerPanel;
    private Player g1, g2;
    private Dealer r;

    @BeforeEach
    void setUp() throws UnsupportedAudioFileException, LineUnavailableException, IOException, InterruptedException {
        new CreateDatabaseSchema();
        g1 = new Player("A", 2000);
        g2 = new Player("B", 2000);
        r = new Dealer();
        pokerPanel = new PokerPanel(1);
        pokerPanel.bet = 0;
    }

    @AfterEach
    public void tearDown() throws SQLException {
        new DropDatabaseSchema();
    }

    @Test
    void testRefresh() {
        pokerPanel.refresh(g1, g2, r);
        r.deal(g1, g2);
        g1.clearHand();
        g2.clearHand();
        assertTrue(g1.hand.isEmpty());
        assertTrue(g2.hand.isEmpty());
        r.newDeal();
        assertEquals(51,r.cardCount);
        assertEquals(0,pokerPanel.bet);
    }

    @Test
    void testGameWhenYouStart() {
        pokerPanel.refresh(g1, g2, r);
        r.deal(g1, g2);
        long betAmount = 100;
        pokerPanel.bet += betAmount;
        assertEquals(100, pokerPanel.bet);
        new UpdateChips("A", -pokerPanel.bet);
        g1.chips -= pokerPanel.bet;
        assertEquals(1900, g1.chips);
        pokerPanel.bet *= 3;
        assertEquals(300, pokerPanel.bet);
        pokerPanel.bet *= 2;
        assertEquals(600, pokerPanel.bet);
        new UpdateChips(g1.name, -pokerPanel.bet);
        g1.chips -= pokerPanel.bet;
        assertEquals(1300,g1.chips);
        boolean[] arr = new boolean[]{true,false,false,true,true};
        g1.discardCards(arr);
        r.dealAdditional(g1);
        pokerPanel.bet *= 2;
        assertEquals(1200, pokerPanel.bet);
        int result = r.determineWinner(g1,g2);
        assertTrue(result >= 0 && result < 3);
        if(result == 1) {
            g1.chips += pokerPanel.bet;
            new UpdateChips(g1.name, pokerPanel.bet);
            assertEquals(2500,g1.chips);
        }
        if(result == 0) {
            g1.chips += pokerPanel.bet/2;
            new UpdateChips(g1.name, pokerPanel.bet/2);
            assertEquals(1900,g1.chips);
        }
    }

    @Test
    void testGameWhenOpponentStarts() {
        pokerPanel.refresh(g2, g1, r);
        r.deal(g2, g1);
        long betAmount = g2.chips / 5;
        pokerPanel.bet += betAmount;
        assertEquals(400, pokerPanel.bet);
        new UpdateChips("B",-betAmount*2);
        g2.chips -= betAmount*2;
        assertEquals(1200, g2.chips);
        pokerPanel.bet *= 3;
        assertEquals(1200, pokerPanel.bet);
        pokerPanel.bet *= 2;
        assertEquals(2400, pokerPanel.bet);
        new UpdateChips(g2.name, -pokerPanel.bet);
        g2.chips -= pokerPanel.bet;
        assertTrue(g2.chips < 0);
        int result = r.determineWinner(g1, g2);
        assertTrue(result >= 0 && result < 3);
        if(result == 1){
            g2.chips += pokerPanel.bet;
            new UpdateChips(g2.name, pokerPanel.bet);
            assertEquals(1200, g2.chips);
        }
        if(result == 0){
            g2.chips += pokerPanel.bet / 2;
            new UpdateChips(g2.name,pokerPanel.bet/2);
            assertEquals(0, g2.chips);
        }
    }

    @Test
    void Multiplayer(){
        GameSocket SocketG = new GameSocket();
        GameSocket SocketP = mock(GameSocket.class);

        Player player = new Player("A",2000);
        Player opponent = new Player("B",2000);
        Dealer dealer = new Dealer();

        SocketG.player = player;
        SocketG.opponent = opponent;

        SocketP.player = opponent;
        SocketP.opponent = player;

        pokerPanel.refresh(SocketG.player,SocketG.opponent,dealer);
        SocketG.player.clearHand();
        SocketG.opponent.clearHand();
        assertTrue(SocketG.player.hand.isEmpty());
        assertTrue(SocketG.opponent.hand.isEmpty());
        dealer.newDeal();
        assertEquals(51,dealer.cardCount);
        assertEquals(0,SocketG.bet);
        pokerPanel.refresh(SocketG.player,SocketG.opponent,dealer);
        dealer.deal(SocketG.player,SocketG.opponent);

        assertEquals(SocketG.player, SocketP.opponent);
        assertEquals(SocketG.opponent, SocketP.player);

        assertEquals("A", SocketG.player.name);
        assertEquals("B", SocketP.player.name);

        assertEquals("2000", ""+SocketG.player.chips);
        assertEquals("2000", ""+SocketP.player.chips);

        pokerPanel.refresh(SocketG.player, SocketG.opponent, dealer);
        dealer.deal(SocketG.player, SocketG.opponent);

        SocketP.opponent = SocketG.player;
        SocketP.player = SocketG.opponent;

        long betAmount = 100;
        SocketG.bet += betAmount;
        SocketP.bet += betAmount;
        assertEquals(100,SocketG.bet);
        assertEquals(100,SocketP.bet);

        new UpdateChips("A",-SocketG.bet);
        SocketG.player.chips -= SocketG.bet;

        assertEquals(1900,SocketG.player.chips);

        SocketP.player.chips-=(2*SocketP.bet);
        new UpdateChips("B",-(2*SocketP.bet));

        SocketG.bet *= 3;
        SocketP.bet *= 3;

        assertEquals(1800,SocketP.player.chips);

        assertEquals(300,SocketG.bet);

        new UpdateChips(SocketG.player.name, -SocketG.bet);
        SocketG.player.chips -= SocketG.bet;

        SocketG.bet *= 2;
        SocketP.bet *= 2;

        assertEquals(600,SocketG.bet);
        assertEquals(1600,SocketG.player.chips);

        boolean[] arr = new boolean[]{true,false,false,true,true};
        SocketG.player.discardCards(arr);
        dealer.dealAdditional(SocketG.player);

        new UpdateChips(SocketP.player.name, -SocketP.bet);
        SocketP.player.chips -= SocketP.bet;

        SocketG.bet *= 2;
        SocketP.bet *= 2;

        assertEquals(1200,SocketP.bet);
        assertEquals(1200,SocketP.player.chips);

        assertEquals(SocketG.bet,SocketP.bet);
        assertEquals(1200,SocketG.bet);
        assertEquals(1200,SocketP.bet);

        SocketP.opponent = SocketG.player;
        SocketG.opponent = SocketP.player;

        int result = dealer.determineWinner(SocketG.player, SocketG.opponent);
        int result2 = dealer.determineWinner(SocketP.player, SocketP.opponent);

        if(result > 0) assertNotEquals(result, result2);
        if(result == 0) assertEquals(result, result2);

        assertTrue(result >= 0 && result < 3);
        if(result == 0) {
            SocketG.player.chips += SocketG.bet/2;
            SocketP.player.chips += SocketP.bet/2;
            new UpdateChips(SocketG.player.name,SocketG.bet/2);
            new UpdateChips(SocketP.player.name,SocketP.bet/2);
            assertEquals(2200,SocketG.player.chips);
            assertEquals(1800,SocketP.player.chips);
        }
        if(result == 1) {
            SocketG.player.chips += SocketG.bet;
            new UpdateChips(SocketG.player.name,SocketG.bet);
            assertEquals(2800,SocketG.player.chips);
            assertEquals(1200,SocketP.player.chips);
        }
        if(result == 2) {
            SocketP.player.chips += SocketP.bet;
            new UpdateChips(SocketP.player.name,SocketP.bet);
            assertEquals(2400,SocketP.player.chips);
            assertEquals(1600,SocketG.player.chips);
        }
    }

    @Test
    void testRanking() {
        new LeaderboardService();
        assertNotNull(LeaderboardService.result);
    }
}