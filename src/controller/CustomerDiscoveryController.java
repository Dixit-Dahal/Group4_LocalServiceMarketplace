/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.util.ArrayList;
import model.ServiceData;
import java.util.List;
import model.CategoryData;

/**
 *
 * @author asus
 */
public class CustomerDiscoveryController {
    
    private final ServiceController serviceController;
    private final CategoryController categoryController;

    public CustomerDiscoveryController() {
        this.serviceController = new ServiceController();
        this.categoryController = new CategoryController();
    }

    public List<ServiceData> getAllActiveServices() {
        return serviceController.getAllActiveServices();
    }

    public List<ServiceData> getBestDealsServices() {

        List<ServiceData> services =
                new ArrayList<>(getAllActiveServices());

        services.removeIf(service ->
                service.getServicePrice() < 1000
                || service.getServicePrice() > 1500
        );

        return services;
    }

    public List<ServiceData> getTopRatedServices() {

        List<ServiceData> services =
                new ArrayList<>(getAllActiveServices());

        services.removeIf(service ->
                service.getReviewCount() == 0
        );

        services.sort((a, b) ->
                Double.compare(
                        b.getAverageRating(),
                        a.getAverageRating()
                )
        );

        return services;
    }

    public List<CategoryData> getCategoriesWithActiveServices() {
        return categoryController.getCategoriesWithActiveServices();
    }

    public List<ServiceData> getActiveServicesByCategory(int categoryId) {
        return serviceController.getActiveServicesByCategory(categoryId);
    }

    public List<CategoryData> getSubcategoriesWithActiveServices(
            int parentCategoryId) {

        return categoryController.getSubcategoriesWithActiveServices(
                parentCategoryId
        );
    }
}