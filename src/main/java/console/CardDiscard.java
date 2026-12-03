package console;
import java.util.Scanner;

public class CardDiscard {
    Scanner scanner;

    public CardDiscard(Player g) {
        scanner = new Scanner(System.in);
        boolean[] arr = new boolean[5];
        int exchangeCount = 0;
        System.out.println("Do you want to discard cards?(y/n)");
        String answer = scanner.next();
        if(answer.equals("t")) {
            System.out.println("Your cards in order: ");
            for(int i = 0; i < 5; ++i) {
                System.out.println("Do you want to exchange this card: " + g.hand.get(i) + "?(y/n)");
                answer = scanner.next().toLowerCase();
                if(answer.equals("y")) {
                    arr[i] = true;
                    ++exchangeCount;
                }
                if(exchangeCount == 4)
                    break;
            }
            g.discardCards(arr);
        }
        else if(answer.equals("n")) {
            System.out.println("Hand was left unchanged.");
        }
        else {
            System.out.println("Invalid answer");
            Game.running = false;
        }
    }
}