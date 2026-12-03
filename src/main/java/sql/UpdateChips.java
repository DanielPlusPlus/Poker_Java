package sql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UpdateChips {
    private static final Logger LOGGER = Logger.getLogger(UpdateChips.class.getName());

    public UpdateChips(String login, long amount) {
        String update = "UPDATE users SET chips = chips + ? WHERE username = ?";
        try(Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(update)) {
            statement.setLong(1, amount);
            statement.setString(2, login);
            statement.executeUpdate();
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "User balance update failed.", e);
        }
    }
}