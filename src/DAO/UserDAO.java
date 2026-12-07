package DAO;

import Database.MySQLConnection;
import model.User;
import java.sql.*;

public class UserDAO {

    private Connection getConn() {
        MySQLConnection db = new MySQLConnection();
        return db.openConnection();
    }

    // 1. Standard User Login
    public User loginUser(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND role = 'user'";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 2. Admin Login ("Continue as an Admin")
    public User loginAdmin(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND role = 'admin'";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Check if Email Exists (for "Forget password?")
    public boolean emailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 4. Update Password (for "Forget password?")
    public boolean resetPassword(String email, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE email = ?";
        try (Connection conn = getConn();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newPassword);
            stmt.setString(2, email);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
//    public User loginOrRegisterGoogleUser(String email) {
//    String selectSql = "SELECT id, email, password, role FROM users WHERE email = ?";
//    String insertSql = "INSERT INTO users (email, password, role, provider) VALUES (?, ?, 'user', 'google')";
//
//    try (Connection conn = getConn();
//         PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
//
//        selectStmt.setString(1, email);
//        try (ResultSet rs = selectStmt.executeQuery()) {
//            if (rs.next()) {
//                return new User(
//                        rs.getInt("id"),
//                        rs.getString("email"),
//                        rs.getString("password"),
//                        rs.getString("role")
//                );
//            }
//        }
//
//            // Not found yet -> create a new customer/user account
//            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
//                insertStmt.setString(1, email);
//                insertStmt.setString(2, "GOOGLE_AUTH_" + java.util.UUID.randomUUID());
//                int rows = insertStmt.executeUpdate();
//
//                if (rows > 0) {
//                    try (ResultSet keys = insertStmt.getGeneratedKeys()) {
//                        int newId = keys.next() ? keys.getInt(1) : 0;
//                        return new User(newId, email, "", "user");
//                    }
//                }
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//    
    public User findGoogleUserByEmail(String email) {
    String sql = "SELECT id, email, password, role FROM users WHERE email = ?";
    try (Connection conn = getConn();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, email);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role")
                );
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}   
}