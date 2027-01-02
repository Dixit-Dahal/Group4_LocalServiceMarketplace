/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.ServiceDAO;
import model.ServiceData;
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
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final ProductPage productPage;
    private final int customerId;

    public ProductController(ProductPage productPage, int customerId) {
        this.productPage = productPage;
        this.customerId = customerId;
    }

    // Retrieves a service using its unique ID.
    public ProductData getProductDetails(int serviceId) {

        if (serviceId <= 0) {
            System.out.println("Invalid service ID.");
            return null;
        }

        ServiceData service = serviceDAO.getActiveServiceById(serviceId);

        if (service == null) {
            System.out.println("Service not found.");
            return null;
        }

        return convertToProductData(service);
    }

    // Loads the selected service and related services.
    public void loadProduct(int serviceId) {

        ProductData product = getProductDetails(serviceId);

        if (product != null) {
            productPage.setProductDetails(product);

            List<ProductData> relatedProducts =
                    getRelatedProducts(serviceId);

            productPage.setRelatedProducts(relatedProducts);
        }
    }

    // Retrieves other active services as related products.
    public List<ProductData> getRelatedProducts(int currentServiceId) {

        List<ProductData> relatedProducts = new ArrayList<>();

        ServiceData currentService =
                serviceDAO.getActiveServiceById(currentServiceId);

        if (currentService == null) {
            return relatedProducts;
        }

        Integer currentCategoryId = currentService.getCategoryId();

        List<ServiceData> allServices =
                serviceDAO.getAllActiveServices();

        // First pass: services from the same category
        if (currentCategoryId != null) {
            for (ServiceData service : allServices) {

                if (service.getServiceId() == currentServiceId) {
                    continue;
                }

                if (currentCategoryId.equals(service.getCategoryId())) {
                    relatedProducts.add(convertToProductData(service));
                }

                if (relatedProducts.size() == 4) {
                    return relatedProducts;
                }
            }
        }

        // Second pass: fill remaining slots from other categories
        for (ServiceData service : allServices) {

            if (service.getServiceId() == currentServiceId) {
                continue;
            }

            if (currentCategoryId != null
                    && currentCategoryId.equals(service.getCategoryId())) {
                continue;
            }

            relatedProducts.add(convertToProductData(service));

            if (relatedProducts.size() == 4) {
                break;
            }
        }

        return relatedProducts;
    }

    // Converts the service model into the existing ProductPage model.
    private ProductData convertToProductData(ServiceData service) {

        ProductData product = new ProductData();

        product.setProductId(service.getServiceId());
        product.setProviderId(service.getProviderId());
        product.setCategoryId(service.getCategoryId());
        product.setTitle(service.getServiceTitle());
        product.setDescription(service.getServiceDescription());
        
        product.setImagePath(
                service.getServiceImage() == null
                        || service.getServiceImage().isBlank()
                        ? null
                        : "images/" + service.getServiceImage()
            );
        
        product.setPrice(BigDecimal.valueOf(service.getServicePrice()));
        product.setRating(service.getAverageRating());

        return product;
    }
}
