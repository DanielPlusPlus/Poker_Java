package main;
import graphics.LoginFrame;
import server_client.GameSocket;
import sql.CreateDatabaseSchema;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            CreateDatabaseSchema.createIfMissing();
        } catch(SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not initialize the database schema.", exception);
            JOptionPane.showMessageDialog(
                    null,
                    "Could not connect to the configured Oracle database or initialize its tables.\n"
                            + exception.getMessage(),
                    "Database initialization failed",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        configureServerMode();
        GameSocket.startLocalServerIfEnabled();
        new LoginFrame();
    }

    static void configureServerMode() {
        System.setProperty("poker.server.start", "true");
    }
}