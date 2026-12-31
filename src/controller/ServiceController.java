
package controller;

import DAO.ServiceDAO;
import model.ServiceData;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public class ServiceController {

    private final ServiceDAO serviceDAO = new ServiceDAO();

    // Original search and filter functionality
    public List<ServiceData> search(
            String keyword, BigDecimal min, BigDecimal max) {
        return serviceDAO.searchAndFilter(keyword, min, max);
    }

    public int countAll() {
        return serviceDAO.getActiveServices().size();
    }

    public List<String> getCategories() {
        return serviceDAO.getCategoryNames();
    }

    // Service management functionality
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
        String error = validateService(service);

        if (error != null) {
            System.out.println(error);
            return false;
        }

        return serviceDAO.addService(service);
    }

    public boolean updateService(ServiceData service) {
        String error = validateService(service);

        if (error != null) {
            System.out.println(error);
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
            return Collections.emptyList();
        }

        return serviceDAO.getServicesByProvider(providerId);
    }

    public List<ServiceData> searchServices(
            int providerId, String keyword, String status) {

        if (providerId <= 0) {
            System.out.println("Invalid provider ID.");
            return Collections.emptyList();
        }

        if (status == null || status.trim().isEmpty()) {
            status = "All";
        }

        if (!"All".equals(status)
                && !"Active".equals(status)
                && !"Inactive".equals(status)) {
            System.out.println("Invalid status filter.");
            return Collections.emptyList();
        }

        return serviceDAO.searchServices(providerId, keyword, status);
    }

    public List<ServiceData> getAllActiveServices() {
        return serviceDAO.getAllActiveServices();
    }

    public List<ServiceData> getActiveServicesByCategory(int categoryId) {
        if (categoryId <= 0) {
            System.out.println("Invalid category ID.");
            return Collections.emptyList();
        }

        return serviceDAO.getActiveServicesByCategory(categoryId);
    }
}
