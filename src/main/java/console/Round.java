package console;
import java.util.Scanner;

public class Round {
    Scanner scanner;

    public Round(Dealer dealer, Player player1, Player player2, int startingPlayer) {
        scanner = new Scanner(System.in);
        dealer.deal(player1,player2);
        player2.flipAll();
        Game.showCards();
        if(Game.running) {
            if(startingPlayer == 1) {
                new Betting(player1, player2);
                new CardDiscard(player1);
                Game.aiBetting(Game.aiChoice);
                dealer.dealAdditional(player1);
                dealer.dealAdditional(player2);
                player2.flipAll();
                Game.showCards();
                int result = dealer.determineWinner(player1,player2);
                if(result == 1) {
                    System.out.println("You win!");
                    player1.chips += Game.pot;
                }
                else if(result == 2) {
                    System.out.println("Opponent wins!");
                    player2.chips += Game.pot;
                }
                else if(result == 0) {
                    System.out.println("Game ended in a draw. Each player receives half the pot!");
                    player2.chips += Game.pot / 2;
                    player1.chips += Game.pot / 2;
                }
            }
            else {
                Game.aiBetting(Game.aiChoice);
                new CardDiscard(player1);
                new Betting(player1,player2);
                dealer.dealAdditional(player1);
                dealer.dealAdditional(player2);
                player2.flipAll();
                Game.showCards();
                int result = dealer.determineWinner(player1,player2);
                if(result == 1) {
                    System.out.println("You win!");
                    player1.chips += Game.pot;
                }
                else if(result == 2) {
                    System.out.println("Opponent wins!");
                    player2.chips += Game.pot;
                }
                else if(result == 0) {
                    System.out.println("Game ended in a draw. Each player receives half the pot!");
                    player2.chips += Game.pot / 2;
                    player1.chips += Game.pot / 2;
                }
            }
            System.out.println("Game ended!");
        }
    }
}