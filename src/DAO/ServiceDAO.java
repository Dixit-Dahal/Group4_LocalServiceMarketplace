
package DAO;

import Database.DatabaseConnection;
import Database.MySQLConnection;
import model.ServiceData;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    private final DatabaseConnection dbConnection;

    public ServiceDAO() {
        this.dbConnection = new MySQLConnection();
    }

    // Add a new service
    public boolean addService(ServiceData service) {

        String sql = "INSERT INTO services "
                + "(provider_id, service_title, service_description, "
                + "service_category, category_id, service_price, "
                + "service_image, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, service.getProviderId());
            statement.setString(2, service.getServiceTitle());
            statement.setString(3, service.getServiceDescription());
            statement.setString(4, service.getServiceCategory());

            if (service.getCategoryId() != null) {
                statement.setInt(5, service.getCategoryId());
            } else {
                statement.setNull(5, java.sql.Types.INTEGER);
            }

            statement.setBigDecimal(
                    6, BigDecimal.valueOf(service.getServicePrice()));

            statement.setString(7, service.getServiceImage());
            statement.setString(8, service.getStatus());

            int rows = statement.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        service.setServiceId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error adding service: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }

    // Get services belonging to a specific provider
    public List<ServiceData> getServicesByProvider(int providerId) {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT * FROM services "
                + "WHERE provider_id = ? "
                + "ORDER BY created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return services;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, providerId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    services.add(mapService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving provider services: "
                    + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }

    // Update an existing service
    public boolean updateService(ServiceData service) {

        String sql = "UPDATE services SET "
                + "service_title = ?, "
                + "service_description = ?, "
                + "service_category = ?, "
                + "category_id = ?, "
                + "service_price = ?, "
                + "service_image = ?, "
                + "status = ? "
                + "WHERE service_id = ? AND provider_id = ?";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, service.getServiceTitle());
            statement.setString(2, service.getServiceDescription());
            statement.setString(3, service.getServiceCategory());

            if (service.getCategoryId() != null) {
                statement.setInt(4, service.getCategoryId());
            } else {
                statement.setNull(4, java.sql.Types.INTEGER);
            }

            statement.setBigDecimal(
                    5, BigDecimal.valueOf(service.getServicePrice()));

            statement.setString(6, service.getServiceImage());
            statement.setString(7, service.getStatus());
            statement.setInt(8, service.getServiceId());
            statement.setInt(9, service.getProviderId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating service: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }

    // Delete a service belonging to a provider
    public boolean deleteService(int serviceId, int providerId) {

        String sql = "DELETE FROM services "
                + "WHERE service_id = ? AND provider_id = ?";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, serviceId);
            statement.setInt(2, providerId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting service: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return false;
    }

    // Search services belonging to a provider
    public List<ServiceData> searchServices(
            int providerId, String keyword, String status) {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT * FROM services "
                + "WHERE provider_id = ? "
                + "AND service_title LIKE ? "
                + "AND (? = 'All' OR status = ?) "
                + "ORDER BY CASE WHEN LOWER(service_title) = LOWER(?) "
                + "THEN 0 ELSE 1 END, created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return services;
        }

        if (keyword == null) {
            keyword = "";
        }

        if (status == null || status.isBlank()) {
            status = "All";
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, providerId);
            statement.setString(2, "%" + keyword.trim() + "%");
            statement.setString(3, status);
            statement.setString(4, status);
            statement.setString(5, keyword.trim());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    services.add(mapService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching provider services: "
                    + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }

    // Get all active services with their review ratings
    public List<ServiceData> getAllActiveServices() {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT s.*, "
                + "COALESCE(r.average_rating, 0) AS average_rating, "
                + "COALESCE(r.review_count, 0) AS review_count "
                + "FROM services s "
                + "LEFT JOIN ( "
                + "SELECT service_id, AVG(rating) AS average_rating, "
                + "COUNT(*) AS review_count "
                + "FROM reviews GROUP BY service_id "
                + ") r ON s.service_id = r.service_id "
                + "WHERE s.status = 'Active' "
                + "ORDER BY s.created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return services;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                ServiceData service = mapService(rs);

                service.setAverageRating(rs.getDouble("average_rating"));
                service.setReviewCount(rs.getInt("review_count"));

                services.add(service);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving active services: "
                    + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }

    // Get active services by category
    public List<ServiceData> getActiveServicesByCategory(int categoryId) {

        List<ServiceData> services = new ArrayList<>();

        String sql = "SELECT * FROM services "
                + "WHERE category_id = ? "
                + "AND status = 'Active' "
                + "ORDER BY created_at DESC";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return services;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    services.add(mapService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving category services: "
                    + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }

    // Get one active service by ID, including ratings
    public ServiceData getActiveServiceById(int serviceId) {

        String sql = "SELECT s.*, "
                + "COALESCE(r.average_rating, 0) AS average_rating, "
                + "COALESCE(r.review_count, 0) AS review_count "
                + "FROM services s "
                + "LEFT JOIN ( "
                + "SELECT service_id, AVG(rating) AS average_rating, "
                + "COUNT(*) AS review_count "
                + "FROM reviews GROUP BY service_id "
                + ") r ON s.service_id = r.service_id "
                + "WHERE s.service_id = ? AND s.status = 'Active'";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return null;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, serviceId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    ServiceData service = mapService(rs);

                    service.setAverageRating(
                            rs.getDouble("average_rating"));

                    service.setReviewCount(
                            rs.getInt("review_count"));

                    return service;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving service: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return null;
    }

    // Original functionality: get all active services
    public List<ServiceData> getActiveServices() {

        String sql = "SELECT * FROM services WHERE status = 'Active'";

        return executeServiceQuery(sql, null);
    }

    // Original functionality: search active services by keyword
    public List<ServiceData> searchServices(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveServices();
        }

        String sql = "SELECT * FROM services "
                + "WHERE status = 'Active' "
                + "AND (LOWER(service_title) LIKE LOWER(?) "
                + "OR LOWER(service_description) LIKE LOWER(?) "
                + "OR LOWER(service_category) LIKE LOWER(?))";

        return executeServiceQuery(sql, "%" + keyword.trim() + "%");
    }

    // Original functionality: filter active services by price
    public List<ServiceData> searchAndFilter(
            String keyword, BigDecimal minPrice, BigDecimal maxPrice) {

        List<ServiceData> services = searchServices(keyword);

        if (minPrice != null && maxPrice != null) {
            services.removeIf(service ->
                    service.getPrice().compareTo(minPrice) < 0
                    || service.getPrice().compareTo(maxPrice) > 0);
        }

        return services;
    }

    // Original functionality: get category names
    public List<String> getCategoryNames() {

        List<String> names = new ArrayList<>();

        String sql = "SELECT category_name FROM categories "
                + "ORDER BY category_id";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return names;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString("category_name"));
            }

        } catch (SQLException e) {
            System.out.println("Error loading categories: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return names;
    }

    // Shared query executor for original search functionality
    private List<ServiceData> executeServiceQuery(
            String sql, String keyword) {

        List<ServiceData> services = new ArrayList<>();

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            return services;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            if (keyword != null) {
                statement.setString(1, keyword);
                statement.setString(2, keyword);
                statement.setString(3, keyword);
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    services.add(mapService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving services: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(connection);
        }

        return services;
    }

    // Convert database result into ServiceData
    private ServiceData mapService(ResultSet rs) throws SQLException {

        ServiceData service = new ServiceData(
                rs.getInt("service_id"),
                rs.getInt("provider_id"),
                rs.getString("service_title"),
                rs.getString("service_description"),
                rs.getString("service_category"),
                rs.getDouble("service_price"),
                rs.getString("service_image"),
                rs.getString("status")
        );

        service.setCategoryId((Integer) rs.getObject("category_id"));

        return service;
    }
}
