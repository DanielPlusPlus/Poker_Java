package graphics;

import sql.UpdateChips;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

final class SinglePlayerRoundCoordinator {
    private static final Logger LOGGER = Logger.getLogger(SinglePlayerRoundCoordinator.class.getName());
    private final PokerPanel panel;
    private final BettingDialog bettingDialog;
    private final Random random = new Random();
    private long playerCurrentBet = 0;
    private long opponentCurrentBet = 0;

    SinglePlayerRoundCoordinator(PokerPanel panel, BettingDialog bettingDialog) {
        this.panel = panel;
        this.bettingDialog = bettingDialog;
    }

    void play() {
        resetRound();
        try {
            Thread.sleep(400);
        } catch(InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "Single-player round was interrupted.", exception);
            return;
        }

        boolean playerTurn = random.nextBoolean();
        boolean firstRoundPlayerStarts = playerTurn;

        if(playerTurn) {
            JOptionPane.showMessageDialog(panel, "You start the first betting round!");
            long opening = bettingDialog.requestOpeningBet();
            placePlayerBet(opening);
            playerTurn = false; 
        }
        else {
            long opening = randomAmount(Math.min(panel.player1.chips / 6, panel.player2.chips / 6));
            if (opening <= 0) opening = 10;
            placeOpponentBet(opening);
            JOptionPane.showMessageDialog(panel, "Opponent starts with bet: " + opening);
            playerTurn = true; 
        }

        
        boolean roundContinued = runCallRaiseFoldLoop(playerTurn);
        if(!roundContinued) {
            settleRound();
            return;
        }

        JOptionPane.showMessageDialog(panel, "Bets are equal (" + playerCurrentBet + " each). Time for card exchange!");
        if(firstRoundPlayerStarts) {
            exchangePlayerCards();
            exchangeOpponentCards();
        }
        else {
            exchangeOpponentCards();
            exchangePlayerCards();
        }

        roundContinued = runRoundTwoBetting(firstRoundPlayerStarts);
        if(!roundContinued) {
            settleRound();
            return;
        }

