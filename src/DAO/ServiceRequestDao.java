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
import java.sql.SQLException;

public class ServiceRequestDao {

    private final MySqlConnection mysql = new MySqlConnection();

    // INSERT a new service request
    public boolean insertRequest(ServiceRequestModel request) throws SQLException {

        String sql = "INSERT INTO service_requests "
                + "(user_id, category, title, description, preferred_date, "
                + "time_window, location, status) "
                + "SELECT ?, ?, ?, ?, ?, ?, ?, ? FROM users u WHERE u.id=? AND EXISTS (SELECT 1 FROM market_categories WHERE label=?) AND NOT EXISTS (SELECT 1 FROM provider_accounts a WHERE a.user_id=u.id)";

        try (Connection conn = mysql.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, request.getUserId());
            ps.setString(2, request.getCategory());
            ps.setString(3, request.getTitle());
            ps.setString(4, request.getDescription());

            ps.setDate(5, Date.valueOf(request.getPreferredDate()));
            ps.setString(6, request.getTimeWindow());
            ps.setString(7, request.getLocation());
            ps.setString(8, "Pending");
            ps.setInt(9, request.getUserId());
            ps.setString(10, request.getCategory());

            return ps.executeUpdate() > 0;

        }
    }
}
