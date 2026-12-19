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

}
