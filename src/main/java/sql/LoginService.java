package sql;
import javax.swing.*;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginService {
    private static final Logger LOGGER = Logger.getLogger(LoginService.class.getName());
    public int id;

    public LoginService(String login, String password) {
        this(login, password, null);
    }

    public LoginService(String login, String password, Component parent) {
        String select = "SELECT id_user FROM users WHERE username = ? AND password = ?";
        try(Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(select)) {
            statement.setString(1, login);
            statement.setString(2, password);
            try(ResultSet resultSet = statement.executeQuery()) {
                if(resultSet.next()) {
                    id = resultSet.getInt("id_user");
                    JOptionPane.showMessageDialog(parent, "User found");
                }
                else {
                    id = -1;
                    JOptionPane.showMessageDialog(parent, "No user found for the supplied credentials.");
                }
            }
        } catch(SQLException e) {
            id = -1;
            LOGGER.log(Level.SEVERE, "User lookup failed.", e);
            JOptionPane.showMessageDialog(parent, "User lookup failed: " + e.getMessage());
        }
    }
}