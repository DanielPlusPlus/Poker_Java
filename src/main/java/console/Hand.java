package console;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

public class Hand implements Serializable {
    public ArrayList<Card> hand = new ArrayList<>();
    int score = 0;
    final String[][] handRankNames = {
            {"royal flush", "10000000"},
            {"poker", "9000000"},
            {"four of a kind", "8000000"},
            {"full", "7000000"},
            {"suit", "6000000"},
            {"straight", "5000000"},
            {"three of a kind", "4000000"},
            {"two pairs", "3000000"},
            {"pair", "2000000"},
            {"high card", "1000000"}
    };

    public Hand() {}

    public void discardCards(boolean[] arr) {
        ArrayList<Card> cardsToRemove = new ArrayList<>();
        for(int i = 0; i < 5; ++i) {
            if(arr[i]) {
                cardsToRemove.add(hand.get(i));
            }
        }
        hand.removeAll(cardsToRemove);
    }

    public int calculateScore() {
        int[] cardRanks = new int[5];
        String[] cardSuits = new String[5];

        for(int i = 0; i < 5; ++i) {
            if(hand.get(i).rank.equals("J")) cardRanks[i] = 11;
            else if(hand.get(i).rank.equals("Q")) cardRanks[i] = 12;
            else if(hand.get(i).rank.equals("K")) cardRanks[i] = 13;
            else if(hand.get(i).rank.equals("A")) cardRanks[i] = 14;
            else cardRanks[i] = Integer.parseInt(hand.get(i).rank);

            cardSuits[i] = hand.get(i).suit;
        }

        Arrays.sort(cardRanks);

        if((cardSuits[0].equals(cardSuits[1])) && (cardSuits[0].equals(cardSuits[2])) &&
           (cardSuits[0].equals(cardSuits[3])) && (cardSuits[0].equals(cardSuits[4]))) {
            if((cardRanks[0] == 10) && (cardRanks[1] == 11) &&
              (cardRanks[2] == 12) && (cardRanks[3] == 13) &&
              (cardRanks[4] == 14)) {
                score = Integer.parseInt(handRankNames[0][1]);
            }
            else if((cardRanks[4] == (cardRanks[3] + 1)) && (cardRanks[4] == (cardRanks[2] + 2)) &&
                    (cardRanks[4] == (cardRanks[1] + 3)) && (cardRanks[4] == (cardRanks[0] + 4))) {
                score = Integer.parseInt(handRankNames[1][1]);
                score += cardRanks[4];
            } 
            else {
                score = Integer.parseInt(handRankNames[4][1]);
                score += cardRanks[4];
            } 
        }
        else {
            if((cardRanks[1] == cardRanks[0]) && (cardRanks[2] == cardRanks[0]) &&
               (cardRanks[3] == cardRanks[0])) {
                score = Integer.parseInt(handRankNames[2][1]);
                score += cardRanks[3] * 10000;
            } 
            else if((cardRanks[2] == cardRanks[1]) && (cardRanks[3] == cardRanks[1]) &&
                    (cardRanks[4] == cardRanks[1])) {
                score = Integer.parseInt(handRankNames[2][1]);
                score += cardRanks[4] * 10000;
            } 
            else if((cardRanks[1] == cardRanks[0]) && (cardRanks[2] == cardRanks[0]) &&
                    (cardRanks[3] == cardRanks[4])) {
                score = Integer.parseInt(handRankNames[4][1]);
                score += cardRanks[2] * 10000;
            } 
            else if((cardRanks[3] == cardRanks[2]) && (cardRanks[4] == cardRanks[2]) &&
                    (cardRanks[0] == cardRanks[1])) {
                score = Integer.parseInt(handRankNames[4][1]);
                score += cardRanks[4] * 10000;
            } 
            else if((cardRanks[4] == (cardRanks[3] + 1)) && (cardRanks[4] == (cardRanks[2] + 2)) &&
                    (cardRanks[4] == (cardRanks[1] + 3)) && (cardRanks[4] == (cardRanks[0] + 4))) {
                score = Integer.parseInt(handRankNames[5][1]); 
                score += cardRanks[4];
            } 
            else if((cardRanks[1] == cardRanks[0]) && (cardRanks[2] == cardRanks[0])) {
                score = Integer.parseInt(handRankNames[6][1]);
                score += cardRanks[0] * 10000;
            } 
            else if((cardRanks[2] == cardRanks[1]) && (cardRanks[3] == cardRanks[1])) {
                score = Integer.parseInt(handRankNames[6][1]);
                score += cardRanks[1] * 10000;
            } 
            else if((cardRanks[3] == cardRanks[2]) && (cardRanks[4] == cardRanks[2])) {
                score = Integer.parseInt(handRankNames[6][1]);
                score += cardRanks[2] * 10000;
            } 
            else if((cardRanks[0] == cardRanks[1]) && (cardRanks[2] == cardRanks[3])) {
                score = Integer.parseInt(handRankNames[7][1]);
                score += cardRanks[3] * 10000;
                score += cardRanks[0] * 100;
                score += cardRanks[4];
            } 
            else if((cardRanks[0] == cardRanks[1]) && (cardRanks[3] == cardRanks[4])) {
                score = Integer.parseInt(handRankNames[7][1]);
                score += cardRanks[4] * 10000;
                score += cardRanks[0] * 100;
                score += cardRanks[2];
            } 
            else if((cardRanks[1] == cardRanks[2]) && (cardRanks[3] == cardRanks[4])) {
                score = Integer.parseInt(handRankNames[7][1]);
                score += cardRanks[3] * 10000;
                score += cardRanks[1] * 100;
                score += cardRanks[0];
            } 
            else if(cardRanks[0] == cardRanks[1]) {
                score = Integer.parseInt(handRankNames[8][1]);
                score += cardRanks[0] * 10000;
                score += cardRanks[4];
            } 
            else if(cardRanks[1] == cardRanks[2]) {
                score = Integer.parseInt(handRankNames[8][1]);
                score += cardRanks[1] * 10000;
                score += cardRanks[4];
            } 
            else if(cardRanks[2] == cardRanks[3]) {
                score = Integer.parseInt(handRankNames[8][1]);
                score += cardRanks[2] * 10000;
                score += cardRanks[4];
            } 
            else if(cardRanks[3] == cardRanks[4]) {
                score = Integer.parseInt(handRankNames[8][1]);
                score += cardRanks[3] * 10000;
                score += cardRanks[2];
            } 
            else {
                score = Integer.parseInt(handRankNames[9][1]);
                score += cardRanks[4];
            } 
        }
        return score;
    }

    public void flipAll() {
        for(Card k : hand) {
            k.flip();
        }
    }

    public String toString() {
        String res = "";
        res += hand.get(0);
        for(int i = 1; i < hand.size(); ++i)
            res += " " + hand.get(i);
        return res;
    }
}