/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.ServiceData;
import model.CategoryData;
import java.util.ArrayList;
import java.util.List;

import view.ServiceDiscoveryCard;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import javax.swing.JLabel;

import view.ProductPage;

/**
 *
 * @author asus
 */
public class ServiceListingController {
    
    
    private final ServiceController serviceController;
    private final CategoryController categoryController;
    
    private final int customerId;

    
    public ServiceListingController() {
        this(0);
    }

    public ServiceListingController(int customerId) {
        this.customerId = customerId;
        this.serviceController = new ServiceController();
        this.categoryController = new CategoryController();
    }

    public List<ServiceData> getAllActiveServices() {
        return serviceController.getAllActiveServices();
    }

    public List<ServiceData> getServicesByCategory(int categoryId) {

        List<ServiceData> services = new ArrayList<>();

        // Get services directly assigned to the parent category.
        services.addAll(
                serviceController.getActiveServicesByCategory(categoryId)
        );

        // Get services assigned to its subcategories.
        List<CategoryData> subcategories =
                categoryController.getSubcategoriesWithActiveServices(
                        categoryId
                );

        for (CategoryData subcategory : subcategories) {
            services.addAll(
                    serviceController.getActiveServicesByCategory(
                            subcategory.getCategoryId()
                    )
            );
        }

        return services;
    }
    
    public void loadServiceCards(
                JPanel serviceCardsPanel,
                List<ServiceData> services) {

        serviceCardsPanel.removeAll();

        serviceCardsPanel.setLayout(
                new FlowLayout(FlowLayout.LEFT, 25, 5)
                );

        for (ServiceData service : services) {
                serviceCardsPanel.add(
                    new ServiceDiscoveryCard(
                            service,
                            evt -> openProductPage(service.getServiceId())
                    )
            );
        }

        serviceCardsPanel.revalidate();
        serviceCardsPanel.repaint();
    }
    
    public void loadListingPage(
            String title,
            int categoryId,
            JPanel serviceCardsPanel,
            JLabel categoryTitle) {

        categoryTitle.setText(title);

        List<ServiceData> services;

        if (categoryId == 0) {

            if ("Top Rated".equalsIgnoreCase(title)) {
               services = getTopRatedServices();

            } else if ("Best Deals".equalsIgnoreCase(title)) {
                services = getBestDealsServices();

            } else {
                services = getAllActiveServices();
            }
    
        } else {
            services = getServicesByCategory(categoryId);
        }

        loadServiceCards(serviceCardsPanel, services);
    }
    
    public List<ServiceData> getTopRatedServices() {

        List<ServiceData> services = getAllActiveServices();

        services.removeIf(
                    service -> service.getReviewCount() == 0
        );

        services.sort(
                (a, b) -> Double.compare(
                b.getAverageRating(),
                a.getAverageRating()
            )
        );

        return services;
    }
    
    public List<ServiceData> getBestDealsServices() {

        List<ServiceData> services = getAllActiveServices();

        services.removeIf(
                service -> service.getServicePrice() < 1000
                        || service.getServicePrice() > 1500
        );

        return services;
    }
    
    private void openProductPage(int serviceId) {

        ProductPage productPage = new ProductPage();

        ProductController productController =
                new ProductController(productPage, customerId);

        productController.loadProduct(serviceId);

        productPage.setLocationRelativeTo(null);
        productPage.setVisible(true);
    }
}
