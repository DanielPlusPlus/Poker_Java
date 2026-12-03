package graphics;

import console.Player;

import javax.swing.JOptionPane;

final class BettingDialog {
    private final PokerPanel panel;

    BettingDialog(PokerPanel panel) {
        this.panel = panel;
    }

    long requestOpeningBet() {
        return panel.drawSetup();
    }

    int chooseAction(String[] options, String title, String message) {
        return JOptionPane.showOptionDialog(panel, message, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);
    }

    long requestRaise(long chips) {
        while(true) {
            String input = JOptionPane.showInputDialog(panel, "Enter raise amount (min " + (long) 1 + "):");
            if(input == null) {
                return 0; 
            }

            try {
                long amount = Long.parseLong(input.trim());
                if(amount >= (long) 1 && amount <= chips) {
                    return amount;
                }
            } catch(NumberFormatException ignored) {}

            JOptionPane.showMessageDialog(
                    panel,
                    "Invalid raise amount. Must be between " + (long) 1 + " and " + chips + ".",
                    "Invalid amount",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    boolean[] selectOpponentCards(Player opponent) {
        boolean[] discarded = new boolean[opponent.hand.size()];
        int score = opponent.calculateScore();
        
        int toDiscard = 0;
        if(score < 2000000) {
            
            toDiscard = Math.min(3, opponent.hand.size());
        }
        else if(score < 3000000) {
            
            toDiscard = Math.min(2, opponent.hand.size() - 2);
        }
        for(int i = 0; i < toDiscard; ++i) {
            discarded[i] = true;
        }
        return discarded;
    }

    boolean[] selectCards(Player player) {
        boolean[] discarded = new boolean[player.hand.size()];
        int count = 0;
        for(int i = 0; i < player.hand.size() && count < 4; ++i) {
            int choice = JOptionPane.showOptionDialog(panel,
                    "Exchange card " + player.hand.get(i) + "?",
                    "Card exchange", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, panel.yesNoOptions, panel.yesNoOptions[0]);
            discarded[i] = choice == 0;
            if(discarded[i]) {
                count++;
            }
        }
        return discarded;
    }
}