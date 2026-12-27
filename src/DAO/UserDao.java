/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import Database.MySqlConnection;
import model.UserData;

/**
 *
 * @author User
 */
public class UserDao {
    MySqlConnection mysql = new MySqlConnection();

    public int signUp(UserData user, boolean customer) throws java.sql.SQLException, java.security.GeneralSecurityException {
        String email = user.getEmail().strip().toLowerCase(java.util.Locale.ROOT);
        try (var conn = mysql.connect()) {
            if (conn == null) throw new java.sql.SQLException("Database unavailable");
            conn.setAutoCommit(false);
            try {
                try (var check = conn.prepareStatement("SELECT 1 FROM users WHERE LOWER(email)=?")) {
                    check.setString(1,email);
                    try (var rows = check.executeQuery()) {
                        if (rows.next()) { conn.rollback(); return -1; }
                    }
                }
                int id;
                try (var insert = conn.prepareStatement("INSERT INTO users(username,email,password) VALUES(?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    insert.setString(1,user.getUsername());
                    insert.setString(2,email);
                    insert.setString(3,hashPassword(user.getPassword()));
                    insert.executeUpdate();
                    try (var keys=insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new java.sql.SQLException("No user ID returned");
                        id=keys.getInt(1);
                    }
                }
                if (!customer) {
                    try (var p=conn.prepareStatement("INSERT INTO provider_accounts(user_id) VALUES(?)")) {
                        p.setInt(1,id); p.executeUpdate();
                    }
                }
                conn.commit();
                return id;
            } catch (java.sql.SQLException | java.security.GeneralSecurityException ex) {
                conn.rollback();
                if (ex instanceof java.sql.SQLException sql && ("23505".equals(sql.getSQLState()) || sql.getErrorCode()==1062)) return -1;
                throw ex;
            }
        }
    }

    public int login(String email, char[] password) throws java.sql.SQLException, java.security.GeneralSecurityException {
        String sql="SELECT id,password FROM users WHERE LOWER(email)=?";
        try (var conn=mysql.connect()) {
            if (conn==null) throw new java.sql.SQLException("Database unavailable");
            try (var p=conn.prepareStatement(sql)) {
                p.setString(1,email.strip().toLowerCase(java.util.Locale.ROOT));
                try (var r=p.executeQuery()) {
                    if (!r.next()) return -1;
                    int id=r.getInt(1);
                    String[] parts=r.getString(2).split("\\$");
                    if (parts.length!=4 || !parts[0].equals("PBKDF2-SHA256") || !parts[1].equals("600000"))
                        throw new java.sql.SQLException("Unsupported credential format");
                    var decoder=java.util.Base64.getDecoder();
                    var spec=new javax.crypto.spec.PBEKeySpec(password,decoder.decode(parts[2]),600000,256);
                    try {
                        var factory=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
                        boolean match=java.security.MessageDigest.isEqual(factory.generateSecret(spec).getEncoded(),decoder.decode(parts[3]));
                        return match && !r.next()?id:-1;
                    } finally { spec.clearPassword(); }
                }
            }
        }
    }

    private String hashPassword(String password) throws java.security.GeneralSecurityException {
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        var spec = new javax.crypto.spec.PBEKeySpec(password.toCharArray(), salt, 600000, 256);
        try {
            var factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            var encoder = java.util.Base64.getEncoder();
            return "PBKDF2-SHA256$600000$" + encoder.encodeToString(salt) + "$"
                    + encoder.encodeToString(factory.generateSecret(spec).getEncoded());
        } finally {
            spec.clearPassword();
        }
    }
}