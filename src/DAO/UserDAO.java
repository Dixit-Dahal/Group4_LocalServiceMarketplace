
package DAO;

import Database.MySQLConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import model.User;
import utils.PasswordUtils;

public class UserDAO {

    private final MySQLConnection database = new MySQLConnection();

    public User loginUser(String email, String password) {
        return authenticate(email, password, "CUSTOMER");
    }

    public User loginAdmin(String email, String password) {
        return authenticate(email, password, "ADMIN");
    }

    private User authenticate(String email, String password, String requiredRole) {

        String sql = "SELECT user_id, email, password_hash, role "
                   + "FROM users WHERE LOWER(email) = ? AND role = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                System.err.println("Database connection failed.");
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, email.trim().toLowerCase());
                statement.setString(2, requiredRole);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        return null;
                    }

                    String storedHash = result.getString("password_hash");

                    if (!PasswordUtils.verifyPassword(password, storedHash)) {
                        return null;
                    }

                    return new User(
                            result.getInt("user_id"),
                            result.getString("email"),
                            null,
                            result.getString("role")
                    );
                }
            }

        } catch (SQLException | GeneralSecurityException e) {
            System.err.println("Authentication error: " + e.getMessage());
            return null;
        }
    }

    public boolean emailExists(String email) {

        String sql = "SELECT 1 FROM users WHERE LOWER(email) = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, email.trim().toLowerCase());

                try (ResultSet result = statement.executeQuery()) {
                    return result.next();
                }
            }

        } catch (SQLException e) {
            System.err.println("Email check error: " + e.getMessage());
            return false;
        }
    }

    public boolean resetPassword(String email, String newPassword) {
        // Disabled until a secure password-reset verification flow exists.
        return false;
    }

        public User findGoogleUserByEmail(String email) {

        String sql = "SELECT user_id, email, role "
                   + "FROM users WHERE LOWER(email) = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                System.err.println("Database connection failed.");
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, email.trim().toLowerCase());

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return new User(
                                result.getInt("user_id"),
                                result.getString("email"),
                                null,
                                result.getString("role")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Google account lookup failed: " + e.getMessage()
            );
        }

        return null;
    }
}
