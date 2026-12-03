package server_client;
import console.Player;
import console.Dealer;

public class Multiplayer {
    public static Player player1, player2;
    public static int playerCount = 0;
    private static int completedPlayers = 0;
    public static long bet = 0;
    public static Dealer dealer;
    public static int choice1 = 0, choice2 = 0, result = 0;

    public static void refresh(Player g1, Player g2, Dealer r) {
        g1.clearHand();
        g2.clearHand();
        bet = 0;
        dealer = r;
        r.newDeal();
    }

    public static synchronized void resetState() {
        player1 = null;
        player2 = null;
        dealer = null;
        playerCount = 0;
        completedPlayers = 0;
        bet = 0;
        choice1 = 0;
        choice2 = 0;
        result = 0;
    }

    public static synchronized void markPlayerComplete() {
        completedPlayers++;
        if(completedPlayers >= 2) {
            resetState();
        }
    }
}