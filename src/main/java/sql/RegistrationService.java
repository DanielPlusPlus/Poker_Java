package sql;
import javax.swing.*;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegistrationService {
    private static final Logger LOGGER = Logger.getLogger(RegistrationService.class.getName());

    public RegistrationService(String login, String password) {
        this(login, password, null);
    }

    public RegistrationService(String login, String password, Component parent) {
        String insert = "INSERT INTO users(id_user, username, password, chips) VALUES(user_id_seq.nextval, ?, ?, ?)";
        try(Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(insert)) {
            statement.setString(1, login);
            statement.setString(2, password);
            statement.setLong(3, 1000);
            statement.executeUpdate();
            JOptionPane.showMessageDialog(parent, "User registered");
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "User registration failed.", e);
            JOptionPane.showMessageDialog(parent, "User registration failed: " + e.getMessage());
        }
    }
}