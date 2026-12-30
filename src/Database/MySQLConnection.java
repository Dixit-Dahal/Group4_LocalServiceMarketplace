package Database;

import java.sql.Connection;
import java.sql.DriverManager;

public class MySQLConnection implements DatabaseConnection {

    @Override
    public Connection openConnection() {
        try {
            String database = "LocalServiceMarketplace";
            String username = "root";
            String password = "password";

            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/" + database,
                    username,
                    password
            );

            return connection;

        } catch (Exception e) {
            System.out.println(e);
        }

        return null;
    }

    @Override
    public void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}