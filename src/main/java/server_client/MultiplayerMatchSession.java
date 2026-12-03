package server_client;

import console.Dealer;
import console.Player;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MultiplayerMatchSession implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(MultiplayerMatchSession.class.getName());
    private final Socket socket1;
    private final Socket socket2;

    public MultiplayerMatchSession(Socket socket1, Socket socket2) {
        this.socket1 = socket1;
        this.socket2 = socket2;
    }

    @Override
    public void run() {
        try(Socket s1 = socket1; Socket s2 = socket2;
            ObjectOutputStream out1 = new ObjectOutputStream(s1.getOutputStream());
            ObjectInputStream in1 = new ObjectInputStream(s1.getInputStream());
            ObjectOutputStream out2 = new ObjectOutputStream(s2.getOutputStream());
            ObjectInputStream in2 = new ObjectInputStream(s2.getInputStream())) {

            out1.writeObject("1");
            out2.writeObject("2");
            out1.flush();
            out2.flush();

            Player player1 = (Player)in1.readObject();
            Player player2 = (Player)in2.readObject();
            writePlayer(out1, player2);
            writePlayer(out2, player1);

            Dealer dealer = new Dealer();
            dealer.deal(player1, player2);
            writePlayer(out1, player1);
            writePlayer(out2, player2);

            out1.writeObject("OPEN");
            out2.writeObject("WAIT");
            out1.flush();
            out2.flush();

            Object openingMessage = in1.readObject();
            if(!(openingMessage instanceof String) || ((String) openingMessage).startsWith("FOLD")) {
                sendFold(out1, out2, 2);
                return;
            }

            long opening = Long.parseLong(((String) openingMessage).substring(5));
            long pot = opening;
            long bet1 = opening;
            long bet2 = 0;
            out2.writeObject("TURN_CRF " + opening + " " + pot);
            out2.flush();

            boolean settled = false;
            boolean folded = false;
            int turn = 2;
            while(!settled && !folded) {
                if(turn == 2) {
                    Object message = in2.readObject();
                    if(!(message instanceof String action)) continue;
                    if(action.equals("FOLD")) {
                        sendFold(out1, out2, 1);
                        folded = true;
                    }
                    else if(action.equals("CALL")) {
                        bet2 = opening;
                        pot = bet1 + bet2;
                        settled = true;
                    }
                    else if(action.startsWith("RAISE ")) {
                        long raise = Long.parseLong(action.substring(6));
                        bet2 = opening + raise;
                        pot = bet1 + bet2;
                        turn = 1;
                        out1.writeObject("TURN_CRF " + raise + " " + pot);
                        out1.flush();
                    }
                }
                else {
                    Object message = in1.readObject();
                    if(!(message instanceof String action)) continue;
                    if(action.equals("FOLD")) {
                        sendFold(out1, out2, 2);
                        folded = true;
                    }
                    else if(action.equals("CALL")) {
                        pot = bet1 + bet2;
                        settled = true;
                    }
                    else if(action.startsWith("RAISE ")) {
                        long raise = Long.parseLong(action.substring(6));
                        bet1 = bet2 + raise;
                        pot = bet1 + bet2;
                        turn = 2;
                        out2.writeObject("TURN_CRF " + raise + " " + pot);
                        out2.flush();
                    }
                }
            }
            if(folded) return;

            out1.writeObject("EXCHANGE");
            out2.writeObject("EXCHANGE");
            out1.flush();
            out2.flush();

            player1 = (Player)in1.readObject();
            dealer.dealAdditional(player1);
            player2 = (Player)in2.readObject();
            dealer.dealAdditional(player2);

            writePlayer(out1, player1);
            writePlayer(out2, player2);

            out1.writeObject("ROUND2");
            out2.writeObject("WAIT_ROUND2");
            out1.flush();
            out2.flush();

            boolean round2Done = false;
            boolean round2Folded = false;
            while(!round2Done && !round2Folded) {
                Object p1Action = in1.readObject();
                if(!(p1Action instanceof String action)) continue;
                if(action.equals("FOLD")) {
                    sendFold(out1, out2, 2);
                    round2Folded = true;
                }
                else if(action.equals("CHECK")) {
                    out2.writeObject("TURN_CHECK");
                    out2.flush();
                    Object p2Action = in2.readObject();
                    if(!(p2Action instanceof String response)) continue;
                    if(response.equals("FOLD")) {
                        sendFold(out1, out2, 1);
                        round2Folded = true;
                    }
                    else if(response.equals("CHECK")) {
                        round2Done = true;
                    }
                    else if(response.startsWith("RAISE ")) {
                        long raise = Long.parseLong(response.substring(6));
                        pot += raise;
                        out1.writeObject("TURN_CRF " + raise + " " + pot);
                        out1.flush();
                        Object p1Response = in1.readObject();
                        if("FOLD".equals(p1Response)) {
                            sendFold(out1, out2, 2);
                            round2Folded = true;
                        }
                        else {
                            round2Done = true;
                        }
                    }
                }
                else if(action.startsWith("RAISE ")) {
                    long raise = Long.parseLong(action.substring(6));
                    pot += raise;
                    out2.writeObject("TURN_CRF " + raise + " " + pot);
                    out2.flush();
                    Object p2Action = in2.readObject();
                    if("FOLD".equals(p2Action)) {
                        sendFold(out1, out2, 1);
                        round2Folded = true;
                    }
                    else {
                        round2Done = true;
                    }
                }
            }
            if(round2Folded) return;

            int result = dealer.determineWinner(player1, player2);
            out1.writeObject("RESULT " + result);
            out2.writeObject("RESULT " + result);
            out1.flush();
            out2.flush();
            writePlayer(out1, player2);
            writePlayer(out2, player1);

            Object acknowledgement1 = in1.readObject();
            Object acknowledgement2 = in2.readObject();
            if(!"ROUND_COMPLETE".equals(acknowledgement1) ||
                    !"ROUND_COMPLETE".equals(acknowledgement2)) {
                throw new java.io.IOException("Invalid multiplayer round acknowledgement.");
            }
        } catch(java.io.IOException | ClassNotFoundException | RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Multiplayer match ended unexpectedly.", exception);
        }
    }

    private void sendFold(ObjectOutputStream out1, ObjectOutputStream out2, int winner)
            throws java.io.IOException {
        out1.writeObject("FOLD_RESULT " + winner);
        out2.writeObject("FOLD_RESULT " + winner);
        out1.flush();
        out2.flush();
    }

    private void writePlayer(ObjectOutputStream output, Player player) throws java.io.IOException {
        output.reset();
        output.writeObject(player);
        output.flush();
    }
}