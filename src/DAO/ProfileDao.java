package DAO;

import Database.MySqlConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.*;
import java.util.Locale;

public final class ProfileDao {
    public record Profile(String first, String last, String email, String phone,
                          String birth, String language, byte[] photo) {}
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private Connection connection() throws SQLException {
        Connection c = new MySqlConnection().openConnection();
        if (c == null) throw new SQLException("Database unavailable");
        return c;
    }
    public Profile load(int id) throws SQLException {
        String sql = """
            SELECT u.username,u.email,p.first_name,p.last_name,p.phone,p.birth_date,p.language_name,p.photo
            FROM users u LEFT JOIN customer_profiles p ON p.user_id=u.id
            WHERE u.id=? AND NOT EXISTS (SELECT 1 FROM provider_accounts a WHERE a.user_id=u.id)
            """;
        try (var c=connection(); var p=c.prepareStatement(sql)) {
            p.setInt(1,id);
            try (var r=p.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Customer account unavailable. Please sign in again.");
                if (r.getString("first_name")==null) {
                    String[] parts=r.getString("username").strip().split("\\s+",2);
                    return new Profile(parts[0],parts.length==2?parts[1]:"",r.getString("email"),"","","",null);
                }
                LocalDate birth=r.getObject("birth_date",LocalDate.class);
                return new Profile(r.getString("first_name"),r.getString("last_name"),r.getString("email"),
                    r.getString("phone"),birth==null?"":DATE.format(birth),r.getString("language_name"),r.getBytes("photo"));
            }
        }
    }
    public void save(int id, Profile value) throws SQLException {
        if (value.first().isBlank() || value.first().length()>120 || value.last().length()>120
                || !value.first().matches(".*\\p{L}.*") || value.first().contains("<") || value.last().contains("<"))
            throw new IllegalArgumentException("Check your name. Each part can have up to 120 characters.");
        String email=value.email().toLowerCase(Locale.ROOT);
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || email.length()>254)
            throw new IllegalArgumentException("Enter a valid email address.");
        if (!value.phone().isEmpty()) {
            var phones = com.google.i18n.phonenumbers.PhoneNumberUtil.getInstance();
            String error = "Check the phone digits. Use a Nepal number or include +country code.";
            if (!value.phone().matches("\\+?[0-9 ()-]{7,29}")) throw new IllegalArgumentException(error);
            try {
                if (!phones.isValidNumber(phones.parse(value.phone(), "NP")))
                    throw new IllegalArgumentException(error);
            } catch (com.google.i18n.phonenumbers.NumberParseException ex) {
                throw new IllegalArgumentException(error);
            }
        }
        if (value.language().length()>80 || (!value.language().isEmpty() && !value.language().matches(".*\\p{L}.*")))
            throw new IllegalArgumentException("Check your preferred language.");
        LocalDate birth=null;
        if (!value.birth().isEmpty()) {
            try { birth=LocalDate.parse(value.birth(),DATE); }
            catch (DateTimeParseException ex) { throw new IllegalArgumentException("Use a real date in DD/MM/YYYY format."); }
            if (birth.isAfter(LocalDate.now()) || birth.getYear()<1000)
                throw new IllegalArgumentException("Enter a valid date of birth that is not in the future.");
        }
        try (var c=connection()) {
            c.setAutoCommit(false);
            try {
                try (var check=c.prepareStatement("SELECT id FROM users WHERE id=? AND NOT EXISTS (SELECT 1 FROM provider_accounts WHERE user_id=?) FOR UPDATE")) {
                    check.setInt(1,id); check.setInt(2,id);
                    try (var r=check.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Customer account no longer available.");
                    }
                }
                try (var check=c.prepareStatement("SELECT id FROM users WHERE LOWER(email)=? AND id<>?")) {
                    check.setString(1,email); check.setInt(2,id);
                    try (var r=check.executeQuery()) {
                        if (r.next()) throw new IllegalArgumentException("This email is already registered.");
                    }
                }
                try (var p=c.prepareStatement("UPDATE users SET username=?,email=? WHERE id=?")) {
                    p.setString(1,(value.first()+" "+value.last()).strip()); p.setString(2,email); p.setInt(3,id);
                    p.executeUpdate();
                }
                String sql="""
                    INSERT INTO customer_profiles(first_name,last_name,phone,birth_date,language_name,photo,user_id)
                    VALUES(?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE first_name=?,last_name=?,phone=?,birth_date=?,language_name=?,photo=?
                    """;
                try (var p=c.prepareStatement(sql)) {
                    for (int offset:new int[]{0,7}) {
                        p.setString(offset+1,value.first()); p.setString(offset+2,value.last());
                        p.setString(offset+3,value.phone()); p.setObject(offset+4,birth);
                        p.setString(offset+5,value.language()); p.setBytes(offset+6,value.photo());
                    }
                    p.setInt(7,id); p.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                if (ex instanceof SQLException sql && ("23505".equals(sql.getSQLState()) || sql.getErrorCode()==1062))
                    throw new IllegalArgumentException("This email is already registered.");
                throw ex;
            }
        }
    }
}