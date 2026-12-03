package sql;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AccountDeletionService {
    private static final Logger LOGGER = Logger.getLogger(AccountDeletionService.class.getName());

    public AccountDeletionService(String login, String password) {
        String delete = "DELETE FROM users WHERE username = ? AND password = ?";
        try(Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(delete)) {
            statement.setString(1, login);
            statement.setString(2, password);
            statement.executeUpdate();
            JOptionPane.showMessageDialog(null, "User deleted");
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "User deletion failed.", e);
            JOptionPane.showMessageDialog(null, "User deletion failed: " + e.getMessage());
        }
    }
}