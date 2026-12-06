package graphics;

import console.Player;
import sql.ChipsService;
import sql.UpdateChips;
import sql.UsernameService;

import javax.swing.JOptionPane;
import java.io.IOException;

final class MultiplayerRoundCoordinator {
    private final PokerPanel panel;
    private final BettingDialog bettingDialog;
    private boolean completedNormally;

    MultiplayerRoundCoordinator(PokerPanel panel, BettingDialog bettingDialog) {
        this.panel = panel;
        this.bettingDialog = bettingDialog;
    }

    void connect() throws IOException, ClassNotFoundException {
        completedNormally = false;
        panel.gameSocket.bet = 0;
        panel.gameSocket.start();
        panel.playerNumber = (String) panel.gameSocket.objectInputStream.readObject();
        if(panel.playerNumber == null) {
            throw new IOException("The multiplayer server closed the connection.");
        }

        panel.gameSocket.player = new Player(UsernameService.name, ChipsService.chips);
        panel.gameSocket.objectOutputStream.writeObject(panel.gameSocket.player);
        panel.gameSocket.objectOutputStream.flush();

        panel.gameSocket.opponent = (Player) panel.gameSocket.objectInputStream.readObject();
        panel.gameSocket.player = (Player) panel.gameSocket.objectInputStream.readObject();
        panel.repaint();
    }

    void play() throws IOException, ClassNotFoundException {
        resetView();
        if("1".equals(panel.playerNumber)) {
            playOpeningPlayer();
        }
        else {
            playRespondingPlayer();
        }
        finishSession();
    }

    boolean completedNormally() {
        return completedNormally;
    }

    private void playOpeningPlayer() throws IOException, ClassNotFoundException {
        if(!"OPEN".equals(readCommand())) {
            throw new IOException("Invalid opening-bet state.");
        }

        long opening = bettingDialog.requestOpeningBet();
        if(opening <= 0) {
            sendCommand("FOLD");
            settleFold(2);
            return;
        }

        chargePlayer(opening);
        panel.gameSocket.bet = opening;
        sendCommand("OPEN " + opening);

        waitForFirstBetting(true, opening);
        if(!panel.running) return;
        exchangeCards();
        waitForRoundTwo(true);
        if(!panel.running) return;
        settleShowdown();
    }

    private void playRespondingPlayer() throws IOException, ClassNotFoundException {
        if(!"WAIT".equals(readCommand())) {
            throw new IOException("Invalid multiplayer state.");
        }
        waitForFirstBetting(false, 0);
        if(!panel.running) return;
        exchangeCards();
        waitForRoundTwo(false);
        if(!panel.running) return;
        settleShowdown();
    }

    private void waitForFirstBetting(boolean isOpeningPlayer, long opening)
            throws IOException, ClassNotFoundException {
        String[] options = {"Call", "Raise", "Fold"};

        while(panel.running) {
            String command = readCommand();
            if("EXCHANGE".equals(command)) return;
            if(command.startsWith("FOLD_RESULT ")) {
                settleFold(Integer.parseInt(command.substring(12)));
                return;
            }
            if(command.startsWith("RESULT ")) {
                settleFold(Integer.parseInt(command.substring(7)));
                return;
            }
            if(!command.startsWith("TURN_CRF ")) continue;

            String[] parts = command.split(" ");
            long callCost = parts.length >= 2 ? Long.parseLong(parts[1]) : opening;
            long pot = parts.length >= 3 ? Long.parseLong(parts[2]) : panel.gameSocket.bet;
            if(!isOpeningPlayer && opening <= 0) {
                opening = callCost;
            }

            String message = "Call cost: " + callCost
                    + "\nPot: " + pot
                    + "\nYour chips: " + panel.gameSocket.player.chips;
            int choice = bettingDialog.chooseAction(options, "Betting", message);

            if(choice == 0) {
                chargePlayer(callCost);
                panel.gameSocket.bet = pot;
                sendCommand("CALL");
                return;
            }
            if(choice == 1) {
                chargePlayer(callCost);
                long raise = bettingDialog.requestRaise(panel.gameSocket.player.chips);
                if(raise <= 0) {
                    sendCommand("CALL");
                    return;
                }
                chargePlayer(raise);
                panel.gameSocket.bet = pot + raise;
                sendCommand("RAISE " + raise);
            }
            else {
                sendCommand("FOLD");
                settleFold(isOpeningPlayer ? 2 : 1);
                return;
            }
        }
    }

    private void exchangeCards() throws IOException, ClassNotFoundException {
        panel.gameSocket.player.discardCards(
                bettingDialog.selectCards(panel.gameSocket.player)
        );
        panel.gameSocket.objectOutputStream.reset();
        panel.gameSocket.objectOutputStream.writeObject(panel.gameSocket.player);
        panel.gameSocket.objectOutputStream.flush();
        while(true) {
            Object received = panel.gameSocket.objectInputStream.readObject();
            if(received instanceof Player) {
                panel.gameSocket.player = (Player) received;
                break;
            }
        }
        panel.enabled = true;
        panel.enabled2 = true;
        panel.repaint();
    }

