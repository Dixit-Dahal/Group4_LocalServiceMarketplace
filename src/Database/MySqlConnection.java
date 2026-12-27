package Database;

import java.sql.*;
import javax.swing.*;

/** Connect only to the local Setyu schema. Interactive credentials last for this JVM. */
public class MySqlConnection implements DatabaseConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/localservicemarketplace?connectTimeout=5000";
    private static volatile Login session;
    private record Login(String user, String password) {
        @Override public String toString() { return "Local MySQL session"; }
    }

    private static Login prompt() throws SQLException {
        if (!SwingUtilities.isEventDispatchThread() || java.awt.GraphicsEnvironment.isHeadless())
            throw new SQLException("MySQL login required", "28000");
        JTextField user = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        Object[] fields = {"Connect to localservicemarketplace on localhost:3306.",
                "Use your MySQL Workbench connection credentials, not a Setyu account.",
                "MySQL username", user, "MySQL password", password};
        int result = JOptionPane.showConfirmDialog(null, fields, "Setyu | Local MySQL sign-in",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        char[] secret = password.getPassword();
        password.setText("");
        try {
            if (result != JOptionPane.OK_OPTION || user.getText().isBlank())
                throw new SQLException("MySQL sign-in cancelled", "HY008");
            return new Login(user.getText().strip(), new String(secret));
        } finally {
            java.util.Arrays.fill(secret, '\0');
        }
    }

    public Connection connect() throws SQLException {
        if (Boolean.getBoolean("setyu.test.memory"))
            return DriverManager.getConnection("jdbc:h2:mem:setyu;MODE=MySQL;DB_CLOSE_DELAY=-1");
        Login login = session;
        if (login == null) {
            String user = System.getenv("SETYU_DB_USER");
            String password = System.getenv("SETYU_DB_PASSWORD");
            login = user != null && !user.isBlank() && password != null
                    ? new Login(user, password) : prompt();
        }
        try {
            Connection db = DriverManager.getConnection(URL, login.user(), login.password());
            session = login;
            return db;
        } catch (SQLException e) {
            if ("28000".equals(e.getSQLState())) session = null;
            throw e;
        }
    }

    public static String explain(SQLException e) {
        if ("HY008".equals(e.getSQLState())) return "MySQL sign-in cancelled. Please try again.";
        if ("28000".equals(e.getSQLState())) return "MySQL rejected the login. Check the local Workbench username and password.";
        return switch (e.getErrorCode()) {
            case 1044, 1142 -> "This MySQL account lacks permission for localservicemarketplace.";
            case 1049 -> "The localservicemarketplace database is missing on localhost:3306.";
            case 1146, 1054, 1406 -> "Check the users and provider_accounts tables in localservicemarketplace.";
            default -> "Database operation failed. Check MySQL on localhost:3306 (SQL code " + e.getErrorCode() + ").";
        };
    }

    @Override public Connection openConnection() {
        try { return connect(); }
        catch (SQLException e) { return null; }
    }

    @Override public void closeConnection(Connection connection) {
        if (connection == null) return;
        try { connection.close(); }
        catch (SQLException ignored) { /* Nothing further to close. */ }
    }
}