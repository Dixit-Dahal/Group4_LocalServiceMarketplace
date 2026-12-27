/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.ServiceDAO;
import model.ServiceData;
import java.util.List;

/**
 *
 * @author asus
 */
public class ServiceController {
    private final ServiceDAO serviceDAO;

    public ServiceController() {
        this.serviceDAO = new ServiceDAO();
    }
    
    private String validateService(ServiceData service) {

        if (service == null) {
            return "Service information is missing.";
        }

        if (service.getServiceTitle() == null
                || service.getServiceTitle().trim().isEmpty()) {
            return "Service title is required.";
        }

        if (service.getServiceTitle().trim().length() > 150) {
            return "Service title cannot exceed 150 characters.";
        }

        if (service.getServiceDescription() == null
                || service.getServiceDescription().trim().isEmpty()) {
            return "Service description is required.";
        }

        if (service.getServiceCategory() == null
                || service.getServiceCategory().trim().isEmpty()) {
            return "Please select a service category.";
        }

        if (service.getServiceCategory().trim().length() > 100) {
            return "Category cannot exceed 100 characters.";
        }

        if (!Double.isFinite(service.getServicePrice())
                || service.getServicePrice() <= 0) {
            return "Price must be greater than zero.";
        }

        if (!"Active".equals(service.getStatus())
                && !"Inactive".equals(service.getStatus())) {
            return "Invalid service status.";
        }

        return null;
    }
    
    public boolean addService(ServiceData service) {

        String validationError = validateService(service);

        if (validationError != null) {
            System.out.println(validationError);
            return false;
        }

        return serviceDAO.addService(service);
    }
    

    public boolean updateService(ServiceData service) {

        String validationError = validateService(service);

        if (validationError != null) {
            System.out.println(validationError);
            return false;
        }

        if (service.getServiceId() <= 0
                || service.getProviderId() <= 0) {
            System.out.println("Invalid service or provider ID.");
            return false;
        }

        return serviceDAO.updateService(service);
    }

    public boolean deleteService(int serviceId, int providerId) {

        if (serviceId <= 0 || providerId <= 0) {
            System.out.println("Invalid service or provider ID.");
            return false;
        }

        return serviceDAO.deleteService(serviceId, providerId);
    }

    public List<ServiceData> getServicesByProvider(int providerId) {

        if (providerId <= 0) {
            System.out.println("Invalid provider ID.");
            return java.util.Collections.emptyList();
        }

        return serviceDAO.getServicesByProvider(providerId);
    }

    public List<ServiceData> searchServices(
            int providerId, String keyword, String status) {

        if (providerId <= 0) {
            System.out.println("Invalid provider ID.");
            return java.util.Collections.emptyList();
        }

        if (status == null || status.trim().isEmpty()) {
            status = "All";
        }

        if (!"All".equals(status)
                && !"Active".equals(status)
                && !"Inactive".equals(status)) {
            System.out.println("Invalid status filter.");
            return java.util.Collections.emptyList();
        }

        return serviceDAO.searchServices(providerId, keyword, status);
    }
    
    public List<ServiceData> getAllActiveServices() {
        return serviceDAO.getAllActiveServices();
    }
    
    public List<ServiceData> getActiveServicesByCategory(int categoryId) {

        if (categoryId <= 0) {
            System.out.println("Invalid category ID.");
            return java.util.Collections.emptyList();
        }

        return serviceDAO.getActiveServicesByCategory(categoryId);
    }
}
