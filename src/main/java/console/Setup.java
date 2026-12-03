package console;
import java.util.Random;
import java.util.Scanner;

public class Setup {
    Scanner scanner;
    Random random = new Random();

    public Setup(Player g1, Player g2, int startingPlayer) {
        scanner = new Scanner(System.in);
        long amount;
        if(startingPlayer == 1) {
            System.out.println("You start! \nYour chips: " + g1.chips);
            System.out.println("Enter bet into the pot: ");
            amount = scanner.nextLong();
            if(amount > g1.chips || amount < 0) {
                System.out.println("Invalid amount. A value will be selected automatically.");
                amount = g1.chips / 2;
                Game.pot += amount;
                g1.chips -= amount;
                System.out.println("Pot is: " + Game.pot);
            }
            else{
                Game.pot += amount;
                g1.chips -= amount;
                System.out.println("Bet added to the pot! Pot is: " + Game.pot);
            }
            System.out.println("Opponent doubles the bet!");
            amount *= 2;
            Game.pot += amount;
            g2.chips -= amount;
            System.out.println("Pot is: " + Game.pot);
        }
        else {
            System.out.println("Opponent starts!");
            amount = random.nextLong(g1.chips / 6) + 1;
            Game.pot += amount;
            g2.chips -= amount;
            System.out.println("Pot is: " + Game.pot);
            System.out.println("Do you double the bet?(y/n)");
            String choice = scanner.next().toLowerCase();
            switch(choice) {
                case "y" :
                    amount *= 2;
                    Game.pot += amount;
                    g1.chips -= amount;
                    System.out.println("Pot is: "+Game.pot);
                    break;
                case "n":
                    System.out.println("Leaving the game.");
                    Game.running = false;
                    break;
                default:
                    System.out.println("Invalid answer! Leaving the game automatically.");
                    Game.running = false;
            }
        }
    }
}