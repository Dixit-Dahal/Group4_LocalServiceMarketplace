/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Database.MySQLConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Locale;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 *
 * @author Kael
 */
public class UserDAO {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private Connection getConn() {
        MySQLConnection db = new MySQLConnection();
        return db.openConnection();
    }

    // ==========================================
    // CUSTOMER / PROVIDER LOGIN
    // ==========================================
    public User loginUser(String email, String password) {

        String sql = "SELECT user_id, email, password_hash, role "
                   + "FROM users WHERE LOWER(email) = ?";

        try (Connection conn = getConn();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (conn == null) {
                return null;
            }

            pst.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    if (!"CUSTOMER".equalsIgnoreCase(role)
                            && !"PROVIDER".equalsIgnoreCase(role)) {
                        return null;
                    }

                    if (verifyPassword(password.toCharArray(), storedHash)) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("email"),
                                null,
                                role
                        );
                    }
                }
            }

        } catch (SQLException | GeneralSecurityException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ==========================================
    // ADMIN LOGIN
    // ==========================================
    public User loginAdmin(String email, String password) {

        String sql = "SELECT user_id, email, password_hash, role "
                   + "FROM users WHERE LOWER(email) = ?";

        try (Connection conn = getConn();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (conn == null) {
                return null;
            }

            pst.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    if (!"ADMIN".equalsIgnoreCase(role)) {
                        return null;
                    }

                    if (verifyPassword(password.toCharArray(), storedHash)) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("email"),
                                null,
                                role
                        );
                    }
                }
            }

        } catch (SQLException | GeneralSecurityException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ==========================================
    // CHECK WHETHER EMAIL EXISTS
    // ==========================================
    public boolean emailExists(String email) {

        String sql = "SELECT user_id FROM users WHERE LOWER(email) = ?";

        try (Connection conn = getConn();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (conn == null) {
                return false;
            }

            pst.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ==========================================
    // RESET PASSWORD (STORE HASH, NOT PLAINTEXT)
    // ==========================================
    public boolean resetPassword(String email, String newPassword) {

        String sql = "UPDATE users SET password_hash = ? WHERE LOWER(email) = ?";

        try (Connection conn = getConn()) {

            if (conn == null) {
                return false;
            }

            String hashedPassword = hashPassword(newPassword.toCharArray());

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, hashedPassword);
                pst.setString(2, email.trim().toLowerCase(Locale.ROOT));

                return pst.executeUpdate() > 0;
            }

        } catch (SQLException | GeneralSecurityException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ==========================================
    // GOOGLE EMAIL LOOKUP
    // ==========================================
    public User findGoogleUserByEmail(String email) {

        String sql = "SELECT user_id, email, role FROM users WHERE LOWER(email) = ?";

        try (Connection conn = getConn();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (conn == null) {
                return null;
            }

            pst.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("email"),
                            null,
                            rs.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ==========================================
    // HASH PASSWORD USING PBKDF2
    // ==========================================
    private String hashPassword(char[] password)
            throws GeneralSecurityException {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2-SHA256$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }

    // ==========================================
    // VERIFY PASSWORD AGAINST STORED HASH
    // ==========================================
    private boolean verifyPassword(char[] password, String storedHash)
            throws GeneralSecurityException {

        if (storedHash == null) {
            java.util.Arrays.fill(password, '\0');
            return false;
        }

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4
                || !"PBKDF2-SHA256".equals(parts[0])
                || !String.valueOf(ITERATIONS).equals(parts[1])) {
            java.util.Arrays.fill(password, '\0');
            return false;
        }

        try {
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            PBEKeySpec spec = new PBEKeySpec(
                    password,
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] actualHash = factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(actualHash, expectedHash);

            } finally {
                spec.clearPassword();
            }

        } catch (IllegalArgumentException e) {
            return false;

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }
}
