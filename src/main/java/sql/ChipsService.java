package sql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ChipsService {
    private static final Logger LOGGER = Logger.getLogger(ChipsService.class.getName());
    public static long chips = 0;

    public ChipsService(int id) {
        String sql = "SELECT chips FROM users WHERE id_user = ?";
        try(Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            chips = 0;
            try(ResultSet resultSet = statement.executeQuery()) {
                if(resultSet.next()) {
                    chips = resultSet.getLong("chips");
                }
            }
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "User balance lookup failed.", e);
        }
    }
}