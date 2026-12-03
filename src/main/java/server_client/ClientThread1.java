package server_client;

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

public class ClientThread1 extends Thread {
    private static final Logger LOGGER = Logger.getLogger(ClientThread1.class.getName());
    private final Socket clientSocket;

    public ClientThread1(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try(Socket socket = clientSocket;
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             ObjectOutputStream objectOutput = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream objectInput = new ObjectInputStream(socket.getInputStream())) {
            out.println("1");
            Multiplayer.player1 = readPlayer(objectInput);
            waitForOpponent();
            objectOutput.writeObject(Multiplayer.player2);

            receiveOpeningBet(in);
            waitForOpeningBet();
            out.println(Multiplayer.bet);
            playRound(in, out, objectInput, objectOutput);
        } catch(IOException | ClassNotFoundException e) {
            if(!isInterrupted()) {
                LOGGER.log(Level.SEVERE, "Player 1 connection failed.", e);
            }
        } finally {
            resetMatchWhenComplete();
        }
    }

    private Player readPlayer(ObjectInputStream input) throws IOException, ClassNotFoundException {
        return(Player) input.readObject();
    }

    private void waitForOpponent() throws IOException {
        synchronized(Multiplayer.class) {
            Multiplayer.playerCount++;
            if(Multiplayer.playerCount == 1) {
                waitForSignal();
            }
        }
    }

    private void receiveOpeningBet(BufferedReader in) throws IOException {
        Multiplayer.bet = Long.parseLong(in.readLine());
        signalOpponent();
    }

    private void waitForOpeningBet() throws IOException {
        synchronized(Multiplayer.class) {
            waitForSignal();
        }
    }

    private void playRound(BufferedReader in, PrintWriter out,
                           ObjectInputStream objectInput,
                           ObjectOutputStream objectOutput)
            throws IOException, ClassNotFoundException {
        if(Multiplayer.bet == 0) {
            return;
        }
        objectOutput.writeObject(Multiplayer.player1);
        Multiplayer.choice1 = Integer.parseInt(in.readLine());
        signalOpponent();
        if(Multiplayer.choice1 == 0) {
            return;
        }
        if(Multiplayer.choice1 == 1) {
            Multiplayer.bet = Long.parseLong(in.readLine());
            signalOpponent();
        }
        if(Multiplayer.choice1 == 2) {
            Multiplayer.bet = Long.parseLong(in.readLine());
            signalOpponent();
        }
        Multiplayer.player1 = readPlayer(objectInput);
        Multiplayer.dealer.dealAdditional(Multiplayer.player1);
        objectOutput.writeObject(Multiplayer.player1);
        waitForSignal();
        out.println(Multiplayer.choice2);
        if(Multiplayer.choice2 == 0) {
            return;
        }
        if(Multiplayer.choice2 == 1) {
            waitForSignal();
            out.println(Multiplayer.bet);
        }
        Multiplayer.player1 = readPlayer(objectInput);
        signalOpponent();
        waitForSignal();
        out.println(Multiplayer.result);
        objectOutput.writeObject(Multiplayer.player2);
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