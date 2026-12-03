package sql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UsernameService {
    private static final Logger LOGGER = Logger.getLogger(UsernameService.class.getName());
    public static String name = "";

    public UsernameService(int id) {
        String sql = "SELECT username FROM users WHERE id_user = ?";
        try(Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            name = "";
            try(ResultSet resultSet = statement.executeQuery()) {
                if(resultSet.next()) {
                    name = resultSet.getString("username");
                }
            }
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "User name lookup failed.", e);
        }
    }
}