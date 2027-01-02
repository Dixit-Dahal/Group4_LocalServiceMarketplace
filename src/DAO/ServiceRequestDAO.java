/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Database.MySQLConnection;
import model.ServiceRequest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Kael
 */
/**
 *
 * @author Kael
 */
public class ServiceRequestDAO {

    private final MySQLConnection mySQL = new MySQLConnection();
    
    public int createBooking(
            int customerId,
            int providerId,
            int categoryId,
            String serviceName,
            String description,
            BigDecimal budget,
            String location,
            java.sql.Date preferredDate,
            java.sql.Time preferredTime) {

        String sql = "INSERT INTO service_requests "
                + "(customer_id, category_id, service_name, description, "
                + "budget, location, preferred_date, preferred_time, "
                + "status, accepted_provider_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'OPEN', ?)";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return 0;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, customerId);
                ps.setInt(2, categoryId);
                ps.setString(3, serviceName);
                ps.setString(4, description);

                if (budget != null) {
                    ps.setBigDecimal(5, budget);
                } else {
                    ps.setNull(5, Types.DECIMAL);
                }

                ps.setString(6, location);

                if (preferredDate != null) {
                    ps.setDate(7, preferredDate);
                } else {
                    ps.setNull(7, Types.DATE);
                }

                if (preferredTime != null) {
                    ps.setTime(8, preferredTime);
                } else {
                    ps.setNull(8, Types.TIME);
                }

