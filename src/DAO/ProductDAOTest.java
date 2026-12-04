/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import model.ProductData;
/**
 *
 * @author asus
 */
public class ProductDAOTest {
    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();

        // Retrieve product with ID 1
        ProductData product = productDAO.getProductById(1);

        if (product != null) {

            System.out.println("Product Found!");
            System.out.println("ID: " + product.getProductId());
            System.out.println("Title: " + product.getTitle());
            System.out.println("Description: " + product.getDescription());
            System.out.println("Image: " + product.getImagePath());
            System.out.println("Price: " + product.getPrice());
            System.out.println("Rating: " + product.getRating());

        } else {
            System.out.println("Product not found.");
        }
    }
}