    private void waitForRoundTwo(boolean isOpeningPlayer)
            throws IOException, ClassNotFoundException {
        if(isOpeningPlayer) {
            if(!"ROUND2".equals(readCommand())) {
                throw new IOException("Invalid round 2 state.");
            }

            int choice = bettingDialog.chooseAction(
                    new String[]{"Check", "Raise", "Fold"},
                    "Round 2",
                    "Choose action for round 2."
            );
            if(choice == 0) {
                sendCommand("CHECK");
            }
            else if(choice == 1) {
                long raise = bettingDialog.requestRaise(panel.gameSocket.player.chips);
                if(raise <= 0) {
                    sendCommand("CHECK");
                }
                else {
                    chargePlayer(raise);
                    panel.gameSocket.bet += raise;
                    sendCommand("RAISE " + raise);
                }
            }
            else {
                sendCommand("FOLD");
                settleFold(2);
                return;
            }
        }
        else {
            if(!"WAIT_ROUND2".equals(readCommand())) {
                throw new IOException("Invalid round 2 state.");
            }
        }

        while(panel.running) {
            String command = readCommand();
            if(command.startsWith("FOLD_RESULT ")) {
                settleFold(Integer.parseInt(command.substring(12)));
                return;
            }
            if(command.startsWith("RESULT ")) {
                settleResultLine(Integer.parseInt(command.substring(7)));
                return;
            }
            if("TURN_CHECK".equals(command)) {
                int choice = bettingDialog.chooseAction(
                        new String[]{"Check", "Raise", "Fold"},
                        "Round 2",
                        "Opponent checked. Choose your action."
                );
                if(choice == 0) {
                    sendCommand("CHECK");
                }
                else if(choice == 1) {
                    long raise = bettingDialog.requestRaise(panel.gameSocket.player.chips);
                    if(raise <= 0) sendCommand("CHECK");
                    else {
                        chargePlayer(raise);
                        panel.gameSocket.bet += raise;
                        sendCommand("RAISE " + raise);
                    }
                }
                else {
                    sendCommand("FOLD");
                    settleFold(1);
                    return;
                }
            }
            else if(command.startsWith("TURN_CRF ")) {
                String[] parts = command.split(" ");
                long raise = parts.length >= 2 ? Long.parseLong(parts[1]) : 1;
                long pot = parts.length >= 3 ? Long.parseLong(parts[2]) : panel.gameSocket.bet;
                int choice = bettingDialog.chooseAction(
                        new String[]{"Call", "Raise", "Fold"},
                        "Betting",
                        "Opponent raised " + raise + ". Pot: " + pot
                );
                if(choice == 0) {
                    chargePlayer(raise);
                    panel.gameSocket.bet = pot;
                    sendCommand("CALL");
                }
                else if(choice == 1) {
                    chargePlayer(raise);
                    long extra = bettingDialog.requestRaise(panel.gameSocket.player.chips);
                    if(extra <= 0) sendCommand("CALL");
                    else {
                        chargePlayer(extra);
                        panel.gameSocket.bet = pot + extra;
                        sendCommand("RAISE " + extra);
                    }
                }
                else {
                    sendCommand("FOLD");
                    settleFold(isOpeningPlayer ? 2 : 1);
                    return;
                }
            }
        }
    }

    private void settleShowdown() throws IOException, ClassNotFoundException {
        String line = readCommand();
        if(!line.startsWith("RESULT ")) {
            throw new IOException("Invalid showdown state.");
        }
        settleResultLine(Integer.parseInt(line.substring(7)));
    }

    private void settleResultLine(int result) throws IOException, ClassNotFoundException {
        while(true) {
            Object received = panel.gameSocket.objectInputStream.readObject();
            if(received instanceof Player) {
                panel.gameSocket.opponent = (Player) received;
                break;
            }
        }
        sendCommand("ROUND_COMPLETE");
        completedNormally = true;
        panel.enabled = false;
        panel.enabled2 = true;
        panel.repaint();

        int playerNumber = Integer.parseInt(panel.playerNumber);
        int localResult = result == playerNumber ? 1 : result == 0 ? 0 : 2;
        if(localResult == 1) {
            panel.gameSocket.player.chips += panel.gameSocket.bet;
            new UpdateChips(panel.gameSocket.player.name, panel.gameSocket.bet);
            JOptionPane.showMessageDialog(panel, "YOU WIN!");
            panel.finishRound(true);
        }
        else if(localResult == 0) {
            panel.gameSocket.player.chips += panel.gameSocket.bet / 2;
            new UpdateChips(panel.gameSocket.player.name, panel.gameSocket.bet / 2);
            JOptionPane.showMessageDialog(panel, "DRAW!");
            panel.finishRound(false);
        }
        else {
            JOptionPane.showMessageDialog(panel, "OPPONENT WINS!");
            panel.finishRound(false);
        }
    }

    private void settleFold(int winner) {
        completedNormally = true;
        panel.running = false;
        panel.isRunning = false;
        boolean won = Integer.parseInt(panel.playerNumber) == winner;
        panel.finishRound(won);
    }

    void resetView() {
        panel.running = true;
        panel.isRunning = true;
        panel.enabled = true;
        panel.enabled2 = false;
        panel.changeableWhite = true;
        panel.changeableGreen = false;
        panel.changeableRed = false;
        panel.repaint();
    }

    private void chargePlayer(long amount) {
        panel.gameSocket.player.chips -= amount;
        new UpdateChips(panel.gameSocket.player.name, -amount);
    }

    private String readCommand() throws IOException, ClassNotFoundException {
        Object command = panel.gameSocket.objectInputStream.readObject();
        if(!(command instanceof String)) {
            throw new IOException("Invalid multiplayer command.");
        }
        return (String) command;
    }

    private void sendCommand(String command) throws IOException {
        panel.gameSocket.objectOutputStream.writeObject(command);
        panel.gameSocket.objectOutputStream.flush();
    }

    private void finishSession() {
        panel.gameSocket.end();
    }
}