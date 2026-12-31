package Database;

import java.sql.Connection;

public interface DatabaseConnection {

    Connection openConnection();

    void closeConnection(Connection connection);
}