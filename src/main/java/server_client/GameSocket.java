package server_client;
import console.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameSocket {
    private static final Logger LOGGER = Logger.getLogger(GameSocket.class.getName());
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 12345;
    private final String host;
    private final int port;
    public java.net.Socket socket;
    public PrintWriter out;
    public BufferedReader in;
    public ObjectInputStream objectInputStream;
    public ObjectOutputStream objectOutputStream;
    public Player player;
    public Player opponent;
    public long bet = 0;
    private static final AtomicBoolean LOCAL_SERVER_STARTED = new AtomicBoolean(false);

    public GameSocket() {
        this(System.getProperty("poker.server.host", DEFAULT_HOST),
                Integer.getInteger("poker.server.port", DEFAULT_PORT));
    }

    public GameSocket(String host, int port) {
        if(host == null || host.isBlank()) {
            throw new IllegalArgumentException("Server host must not be blank");
        }
        if(port < 1 || port > 65535) {
            throw new IllegalArgumentException("Server port must be between 1 and 65535");
        }
        this.host = host;
        this.port = port;
    }

    public void start() throws IOException {
        ensureLocalServer();
        IOException lastError = null;
        for(int attempt = 0; attempt < 600; ++attempt) {
            try {
                socket = new java.net.Socket(host, port);
                objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
                objectInputStream = new ObjectInputStream(socket.getInputStream());
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                return;
            } catch(IOException e) {
                lastError = e;
                closeSocketOnly();
                try {
                    Thread.sleep(250);
                } catch(InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Connection interrupted", interrupted);
                }
            }
        }
        throw lastError;
    }

    public static void startLocalServerIfEnabled() {
        if(!Boolean.parseBoolean(System.getProperty("poker.server.start", "true"))) {
            return;
        }
        new GameSocket().ensureLocalServer();
    }

    private void closeSocketOnly() {
        if(socket != null) {
            try {
                socket.close();
            } catch(IOException exception) {
                LOGGER.log(Level.FINE, "Could not close a failed connection attempt.", exception);
            }
        }
        socket = null;
    }

    private void ensureLocalServer() {
        if(!Boolean.parseBoolean(System.getProperty("poker.server.start", "true"))) {
            return;
        }
        boolean localHost = "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host);
        if(!localHost || port != DEFAULT_PORT || !LOCAL_SERVER_STARTED.compareAndSet(false, true)) {
            return;
        }

        Thread serverThread = new Thread(() -> {
            try {
                try(java.net.ServerSocket serverSocket = new java.net.ServerSocket(port)) {
                    while(!Thread.currentThread().isInterrupted()) {
                        Socket clientOne = serverSocket.accept();
                        Socket clientTwo = serverSocket.accept();
                        Thread match = new Thread(
                                new MultiplayerMatchSession(clientOne, clientTwo),
                                "poker-match"
                        );
                        match.start();
                    }
                }
            } catch(IOException e) {
                LOCAL_SERVER_STARTED.set(false);
                LOGGER.log(Level.FINE, "The local multiplayer server is already running.", e);
            }
        }, "poker-local-server");
        serverThread.setDaemon(true);
        serverThread.start();
    }
    public void end() {
        if(socket == null || socket.isClosed()) {
            return;
        }
        try {
            socket.close();
        } catch(IOException exception) {
            LOGGER.log(Level.WARNING, "Could not close the game connection.", exception);
        }
    }
}