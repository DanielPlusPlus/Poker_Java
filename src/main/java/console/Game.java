package console;
import java.util.Random;
import java.util.Scanner;

public class Game {
    boolean playing = true;
    Dealer dealer;
    public static Player player1;
    public static Player player2;
    public static boolean running = true;
    int startingPlayer;
    static Random random;
    static Scanner scanner;
    public static long pot = 0;
    static int aiChoice;

    public Game() {
        random = new Random();
        startingPlayer = random.nextInt(3) + 1;
        dealer = new Dealer();
        scanner = new Scanner(System.in);
        System.out.println("Enter your name player! \nNick: ");
        String name = scanner.nextLine();
        player1 = new Player(name, 1000);
        player2 = new Player("AI",10000);
        aiChoice = random.nextInt(3) + 1;
        while(playing) {
            new Setup(player1, player2, startingPlayer);
            new Round(dealer, player1, player2, startingPlayer);
            System.out.println("Do you want to play again?(y/n)");
            String res = scanner.next().toLowerCase();
            if(res.equals("n")) {
                playing = false;
            }
            player1.clearHand();
            player2.clearHand();
            pot = 0;
            startingPlayer = random.nextInt(2);
        }
    }

    public static void showCards() {
        System.out.println("Opponent cards: " + player2);
        System.out.println("Player cards " + player1.name + ": " + player1);
    }

    public static void aiBetting(int w) {
        if(w == 1) {
            System.out.println("Opponent folds! You win!");
            running = player2.fold();
        }
        else if(w == 2) {
            System.out.println("Opponent calls! Place a bet: ");
            int plus = scanner.nextInt();
            pot += plus;
            System.out.println("Pot is: " + pot);
        }
        else {
            System.out.println("Opponent raises! ");
            long bet = random.nextLong(100);
            pot += bet;
            System.out.println("Pot is: " + pot);
        }
    }

    public static void main(String[] args) {
        new Game();
    }
}