        settleRound();
    }

    private void refreshUI() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                panel.paintImmediately(0, 0, panel.getWidth(), panel.getHeight());
            });
        } catch(InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "Refreshing the single-player view was interrupted.", exception);
        } catch(InvocationTargetException exception) {
            LOGGER.log(Level.SEVERE, "Could not refresh the single-player view.", exception);
            panel.repaint();
        }
    }

    void resetRound() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                panel.refreshed = true;
                panel.running = true;
                panel.isRunning = true;
                panel.enabled = true;
                panel.enabled2 = false;
                panel.bet = 0;
                playerCurrentBet = 0;
                opponentCurrentBet = 0;
                panel.player2.chips = panel.player1.chips;
                panel.round.reset();
                panel.round.dealInitialHands();
                panel.paintImmediately(0, 0, panel.getWidth(), panel.getHeight());
            });
        } catch(InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "Resetting the single-player round was interrupted.", exception);
        } catch(InvocationTargetException exception) {
            LOGGER.log(Level.SEVERE, "Could not reset the single-player round.", exception);
            panel.repaint();
        }
    }

    private boolean runCallRaiseFoldLoop(boolean isPlayerTurn) {
        String[] callRaiseFoldOptions = new String[]{"Call", "Raise", "Fold"};

        while(panel.running) {
            if(playerCurrentBet == opponentCurrentBet && playerCurrentBet > 0) {
                return true;
            }

            if(isPlayerTurn) {
                long difference = opponentCurrentBet - playerCurrentBet;
                String msg = "Opponent's bet: " + opponentCurrentBet + "\nYour current bet: " + playerCurrentBet +
                        "\nCost to call: " + difference + "\nYour chips: " + panel.player1.chips;
                int choice = bettingDialog.chooseAction(callRaiseFoldOptions, "Betting", msg);

                if(choice == 0) {
                    long toCall = Math.min(difference, panel.player1.chips);
                    placePlayerBet(toCall);
                    JOptionPane.showMessageDialog(panel, "You called " + toCall + ".");
                    return true;
                }
                else if(choice == 1) {
                    long toCall = Math.min(difference, panel.player1.chips);
                    placePlayerBet(toCall); 
                    long maxExtraRaise = panel.player1.chips;
                    if(maxExtraRaise <= 0) {
                        JOptionPane.showMessageDialog(panel, "You don't have enough chips to raise further. Only called.");
                        return true;
                    }
                    long extraRaise = bettingDialog.requestRaise(maxExtraRaise);
                    if(extraRaise > 0) {
                        placePlayerBet(extraRaise);
                        JOptionPane.showMessageDialog(panel, "You raised by " + extraRaise + ". Total bet: " + playerCurrentBet);
                        isPlayerTurn = false; 
                    }
                    else {
                        JOptionPane.showMessageDialog(panel, "Raise cancelled. Called instead.");
                        return true;
                    }
                }
                else {
                    JOptionPane.showMessageDialog(panel, "You folded! Opponent wins.");
                    panel.running = false;
                    return false;
                }
            }
            else {
                long difference = playerCurrentBet - opponentCurrentBet;
                
                int decision = decideAiAction(difference);
                if(decision == 0) {
                    long toCall = Math.min(difference, panel.player2.chips);
                    placeOpponentBet(toCall);
                    JOptionPane.showMessageDialog(panel, "Opponent calls " + toCall + ".");
                    return true;
                }
                else if(decision == 1) {
                    long toCall = Math.min(difference, panel.player2.chips);
                    placeOpponentBet(toCall);
                    long maxExtra = Math.min(panel.player2.chips, panel.player1.chips);
                    long extraRaise = maxExtra > 5 ? randomAmount(Math.max(1, maxExtra / 4)) : 0;
                    if(extraRaise > 0) {
                        placeOpponentBet(extraRaise);
                        JOptionPane.showMessageDialog(panel, "Opponent raises by " + extraRaise + "! Total bet: " + opponentCurrentBet);
                        isPlayerTurn = true; 
                    }
                    else {
                        JOptionPane.showMessageDialog(panel, "Opponent calls " + toCall + ".");
                        return true;
                    }
                }
                else {
                    JOptionPane.showMessageDialog(panel, "Opponent folds! You win.");
                    panel.playerWon = true;
                    panel.running = false;
                    return false;
                }
            }
        }
        return false;
    }

    private boolean runRoundTwoBetting(boolean playerStarts) {
        String[] checkRaiseFold = new String[]{"Check", "Raise", "Fold"};

        if(playerStarts) {
            int choice = bettingDialog.chooseAction(checkRaiseFold, "Round 2: Your action",
                    "Choose action for round 2:\nYour chips: " + panel.player1.chips);
            if(choice == 0) {
                JOptionPane.showMessageDialog(panel, "You checked.");
            }
            else if(choice == 1) {
                long raiseAmt = bettingDialog.requestRaise(panel.player1.chips);
                if(raiseAmt > 0) {
                    placePlayerBet(raiseAmt);
                    JOptionPane.showMessageDialog(panel, "You raised by " + raiseAmt + ".");
                    
                    return runCallRaiseFoldLoop(false);
                }
                else {
                    JOptionPane.showMessageDialog(panel, "Raise cancelled. Checked instead.");
                }
            }
            else {
                JOptionPane.showMessageDialog(panel, "You folded! Opponent wins.");
                panel.running = false;
                return false;
            }
        }
        else {
            int aiChoice = decideAiCheckOrRaise();
            if(aiChoice == 0) {
                JOptionPane.showMessageDialog(panel, "Opponent checked.");
            }
            else if(aiChoice == 1) {
                long raiseAmt = randomAmount(Math.min(panel.player2.chips / 5, panel.player1.chips / 5));
                if(raiseAmt <= 0) raiseAmt = 10;
                placeOpponentBet(raiseAmt);
                JOptionPane.showMessageDialog(panel, "Opponent raised by " + raiseAmt + "!");
                
                return runCallRaiseFoldLoop(true);
            }
            else {
                JOptionPane.showMessageDialog(panel, "Opponent folds! You win.");
                panel.playerWon = true;
                panel.running = false;
                return false;
            }
        }

        boolean secondIsPlayer = !playerStarts;
        if(secondIsPlayer) {
            int choice = bettingDialog.chooseAction(checkRaiseFold, "Round 2: Opponent checked",
                    "Opponent checked. Choose your action:\nYour chips: " + panel.player1.chips);
            if(choice == 0) {
                JOptionPane.showMessageDialog(panel, "You checked. Both checked, proceeding to showdown!");
                return true;
            }
            else if(choice == 1) {
                long raiseAmt = bettingDialog.requestRaise(panel.player1.chips);
                if(raiseAmt > 0) {
                    placePlayerBet(raiseAmt);
                    JOptionPane.showMessageDialog(panel, "You raised by " + raiseAmt + ".");
                    return runCallRaiseFoldLoop(false);
                }
                else {
                    JOptionPane.showMessageDialog(panel, "Raise cancelled. Checked instead. Proceeding to showdown!");
                    return true;
                }
            }
            else {
                JOptionPane.showMessageDialog(panel, "You folded! Opponent wins.");
                panel.running = false;
                return false;
            }
        }
        else {
            int aiChoice = decideAiCheckOrRaise();
            if(aiChoice == 0) {
                JOptionPane.showMessageDialog(panel, "Opponent also checked. Proceeding to showdown!");
                return true;
            }
            else if(aiChoice == 1) {
                long raiseAmt = randomAmount(Math.min(panel.player2.chips / 5, panel.player1.chips / 5));
                if(raiseAmt <= 0) raiseAmt = 10;
                placeOpponentBet(raiseAmt);
                JOptionPane.showMessageDialog(panel, "Opponent raised by " + raiseAmt + "!");
                return runCallRaiseFoldLoop(true);
            }
            else {
                JOptionPane.showMessageDialog(panel, "Opponent folds! You win.");
                panel.playerWon = true;
                panel.running = false;
                return false;
            }
        }

    }

    private int decideAiAction(long difference) {
        int score = panel.player2.calculateScore();
        
        if(score >= 3000000) {
            return random.nextInt(10) < 5 ? 1 : 0; 
        }
        else if(score >= 2000000) {
            return random.nextInt(10) < 2 ? 1 : 0; 
        }
        else {
            if(difference > panel.player2.chips / 3) {
                return random.nextInt(10) < 6 ? 2 : 0; 
            }
            return random.nextInt(10) < 8 ? 0 : 1; 
        }
    }

    private int decideAiCheckOrRaise() {
        int score = panel.player2.calculateScore();
        if(score >= 3000000) {
            return random.nextInt(10) < 6 ? 1 : 0; 
        }
        else if(score >= 2000000) {
            return random.nextInt(10) < 3 ? 1 : 0; 
        }
        else {
            return random.nextInt(10) < 8 ? 0 : 1; 
        }
    }

    private void exchangePlayerCards() {
        JOptionPane.showMessageDialog(panel, "Your turn to exchange cards.");
        boolean[] discarded = bettingDialog.selectCards(panel.player1);
        panel.player1.discardCards(discarded);
        panel.dealer.dealAdditional(panel.player1);
        refreshUI();
    }

    private void exchangeOpponentCards() {
        boolean[] discarded = bettingDialog.selectOpponentCards(panel.player2);
        int count = 0;
        for(boolean b : discarded) {
            if (b) ++count;
        }
        panel.player2.discardCards(discarded);
        panel.dealer.dealAdditional(panel.player2);
        JOptionPane.showMessageDialog(panel, "Opponent exchanged " + count + " cards.");
        refreshUI();
    }

    private void settleRound() {
        panel.enabled = false;
        panel.enabled2 = true; 
        refreshUI();
        boolean won = false;

        if(panel.running) {
            int result = panel.round.determineWinner();

            String outcomeMsg;
            if(result == 1) {
                panel.playerWon = true;
                won = true;
                panel.player1.chips += panel.bet;
                new UpdateChips(panel.player1.name, panel.bet);
                outcomeMsg = "SHOWDOWN!\nYou win " + panel.bet + " chips!";
            }
            else if(result == 2) {
                panel.playerWon = false;
                outcomeMsg = "SHOWDOWN!\nOpponent wins the pot of " + panel.bet + " chips.";
            }
            else {
                panel.playerWon = false;
                panel.player1.chips += panel.bet / 2;
                new UpdateChips(panel.player1.name, panel.bet / 2);
                outcomeMsg = "SHOWDOWN!\nDraw! Each player gets " + (panel.bet / 2) + " chips.";
            }
            JOptionPane.showMessageDialog(panel, outcomeMsg);
        }
        else {
            if(panel.playerWon) {
                won = true;
                panel.player1.chips += panel.bet;
                new UpdateChips(panel.player1.name, panel.bet);
                JOptionPane.showMessageDialog(panel, "Opponent folded! You collect the pot of " + panel.bet + " chips.");
            }
            else {
                JOptionPane.showMessageDialog(panel, "You folded. Opponent collects the pot of " + panel.bet + " chips.");
            }
        }
        refreshUI();
        panel.finishRound(won);
    }

    private void placePlayerBet(long amount) {
        amount = Math.min(amount, panel.player1.chips);
        panel.player1.chips -= amount;
        panel.bet += amount;
        playerCurrentBet += amount;
        new UpdateChips(panel.player1.name, -amount);
        refreshUI();
    }

    private void placeOpponentBet(long amount) {
        amount = Math.min(amount, panel.player2.chips);
        panel.player2.chips -= amount;
        panel.bet += amount;
        opponentCurrentBet += amount;
        refreshUI();
    }

    private long randomAmount(long limit) {
        return limit > 1 ? random.nextLong(limit) + 1 : Math.max(1, limit);
    }
}