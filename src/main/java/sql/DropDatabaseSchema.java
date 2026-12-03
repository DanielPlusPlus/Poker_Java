package sql;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DropDatabaseSchema {
    private static final Logger LOGGER = Logger.getLogger(DropDatabaseSchema.class.getName());
    String drop = "DROP table users CASCADE CONSTRAINTS";
    String sequence = "DROP SEQUENCE user_id_seq";

    public DropDatabaseSchema() {
        try(Connection connection = DatabaseConnection.open();
            Statement statement = connection.createStatement()) {
            statement.executeUpdate(drop);
            statement.executeUpdate(sequence);
        } catch(SQLException e) {
            LOGGER.log(Level.SEVERE, "Database schema removal failed.", e);
        }
    }
}