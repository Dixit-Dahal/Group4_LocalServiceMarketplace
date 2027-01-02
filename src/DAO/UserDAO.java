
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
        return authenticate(email, password, null);
    }

    public User loginAdmin(String email, String password) {
        return authenticate(email, password, "ADMIN");
    }

    private User authenticate(String email, String password, String requiredRole) {

        String sql = "SELECT user_id, email, password_hash, role "
                   + "FROM users WHERE LOWER(email) = ?";

        if (requiredRole != null) {
            sql += " AND role = ?";
        }

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                System.err.println("Database connection failed.");
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, email.trim().toLowerCase());

                if (requiredRole != null) {
                    statement.setString(2, requiredRole);
                }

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
    
    public User registerUser(
            String fullName,
            String email,
            char[] password,
            String role
    ) throws SQLException, GeneralSecurityException {

        if (!"CUSTOMER".equals(role) && !"PROVIDER".equals(role)) {
            throw new IllegalArgumentException("Invalid registration role.");
        }

        String sql = "INSERT INTO users "
                   + "(full_name, email, password_hash, role) "
                   + "VALUES (?, ?, ?, ?)";

        String passwordHash = PasswordUtils.hashPassword(
                new String(password)
        );

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, fullName.trim());
                statement.setString(2, email.trim().toLowerCase());
                statement.setString(3, passwordHash);
                statement.setString(4, role);

                int affectedRows = statement.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Account creation failed.");
                }

                try (ResultSet keys = statement.getGeneratedKeys()) {

                    if (keys.next()) {
                        return new User(
                                keys.getInt(1),
                                email.trim().toLowerCase(),
                                null,
                                role
                        );
                    }
                }
            }
        }

        throw new SQLException("Account created, but user ID was not returned.");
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
