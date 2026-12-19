/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Database.DatabaseConnection;
import Database.MySQLConnection;
import model.ServiceData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author asus
 */
public class ServiceDAO {
    private final DatabaseConnection dbConnection;

    public ServiceDAO() {
        this.dbConnection = new MySQLConnection();
    }

    public boolean addService(ServiceData service) {

        String sql = "INSERT INTO services "
                + "(provider_id, service_title, service_description, "
                + "service_category, service_price, service_image, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return false;
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(sql,
                             PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, service.getProviderId());
            statement.setString(2, service.getServiceTitle());
            statement.setString(3, service.getServiceDescription());
            statement.setString(4, service.getServiceCategory());
            statement.setBigDecimal(5,
                    BigDecimal.valueOf(service.getServicePrice()));
            statement.setString(6, service.getServiceImage());
            statement.setString(7, service.getStatus());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted > 0) {

                try (ResultSet generatedKeys =
                             statement.getGeneratedKeys()) {

                    if (generatedKeys.next()) {
                        service.setServiceId(
                                generatedKeys.getInt(1));
                    }
                }

                System.out.println("Service added successfully.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error adding service: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }
    
    public List<ServiceData> getServicesByProvider(int providerId) {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT * FROM services "
                   + "WHERE provider_id = ? "
                   + "ORDER BY created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return services;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, providerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    ServiceData service = new ServiceData(
                            resultSet.getInt("service_id"),
                            resultSet.getInt("provider_id"),
                            resultSet.getString("service_title"),
                            resultSet.getString("service_description"),
                            resultSet.getString("service_category"),
                            resultSet.getDouble("service_price"),
                            resultSet.getString("service_image"),
                            resultSet.getString("status")
                    );

                    services.add(service);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving services: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }
    
    public boolean updateService(ServiceData service) {

        String sql = "UPDATE services SET "
                   + "service_title = ?, "
                   + "service_description = ?, "
                   + "service_category = ?, "
                   + "service_price = ?, "
                   + "service_image = ?, "
                   + "status = ? "
                   + "WHERE service_id = ? AND provider_id = ?";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, service.getServiceTitle());
            statement.setString(2, service.getServiceDescription());
            statement.setString(3, service.getServiceCategory());
            statement.setBigDecimal(4,
                    BigDecimal.valueOf(service.getServicePrice()));
            statement.setString(5, service.getServiceImage());
            statement.setString(6, service.getStatus());
            statement.setInt(7, service.getServiceId());
            statement.setInt(8, service.getProviderId());

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Service updated successfully.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error updating service: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }
    
    public boolean deleteService(int serviceId, int providerId) {

        String sql = "DELETE FROM services "
                   + "WHERE service_id = ? AND provider_id = ?";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, serviceId);
            statement.setInt(2, providerId);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("Service deleted successfully.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting service: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }
    
    public List<ServiceData> searchServices(int providerId, String keyword, String status) {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT * FROM services "
                    + "WHERE provider_id = ? "
                    + "AND service_title LIKE ? "
                    + "AND (? = 'All' OR status = ?) "
                    + "ORDER BY "
                    + "CASE WHEN LOWER(service_title) = LOWER(?) "
                    + "THEN 0 ELSE 1 END, "
                    + "created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return services;
        }

        // Handle empty search and default status.
        if (keyword == null) {
            keyword = "";
        }

        if (status == null || status.isBlank()) {
            status = "All";
        }

        try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, providerId);
            statement.setString(2, "%" + keyword.trim() + "%");
            statement.setString(3, status);
            statement.setString(4, status);
            statement.setString(5, keyword.trim());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    ServiceData service = new ServiceData(
                            resultSet.getInt("service_id"),
                            resultSet.getInt("provider_id"),
                            resultSet.getString("service_title"),
                            resultSet.getString("service_description"),
                            resultSet.getString("service_category"),
                            resultSet.getDouble("service_price"),
                            resultSet.getString("service_image"),
                            resultSet.getString("status")
                    );

                    services.add(service);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error searching services: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }
}
