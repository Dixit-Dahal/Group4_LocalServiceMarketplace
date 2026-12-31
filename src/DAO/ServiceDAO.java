package DAO;

import Database.MySQLConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ServiceData;

public class ServiceDAO {

    private final MySQLConnection mySQL = new MySQLConnection();

    private static final String SELECT_ACTIVE = "SELECT service_id, provider_id, "
            + "service_title, service_description, service_category, "
            + "service_price, service_image, status, category_id "
            + "FROM services WHERE status = 'Active'";

    // Retrieves all active services.
    public List<ServiceData> getActiveServices() {
        return executeServiceQuery(SELECT_ACTIVE, null);
    }

    // Searches active services using a keyword.
    public List<ServiceData> searchServices(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveServices();
        }
        String sql = SELECT_ACTIVE
                + " AND (LOWER(service_title) LIKE LOWER(?) "
                + "OR LOWER(service_description) LIKE LOWER(?) "
                + "OR LOWER(service_category) LIKE LOWER(?))";
        return executeServiceQuery(sql, "%" + keyword.trim() + "%");
    }

    // Searches by keyword, then keeps services within the price range.
    public List<ServiceData> searchAndFilter(
            String keyword, BigDecimal minPrice, BigDecimal maxPrice) {
        List<ServiceData> services = searchServices(keyword);
        services.removeIf(s -> s.getPrice().compareTo(minPrice) < 0
                || s.getPrice().compareTo(maxPrice) > 0);
        return services;
    }

    // Gets category names for the filter buttons.
    public List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        Connection con = mySQL.openConnection();
        String sql = "SELECT category_name FROM categories ORDER BY category_id";

        try (PreparedStatement pst = con.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            System.out.println("Error loading categories: " + e.getMessage());
        } finally {
            mySQL.closeConnection(con);
        }
        return names;
    }

    // Runs a query and converts each row into a ServiceData object.
    private List<ServiceData> executeServiceQuery(String sql, String keyword) {
        List<ServiceData> services = new ArrayList<>();
        Connection con = mySQL.openConnection();

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            if (keyword != null) {
                pst.setString(1, keyword);
                pst.setString(2, keyword);
                pst.setString(3, keyword);
            }
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ServiceData service = new ServiceData();
                    service.setServiceId(rs.getInt("service_id"));
                    service.setProviderId(rs.getInt("provider_id"));
                    service.setTitle(rs.getString("service_title"));
                    service.setDescription(rs.getString("service_description"));
                    service.setCategory(rs.getString("service_category"));
                    service.setPrice(rs.getBigDecimal("service_price"));
                    service.setImagePath(rs.getString("service_image"));
                    service.setStatus(rs.getString("status"));
                    service.setCategoryId(rs.getInt("category_id")); // NULL gives 0
                    services.add(service);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving services: " + e.getMessage());
        } finally {
            mySQL.closeConnection(con);
        }
        return services;
    }
}