/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import Database.MySQLConnection;
import model.ProductData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author asus
 */
public class ProductDAO {
    private final MySQLConnection mySQL = new MySQLConnection();

    // Retrieves a product using its unique product ID.
    public ProductData getProductById(int productId) {

        String sql = "SELECT product_id, product_title, "
                + "product_description, product_image, "
                + "product_price, product_rating "
                + "FROM products WHERE product_id = ?";

        Connection con = null;
        PreparedStatement pstm = null;
        ResultSet rs = null;

        try {
            con = mySQL.openConnection();
            pstm = con.prepareStatement(sql);

            pstm.setInt(1, productId);

            rs = pstm.executeQuery();

            if (rs.next()) {

                ProductData product = new ProductData();

                product.setProductId(rs.getInt("product_id"));
                product.setTitle(rs.getString("product_title"));
                product.setDescription(rs.getString("product_description"));
                product.setImagePath(rs.getString("product_image"));
                product.setPrice(rs.getBigDecimal("product_price"));

                double rating = rs.getDouble("product_rating");

                if (rs.wasNull()) {
                    product.setRating(null);
                } else {
                    product.setRating(rating);
                }

                return product;
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving product: " + e.getMessage());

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

        // Returns null if the requested product does not exist.
        return null;
    }
}
