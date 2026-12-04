/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kael
 */
public class Service {
    // Encapsulation: private attributes
    private int serviceId;
    private String serviceName;
    private String category;
    private double price;
    private String description;
    private String location;
    private double rating;
    private boolean featured;
    private int providerId;
    private String providerName;

    // Default constructor
    public Service() {
    }

    // Parameterized constructor
    public Service(int serviceId, String serviceName,
            String category, double price,
            String description, String location,
            double rating, boolean featured,
            int providerId, String providerName) {

        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.category = category;
        this.price = price;
        this.description = description;
        this.location = location;
        this.rating = rating;
        this.featured = featured;
        this.providerId = providerId;
        this.providerName = providerName;
    }

    // Getters and setters
    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating >= 0 && rating <= 5) {
            this.rating = rating;
        }
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public int getProviderId() {
        return providerId;
    }

    public void setProviderId(int providerId) {
        this.providerId = providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }
}
