package sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LeaderboardService {
    private static final Logger LOGGER = Logger.getLogger(LeaderboardService.class.getName());
    private static final String GET_TOP_PLAYERS =
            "SELECT username, chips FROM users "
                    + "ORDER BY chips DESC FETCH FIRST 3 ROWS ONLY";

    public static String result = "";

    public LeaderboardService() {
        try(Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(GET_TOP_PLAYERS);
             ResultSet resultSet = statement.executeQuery()) {
             StringBuilder ranking = new StringBuilder();
             int position = 1;

             while(resultSet.next()) {
                 ranking.append(position++)
                         .append(". ")
                         .append(resultSet.getString("username"))
                         .append(": ")
                         .append(resultSet.getLong("chips"))
                         .append('\n');
             }

             result = ranking.toString();
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "Leaderboard lookup failed.", e);
        }
    }
}