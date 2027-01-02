
package DAO;

import Database.MySQLConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDAO {

    private final MySQLConnection mySQL = new MySQLConnection();

    public boolean createPendingPayment(
            int bookingId,
            int customerId,
            String sessionId,
            BigDecimal amount,
            String currency) {

        String sql = "INSERT INTO payments "
                + "(booking_id, customer_id, stripe_checkout_session_id, "
                + "amount, currency, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, customerId);
                ps.setString(3, sessionId);
                ps.setBigDecimal(4, amount);
                ps.setString(5, currency.toUpperCase());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error saving payment: " + e.getMessage());
            return false;
        }
    }

    public boolean updatePaymentStatus(
            String sessionId,
            String paymentIntentId,
            String status) {

        if (!status.equals("PAID")
                && !status.equals("FAILED")
                && !status.equals("EXPIRED")) {
            return false;
        }

        String sql = "UPDATE payments "
                + "SET payment_status = ?, stripe_payment_intent_id = ? "
                + "WHERE stripe_checkout_session_id = ?";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setString(2, paymentIntentId);
                ps.setString(3, sessionId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating payment: " + e.getMessage());
            return false;
        }
    }
    
    public String getPendingSessionId(int bookingId, int customerId) {

        String sql = "SELECT stripe_checkout_session_id FROM payments "
                + "WHERE booking_id = ? AND customer_id = ? "
                + "AND payment_status = 'PENDING' "
                + "ORDER BY created_at DESC LIMIT 1";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, customerId);

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("stripe_checkout_session_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving pending payment: " + e.getMessage());
        }

        return null;
    }
    
        public String getLatestPaymentStatus(int bookingId, int customerId) {

        String sql = "SELECT payment_status FROM payments "
                + "WHERE booking_id = ? AND customer_id = ? "
                + "ORDER BY created_at DESC LIMIT 1";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, customerId);

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("payment_status");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving payment status: " + e.getMessage());
        }

        return null;
    }
}