                ps.setInt(9, providerId);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    return 0;
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error creating booking: " + e.getMessage());
        }

        return 0;
    }
    
    // Retrieves all bookings assigned to a provider.
    public List<ServiceRequest> getAllBookingsByProviderId(int providerId) {

        String sql = "SELECT sr.request_id, sr.customer_id, "
                + "sr.accepted_provider_id, u.full_name, "
                + "sr.service_name, sr.description, sr.location, "
                + "sr.preferred_date, sr.preferred_time, "
                + "sr.status, sr.agreed_price "
                + "FROM service_requests sr "
                + "JOIN users u ON sr.customer_id = u.user_id "
                + "WHERE sr.accepted_provider_id = ? "
                + "AND sr.status IN ('OPEN', 'ACCEPTED', 'COMPLETED', 'CANCELLED') "
                + "ORDER BY sr.created_at DESC";

        return getBookings(sql, providerId);
    }

    // Retrieves active bookings.
    public List<ServiceRequest> getConfirmedBookingsByProviderId(int providerId) {

        String sql = "SELECT sr.request_id, sr.customer_id, "
                + "sr.accepted_provider_id, u.full_name, "
                + "sr.service_name, sr.description, sr.location, "
                + "sr.preferred_date, sr.preferred_time, "
                + "sr.status, sr.agreed_price "
                + "FROM service_requests sr "
                + "JOIN users u ON sr.customer_id = u.user_id "
                + "WHERE sr.accepted_provider_id = ? "
                + "AND sr.status = 'ACCEPTED'";

        return getBookings(sql, providerId);
    }

    // Retrieves completed bookings.
    public List<ServiceRequest> getCompletedBookingsByProviderId(int providerId) {

        String sql = "SELECT sr.request_id, sr.customer_id, "
                + "sr.accepted_provider_id, u.full_name, "
                + "sr.service_name, sr.description, sr.location, "
                + "sr.preferred_date, sr.preferred_time, "
                + "sr.status, sr.agreed_price "
                + "FROM service_requests sr "
                + "JOIN users u ON sr.customer_id = u.user_id "
                + "WHERE sr.accepted_provider_id = ? "
                + "AND sr.status = 'COMPLETED'";

        return getBookings(sql, providerId);
    }

    // Retrieves cancelled bookings.
    public List<ServiceRequest> getCancelledBookingsByProviderId(int providerId) {

        String sql = "SELECT sr.request_id, sr.customer_id, "
                + "sr.accepted_provider_id, u.full_name, "
                + "sr.service_name, sr.description, sr.location, "
                + "sr.preferred_date, sr.preferred_time, "
                + "sr.status, sr.agreed_price "
                + "FROM service_requests sr "
                + "JOIN users u ON sr.customer_id = u.user_id "
                + "WHERE sr.accepted_provider_id = ? "
                + "AND sr.status = 'CANCELLED'";

        return getBookings(sql, providerId);
    }

    // Shared method for retrieving booking records.
    private List<ServiceRequest> getBookings(String sql, int providerId) {

        List<ServiceRequest> requests = new ArrayList<>();

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return requests;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, providerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    while (rs.next()) {

                        ServiceRequest request = new ServiceRequest();

                        request.setRequestId(rs.getInt("request_id"));
                        request.setCustomerId(rs.getInt("customer_id"));
                        request.setProviderId(rs.getInt("accepted_provider_id"));
                        request.setCustomerName(rs.getString("full_name"));
                        request.setServiceName(rs.getString("service_name"));
                        request.setDescription(rs.getString("description"));
                        request.setLocation(rs.getString("location"));
                        request.setPreferredDate(rs.getDate("preferred_date"));
                        request.setPreferredTime(rs.getTime("preferred_time"));
                        request.setStatus(rs.getString("status"));
                        request.setAgreedPrice(rs.getBigDecimal("agreed_price"));

                        requests.add(request);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving bookings: " + e.getMessage());
        }

        return requests;
    }

    // Counts completed bookings.
    public int getCompletedBookingCount(int providerId) {

        String sql = "SELECT COUNT(*) FROM service_requests "
                + "WHERE accepted_provider_id = ? AND status = 'COMPLETED'";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return 0;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, providerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error counting completed bookings: " + e.getMessage());
        }

        return 0;
    }

    // Calculates total earnings from completed bookings.
    public BigDecimal getTotalEarnings(int providerId) {

        String sql = "SELECT COALESCE(SUM(agreed_price), 0) "
                + "FROM service_requests "
                + "WHERE accepted_provider_id = ? AND status = 'COMPLETED'";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return BigDecimal.ZERO;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, providerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    if (rs.next()) {
                        return rs.getBigDecimal(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating earnings: " + e.getMessage());
        }

        return BigDecimal.ZERO;
    }

    // Retrieves booking counts for the pie chart.
    public Map<String, Integer> getBookingStatusCounts(int providerId) {

        Map<String, Integer> statusCounts = new LinkedHashMap<>();

        statusCounts.put("Active", 0);
        statusCounts.put("Completed", 0);
        statusCounts.put("Cancelled", 0);

        String sql = "SELECT status, COUNT(*) AS total "
                + "FROM service_requests "
                + "WHERE accepted_provider_id = ? "
                + "AND status IN ('ACCEPTED', 'COMPLETED', 'CANCELLED') "
                + "GROUP BY status";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return statusCounts;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, providerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    while (rs.next()) {

                        String status = rs.getString("status");
                        int total = rs.getInt("total");

                        switch (status) {
                            case "ACCEPTED":
                                statusCounts.put("Active", total);
                                break;

                            case "COMPLETED":
                                statusCounts.put("Completed", total);
                                break;

                            case "CANCELLED":
                                statusCounts.put("Cancelled", total);
                                break;
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving booking status counts: " + e.getMessage());
        }

        return statusCounts;
    }

    // Retrieves completed booking counts grouped by booking request month.
    public Map<String, Integer> getCompletedBookingsByMonth(int providerId) {

        Map<String, Integer> monthlyCounts = new LinkedHashMap<>();

        String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') AS booking_month, "
                + "COUNT(*) AS total "
                + "FROM service_requests "
                + "WHERE accepted_provider_id = ? "
                + "AND status = 'COMPLETED' "
                + "GROUP BY DATE_FORMAT(created_at, '%Y-%m') "
                + "ORDER BY booking_month ASC";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return monthlyCounts;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, providerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    while (rs.next()) {

                        String month = rs.getString("booking_month");
                        int total = rs.getInt("total");

                        monthlyCounts.put(month, total);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving monthly booking counts: " + e.getMessage());
        }

        return monthlyCounts;
    }

    // Marks a confirmed booking as completed.
    // Only the assigned provider can complete it.
    public boolean completeBooking(int requestId, int providerId) {

        String sql = "UPDATE service_requests "
                + "SET status = 'COMPLETED' "
                + "WHERE request_id = ? "
                + "AND accepted_provider_id = ? "
                + "AND status = 'ACCEPTED'";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, requestId);
                pstm.setInt(2, providerId);

                return pstm.executeUpdate() == 1;
            }

        } catch (SQLException e) {
            System.out.println("Error completing booking: " + e.getMessage());
        }

        return false;
    }
    
    // Accepts an open booking assigned to this provider.
    public boolean acceptBooking(int requestId, int providerId) {

        String sql = "UPDATE service_requests "
                + "SET status = 'ACCEPTED' "
                + "WHERE request_id = ? "
                + "AND accepted_provider_id = ? "
                + "AND status = 'OPEN'";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, requestId);
                pstm.setInt(2, providerId);

                return pstm.executeUpdate() == 1;
            }

        } catch (SQLException e) {
            System.out.println("Error accepting booking: " + e.getMessage());
        }

        return false;
    }


    // Retrieves all bookings belonging to a customer.
    public List<ServiceRequest> getCustomerBookings(int customerId) {

        List<ServiceRequest> requests = new ArrayList<>();

        String sql = "SELECT sr.request_id, sr.customer_id, "
                + "sr.accepted_provider_id, p.full_name AS provider_name, "
                + "sr.service_name, sr.description, sr.location, "
                + "sr.preferred_date, sr.preferred_time, "
                + "sr.status, sr.agreed_price "
                + "FROM service_requests sr "
                + "LEFT JOIN users p "
                + "ON sr.accepted_provider_id = p.user_id "
                + "WHERE sr.customer_id = ? "
                + "ORDER BY sr.created_at DESC";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return requests;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, customerId);

                try (ResultSet rs = pstm.executeQuery()) {

                    while (rs.next()) {

                        ServiceRequest request = new ServiceRequest();

                        request.setRequestId(rs.getInt("request_id"));
                        request.setCustomerId(rs.getInt("customer_id"));
                        request.setProviderId(
                                rs.getInt("accepted_provider_id")
                        );
                        request.setProviderName(
                                rs.getString("provider_name")
                        );
                        request.setServiceName(rs.getString("service_name"));
                        request.setDescription(rs.getString("description"));
                        request.setLocation(rs.getString("location"));
                        request.setPreferredDate(
                                rs.getDate("preferred_date")
                        );
                        request.setPreferredTime(
                                rs.getTime("preferred_time")
                        );
                        request.setStatus(rs.getString("status"));
                        request.setAgreedPrice(
                                rs.getBigDecimal("agreed_price")
                        );

                        requests.add(request);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error retrieving customer bookings: " + e.getMessage()
            );
        }

        return requests;
    }


    // Cancels an accepted booking belonging to a customer.
    public boolean cancelCustomerBooking(int requestId, int customerId) {

        String sql = "UPDATE service_requests "
                + "SET status = 'CANCELLED' "
                + "WHERE request_id = ? "
                + "AND customer_id = ? "
                + "AND status = 'ACCEPTED'";

        try (Connection con = mySQL.openConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement pstm = con.prepareStatement(sql)) {

                pstm.setInt(1, requestId);
                pstm.setInt(2, customerId);

                return pstm.executeUpdate() == 1;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error cancelling customer booking: " + e.getMessage()
            );
        }

        return false;
    }
}
