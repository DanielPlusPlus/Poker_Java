package sql;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CreateDatabaseSchema {
    private static final Logger LOGGER = Logger.getLogger(CreateDatabaseSchema.class.getName());
    static final String create = "CREATE table users(" +
            "id_user NUMBER CONSTRAINT id_user_pk PRIMARY KEY, " +
            "username VARCHAR2(30) CONSTRAINT username_uq UNIQUE, " +
            "password VARCHAR2(30), " +
            "chips NUMBER)";
    static final String sequence = "CREATE SEQUENCE user_id_seq " +
            "MINVALUE 0 " +
            "MAXVALUE 99999 " +
            "START WITH 1 " +
            "INCREMENT BY 1";
    static final String insert1 = "INSERT INTO users VALUES(user_id_seq.nextval, 'Ruby' , 'ruby123', 1000)";
    static final String insert2 = "INSERT INTO users VALUES(user_id_seq.nextval, 'Luke' , 'luke', 2000)";

    public CreateDatabaseSchema(){
        try {
            initializeSchema();
        } catch(SQLException exception) {
            LOGGER.log(Level.SEVERE, "Database schema creation failed.", exception);
        }
    }

    public static void createIfMissing() throws SQLException {
        initializeSchema();
    }

    private static synchronized void initializeSchema() throws SQLException {
        try(Connection connection = DatabaseConnection.open();
             Statement statement = connection.createStatement()) {
            if(!tableExists(statement)) {
                executeCreateIfMissing(statement, create);
            }
            if(!sequenceExists(statement)) {
                executeCreateIfMissing(statement, sequence);
            }

            try(ResultSet result = statement.executeQuery(
                    "SELECT COUNT(*) FROM users WHERE username IN ('Ruby', 'Luke')")) {
                result.next();
                if(result.getInt(1) == 0) {
                statement.executeUpdate(insert1);
                statement.executeUpdate(insert2);
                }
                else if(result.getInt(1) == 1) {
                    try(ResultSet users = statement.executeQuery(
                            "SELECT username FROM users WHERE username IN ('Ruby', 'Luke')")) {
                        boolean hasRuby = false;
                        boolean hasLuke = false;
                        while(users.next()) {
                            hasRuby |= "Ruby".equals(users.getString(1));
                            hasLuke |= "Luke".equals(users.getString(1));
                        }
                        if(!hasRuby) {
                            statement.executeUpdate(insert1);
                        }
                        if(!hasLuke) {
                            statement.executeUpdate(insert2);
                        }
                    }
                }
            }
        }
    }

    private static void executeCreateIfMissing(Statement statement, String sql) throws SQLException {
        try {
            statement.executeUpdate(sql);
        } catch(SQLException exception) {
            if(exception.getErrorCode() != 955) {
                throw exception;
            }
        }
    }

    private static boolean tableExists(Statement statement) throws SQLException {
        try(ResultSet result = statement.executeQuery(
                "SELECT COUNT(*) FROM user_tables WHERE table_name = '" + "USERS" + "'")) {
            return result.next() && result.getInt(1) > 0;
        }
    }

    private static boolean sequenceExists(Statement statement) throws SQLException {
        try(ResultSet result = statement.executeQuery(
                "SELECT COUNT(*) FROM user_sequences WHERE sequence_name = '" + "USER_ID_SEQ" + "'")) {
            return result.next() && result.getInt(1) > 0;
        }
    }
}