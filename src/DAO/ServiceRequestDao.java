/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package DAO;

import Database.MySqlConnection;
import model.ServiceRequestModel;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ServiceRequestDao {

    private final MySqlConnection mysql = new MySqlConnection();

    // INSERT a new service request
    public boolean insertRequest(ServiceRequestModel request) {

        String sql = "INSERT INTO service_requests "
                + "(user_id, category, title, description, preferred_date, "
                + "time_window, location, status) "
                + "SELECT ?, ?, ?, ?, ?, ?, ?, ? FROM users u WHERE u.id=? AND NOT EXISTS (SELECT 1 FROM provider_accounts a WHERE a.user_id=u.id)";

        Connection conn = mysql.openConnection();

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            if (request.getUserId() > 0) {
                ps.setInt(1, request.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setString(2, request.getCategory());
            ps.setString(3, request.getTitle());
            ps.setString(4, request.getDescription());

            if (request.getPreferredDate() != null) {
                ps.setDate(5, Date.valueOf(request.getPreferredDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }

            ps.setString(6, request.getTimeWindow());
            ps.setString(7, request.getLocation());
            ps.setString(8, "Pending");
            ps.setInt(9, request.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            mysql.closeConnection(conn);
        }
    }

    // SELECT all service requests (newest first)
    public List<ServiceRequestModel> getAllRequests() {

        List<ServiceRequestModel> list = new ArrayList<>();

        String sql = "SELECT * FROM service_requests "
                + "ORDER BY created_at DESC";

        Connection conn = mysql.openConnection();

        if (conn == null) {
            return list;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ServiceRequestModel r = new ServiceRequestModel();

                r.setId(rs.getInt("id"));
                r.setUserId(rs.getInt("user_id"));
                r.setCategory(rs.getString("category"));
                r.setTitle(rs.getString("title"));
                r.setDescription(rs.getString("description"));

                Date date = rs.getDate("preferred_date");

                if (date != null) {
                    r.setPreferredDate(date.toLocalDate());
                }

                r.setTimeWindow(rs.getString("time_window"));
                r.setLocation(rs.getString("location"));
                r.setStatus(rs.getString("status"));

                Timestamp created = rs.getTimestamp("created_at");

                if (created != null) {
                    r.setCreatedAt(created.toLocalDateTime());
                }

                list.add(r);
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            mysql.closeConnection(conn);
        }

        return list;
    }
}
