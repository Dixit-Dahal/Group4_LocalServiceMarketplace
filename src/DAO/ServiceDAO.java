/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Database.MySQLConnection;
import model.ServiceData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author shresthashreejen
 */
public class ServiceDAO {
    private final MySQLConnection mySQL = new MySQLConnection();

    // Retrieves all active services.
    public List<ServiceData> getActiveServices() {

        String sql = "SELECT service_id, provider_id, "
                + "service_title, service_description, "
                + "service_category, service_price, "
                + "service_image, status, category_id "
                + "FROM services "
                + "WHERE status = 'Active'";

        return executeServiceQuery(sql, null);
    }

    // Searches active services using a keyword.
    public List<ServiceData> searchServices(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveServices();
        }

        String sql = "SELECT service_id, provider_id, "
                + "service_title, service_description, "
                + "service_category, service_price, "
                + "service_image, status, category_id "
                + "FROM services "
                + "WHERE status = 'Active' "
                + "AND (LOWER(service_title) LIKE LOWER(?) "
                + "OR LOWER(service_description) LIKE LOWER(?) "
                + "OR LOWER(service_category) LIKE LOWER(?))";

        String searchKeyword = "%" + keyword.trim() + "%";

        return executeServiceQuery(sql, searchKeyword);
    }

    // Executes SQL and converts database records into ServiceData objects.
    private List<ServiceData> executeServiceQuery(
            String sql, String searchKeyword) {

        List<ServiceData> services = new ArrayList<>();

        Connection con = null;
        PreparedStatement pstm = null;
        ResultSet rs = null;

        try {

            con = mySQL.openConnection();

            pstm = con.prepareStatement(sql);

            // Set search parameters when performing keyword search.
            if (searchKeyword != null) {
                pstm.setString(1, searchKeyword);
                pstm.setString(2, searchKeyword);
                pstm.setString(3, searchKeyword);
            }

            rs = pstm.executeQuery();

            while (rs.next()) {

                ServiceData service = new ServiceData();

                service.setServiceId(
                        rs.getInt("service_id"));

                service.setProviderId(
                        rs.getInt("provider_id"));

                service.setTitle(
                        rs.getString("service_title"));

                service.setDescription(
                        rs.getString("service_description"));

                service.setCategory(
                        rs.getString("service_category"));

                service.setPrice(
                        rs.getBigDecimal("service_price"));

                service.setImagePath(
                        rs.getString("service_image"));

                service.setStatus(
                        rs.getString("status"));

                int categoryId = rs.getInt("category_id");

                if (rs.wasNull()) {
                    categoryId = 0;
                }

                service.setCategoryId(categoryId);

                services.add(service);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error retrieving services: " + e.getMessage());

        } finally {

            // Close resources in reverse order.
            try {

                if (rs != null) rs.close();

                if (pstm != null) pstm.close();

            } catch (SQLException e) {

                System.out.println(
                        "Error closing query resources: " + e.getMessage());
            }

            mySQL.closeConnection(con);
        }

        return services;
    }
}
