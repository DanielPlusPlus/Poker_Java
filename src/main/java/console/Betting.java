package console;
import java.util.Scanner;

public class Betting {
    Scanner scanner;
    public int ch;

    public Betting(Player g, Player g2) {
        scanner = new Scanner(System.in);
        ch = 1;

        System.out.println("Betting for player: " + g.name + "! \nChoose an action: ");
        System.out.println("1 - fold");
        System.out.println("2 - call");
        System.out.println("3 - raise");
        int choice = scanner.nextInt();
        switch(choice) {
            case 1:
                foldBetting(g);
                break;
            case 2:
                callBetting(g2);
                break;
            case 3:
                raiseBetting(g);
                break;
        }
    }

    public void foldBetting(Player g) {
        Game.running = g.fold();
    }

    public void raiseBetting(Player g) {
        long currentBet = Game.pot / 3;
        currentBet *= 2;
        System.out.print("Enter a bet greater than " + currentBet + " :");
        long raiseAmount = scanner.nextLong();
        System.out.println();
        g.chips -= raiseAmount;
        if(raiseAmount < currentBet) {
            System.out.println("The bet is too small. Automatic loss.");
            Game.running = g.fold();
        }
        else {
            Game.pot = g.raise(Game.pot, raiseAmount);
            System.out.println("Pot is: " + Game.pot);
        }
    }

    public void callBetting(Player g) {
        System.out.println("The opponent must double the bet to raise.");
        System.out.println("Current pot: "+Game.pot);
        if(ch == 0) {
            System.out.println("Opponent raises!");
            Game.pot = g.call(Game.pot);
            g.chips -= Game.pot;
        }
        else {
            System.out.println("Opponent folds!");
            Game.running = g.fold();
        }
    }
}