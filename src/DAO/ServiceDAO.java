
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package DAO;

import database.MySQLConnection;
import model.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Kael
 */
public class ServiceDAO {

    private final MySQLConnection mySQL = new MySQLConnection();

    // Retrieves services using a provider's unique ID.
    public List<Service> getServicesByProviderId(int providerId) {

        String sql = "SELECT s.service_id, s.service_name, "
                + "c.category_name, s.price, s.description, "
                + "s.location, s.rating, s.is_featured, "
                + "s.provider_id, u.full_name "
                + "FROM services s "
                + "JOIN categories c ON s.category_id = c.category_id "
                + "JOIN users u ON s.provider_id = u.user_id "
                + "WHERE s.provider_id = ? AND s.is_active = 1";

        Connection con = null;
        PreparedStatement pstm = null;
        ResultSet rs = null;

        List<Service> services = new ArrayList<>();

        try {
            con = mySQL.openConnection();

            if (con == null) {
                return services;
            }

            pstm = con.prepareStatement(sql);

            pstm.setInt(1, providerId);

            rs = pstm.executeQuery();

            while (rs.next()) {

                Service service = new Service();

                service.setServiceId(rs.getInt("service_id"));
                service.setServiceName(rs.getString("service_name"));
                service.setCategory(rs.getString("category_name"));
                service.setPrice(rs.getDouble("price"));
                service.setDescription(rs.getString("description"));
                service.setLocation(rs.getString("location"));
                service.setRating(rs.getDouble("rating"));
                service.setFeatured(rs.getBoolean("is_featured"));
                service.setProviderId(rs.getInt("provider_id"));
                service.setProviderName(rs.getString("full_name"));

                services.add(service);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving provider services: " + e.getMessage());

        } finally {

            // Close resources in reverse order of creation.
            try {
                if (rs != null) rs.close();
                if (pstm != null) pstm.close();

            } catch (SQLException e) {
                System.out.println("Error closing query resources: " + e.getMessage());
            }

            mySQL.closeConnection(con);
        }

        return services;
    }
}
