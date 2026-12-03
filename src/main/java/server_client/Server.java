package server_client;
import sql.CreateDatabaseSchema;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server {
    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());
    private static final int DEFAULT_PORT = 12345;

    public static void main(String[] args) {
        new CreateDatabaseSchema();
        int port = configuredPort();
        try(ServerSocket serverSocket = new ServerSocket(port)) {
            while(true) {
                Socket clientSocket1 = serverSocket.accept();

                Thread playerOneThread = new ClientThread1(clientSocket1);
                playerOneThread.start();

                Socket clientSocket2 = serverSocket.accept();

                Thread playerTwoThread = new ClientThread2(clientSocket2);
                playerTwoThread.start();
            }
        } catch(IOException e) {
            LOGGER.log(Level.SEVERE, "Poker server failed.", e);
        }

    }

    static int configuredPort() {
        return Integer.getInteger("poker.server.port", DEFAULT_PORT);
    }
}