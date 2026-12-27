/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Database.DatabaseConnection;
import Database.MySQLConnection;
import model.CategoryData;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author asus
 */
public class CategoryDAO {
    
    private final DatabaseConnection dbConnection = new MySQLConnection();

    public List<CategoryData> getAllParentCategories() {

        List<CategoryData> categories = new ArrayList<>();
        Connection connection = dbConnection.openConnection();

        try {
            String sql = "SELECT * FROM categories WHERE parent_category_id IS NULL ORDER BY category_name";

            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                categories.add(new CategoryData(
                    result.getInt("category_id"),
                    result.getString("category_name"),
                    result.getString("category_icon"),
                    (Integer) result.getObject("parent_category_id")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            dbConnection.closeConnection(connection);
        }

        return categories;
    }

    
    // Categories lookup by name
    public CategoryData getCategoryByName(String categoryName) {

        Connection connection = dbConnection.openConnection();

        try {
            String sql = "SELECT * FROM categories WHERE category_name = ?";

            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, categoryName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new CategoryData(
                        result.getInt("category_id"),
                        result.getString("category_name"),
                        result.getString("category_icon"),
                        (Integer) result.getObject("parent_category_id")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            dbConnection.closeConnection(connection);
        }

        return null;
    }
    
    // Get the Categories of Active Services
    public List<CategoryData> getCategoriesWithActiveServices() {

        List<CategoryData> categories = new ArrayList<>();

        String sql = "SELECT DISTINCT c.* "
                   + "FROM categories c "
                   + "WHERE c.parent_category_id IS NULL "
                   + "AND ( "
                   + "    EXISTS ( "
                   + "        SELECT 1 FROM services s "
                   + "        WHERE s.category_id = c.category_id "
                   + "        AND s.status = 'Active' "
                   + "    ) "
                   + "    OR EXISTS ( "
                   + "        SELECT 1 FROM categories sub "
                   + "        JOIN services s "
                   + "        ON s.category_id = sub.category_id "
                   + "        WHERE sub.parent_category_id = c.category_id "
                   + "        AND s.status = 'Active' "
                   + "    ) "
                   + ") "
                   + "ORDER BY c.category_name";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return categories;
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                categories.add(new CategoryData(
                        result.getInt("category_id"),
                        result.getString("category_name"),
                        result.getString("category_icon"),
                        (Integer) result.getObject("parent_category_id")
                ));
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error retrieving categories: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return categories;
    }


        public List<CategoryData> getSubcategoriesWithActiveServices(int parentCategoryId) {

        List<CategoryData> categories = new ArrayList<>();

        String sql = "SELECT DISTINCT c.* "
                   + "FROM categories c "
                   + "JOIN services s ON s.category_id = c.category_id "
                   + "WHERE c.parent_category_id = ? "
                   + "AND s.status = 'Active' "
                   + "ORDER BY c.category_name";

        Connection connection = dbConnection.openConnection();

        if (connection == null) {
            System.out.println("Database connection failed.");
            return categories;
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, parentCategoryId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    categories.add(new CategoryData(
                            result.getInt("category_id"),
                            result.getString("category_name"),
                            result.getString("category_icon"),
                            (Integer) result.getObject("parent_category_id")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error retrieving subcategories: " + e.getMessage());

        } finally {
            dbConnection.closeConnection(connection);
        }

        return categories;
    }
}
