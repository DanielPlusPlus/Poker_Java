package server_client;

import console.Dealer;
import console.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientThread2 extends Thread {
    private static final Logger LOGGER = Logger.getLogger(ClientThread2.class.getName());
    private final Socket clientSocket;

    public ClientThread2(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try(Socket socket = clientSocket;
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             ObjectOutputStream objectOutput = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream objectInput = new ObjectInputStream(socket.getInputStream())) {
            announcePlayerNumber(out);
            receivePlayer(objectInput);
            waitForFirstPlayer();
            sendOpponent(objectOutput);
            prepareRound();
            playRound(in, out, objectInput, objectOutput);
        } catch(IOException | ClassNotFoundException e) {
            if(!isInterrupted()) {
                LOGGER.log(Level.SEVERE, "Player 2 connection failed.", e);
            }
        } finally {
            resetMatchWhenComplete();
        }
    }

    private void announcePlayerNumber(PrintWriter out) {
        out.println("2");
    }

    private void receivePlayer(ObjectInputStream objectInput)
            throws IOException, ClassNotFoundException {
        Multiplayer.player2 =(Player) objectInput.readObject();
    }

    private void waitForFirstPlayer() throws IOException {
        synchronized(Multiplayer.class) {
            ++Multiplayer.playerCount;
            if(Multiplayer.playerCount == 2) {
                Multiplayer.class.notifyAll();
            }
            else {
                waitForSignal();
            }
        }
    }

    private void sendOpponent(ObjectOutputStream objectOutput) throws IOException {
        objectOutput.writeObject(Multiplayer.player1);
        objectOutput.flush();
    }

    private void prepareRound() {
        Multiplayer.dealer = new Dealer();
        Multiplayer.refresh(Multiplayer.player1, Multiplayer.player2, Multiplayer.dealer);
        Multiplayer.dealer.deal(Multiplayer.player1, Multiplayer.player2);
    }

    private void playRound(BufferedReader in, PrintWriter out,
                           ObjectInputStream objectInput,
                           ObjectOutputStream objectOutput)
            throws IOException, ClassNotFoundException {
        waitForSignal();
        out.println(Multiplayer.bet);
        Multiplayer.bet = readLong(in);
        signalOpponent();
        if(Multiplayer.bet == 0) {
            return;
        }
        sendPlayer(objectOutput, Multiplayer.player2);
        waitForSignal();
        out.println(Multiplayer.choice1);
        if(Multiplayer.choice1 == 0) {
            return;
        }
        sendRaiseIfNeeded(out);
        receiveUpdatedPlayer(objectInput);
        Multiplayer.dealer.dealAdditional(Multiplayer.player2);
        sendPlayer(objectOutput, Multiplayer.player2);
        Multiplayer.choice2 = readInt(in);
        signalOpponent();
        if(Multiplayer.choice2 == 0) {
            return;
        }
        receiveRaiseIfNeeded(in);
        receiveUpdatedPlayer(objectInput);
        waitForSignal();
        Multiplayer.result = Multiplayer.dealer.determineWinner(
                Multiplayer.player1, Multiplayer.player2);
        signalOpponent();
        out.println(Multiplayer.result);
        sendPlayer(objectOutput, Multiplayer.player1);
    }

    private void sendPlayer(ObjectOutputStream objectOutput, Player player) throws IOException {
        objectOutput.writeObject(player);
        objectOutput.flush();
    }

    private void sendRaiseIfNeeded(PrintWriter out) {
        if(Multiplayer.choice1 == 1) {
            out.println(Multiplayer.bet);
        }
    }

    private void receiveRaiseIfNeeded(BufferedReader in) throws IOException {
        if(Multiplayer.choice2 == 1) {
            Multiplayer.bet = readLong(in);
            signalOpponent();
        }
    }

    private void receiveUpdatedPlayer(ObjectInputStream objectInput)
            throws IOException, ClassNotFoundException {
        Multiplayer.player2 = (Player) objectInput.readObject();
    }

    private long readLong(BufferedReader in) throws IOException {
        return Long.parseLong(in.readLine());
    }

    private int readInt(BufferedReader in) throws IOException {
        return Integer.parseInt(in.readLine());
    }

    private void signalOpponent() {
        synchronized(Multiplayer.class) {
            Multiplayer.class.notifyAll();
        }
    }

    private void waitForSignal() throws IOException {
        try {
            synchronized(Multiplayer.class) {
                Multiplayer.class.wait();
            }
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting for the opponent", e);
        }
    }

    private void resetMatchWhenComplete() {
        Multiplayer.markPlayerComplete();
    }
}