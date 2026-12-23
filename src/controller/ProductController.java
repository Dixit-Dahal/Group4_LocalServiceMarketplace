/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.ProductDAO;
import model.ProductData;
import view.ProductPage;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 *
 * @author asus
 */
public class ProductController {
    private final ProductDAO productDAO = new ProductDAO();
    private final ProductPage productPage;
    
    
    public ProductController(ProductPage productPage){
        this.productPage = productPage;
    }
    // Retrieves product information using its unique ID.
    public ProductData getProductDetails(int productId) {

        // Prevent invalid product IDs.
        if (productId <= 0) {
            System.out.println("Invalid product ID.");
            return null;
        }

        // Retrieve product information from the DAO.
        ProductData product = productDAO.getProductById(productId);

        // Check whether the requested product exists.
        if (product == null) {
            System.out.println("Product not found.");
            return null;
        }

        return product;
    }
    
    // Retrieves and displays a product on the Product Page.
    public void loadProduct(int productId){
        
        ProductData product = getProductDetails(productId);
        
        if (product != null){
            productPage.setProductDetails(product);
            List<ProductData> relatedProducts = getRelatedProducts();

            productPage.setRelatedProducts(relatedProducts);
        }
    }
    
    
    // Temporary method to generate related products.
    // This will be replaced with database retrieval in Sprint 3.
    public List<ProductData> getRelatedProducts() {
        
        List<ProductData> relatedProducts = new ArrayList<>();
        ProductData product1 = new ProductData();

        product1.setProductId(2);
        product1.setTitle("Electrical Repair");
        product1.setDescription("Electrical installation and household repair services.");
        product1.setImagePath("products/electrical.jpg");
        product1.setPrice(new BigDecimal("2000.00"));
        product1.setRating(4.2);

        ProductData product2 = new ProductData();
        product2.setProductId(3);
        product2.setTitle("Home Cleaning");
        product2.setDescription("Complete residential cleaning services.");
        product2.setImagePath("products/cleaning.jpg");
        product2.setPrice(new BigDecimal("1200.00"));
        product2.setRating(4.8);

        ProductData product3 = new ProductData();
        product3.setProductId(4);
        product3.setTitle("Painting Service");
        product3.setDescription("Professional interior and exterior painting.");
        product3.setImagePath("products/painting.jpg");
        product3.setPrice(new BigDecimal("3000.00"));
        product3.setRating(4.5);

        ProductData product4 = new ProductData();
        product4.setProductId(5);
        product4.setTitle("Carpentry Service");
        product4.setDescription("Furniture repair and custom carpentry services.");
        product4.setImagePath("products/carpentry.jpg");
        product4.setPrice(new BigDecimal("2500.00"));
        product4.setRating(4.3);

        relatedProducts.add(product1);
        relatedProducts.add(product2);
        relatedProducts.add(product3);
        relatedProducts.add(product4);

        return relatedProducts;
    }
}
