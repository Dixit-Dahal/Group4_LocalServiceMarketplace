package model;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author asus
 */
public class ServiceData {
    
    private int serviceId;
    private int providerId;
    private Integer categoryId;
    private String serviceTitle;
    private String serviceDescription;
    private String serviceCategory;
    private double servicePrice;
    private String serviceImage;
    private String status;
    private double averageRating;
    private int reviewCount;

    // Constructor for creating a new service
    public ServiceData(int providerId, String serviceTitle,
                       String serviceDescription, String serviceCategory,
                       double servicePrice, String serviceImage,
                       String status) {

        this.providerId = providerId;
        this.serviceTitle = serviceTitle;
        this.serviceDescription = serviceDescription;
        this.serviceCategory = serviceCategory;
        this.servicePrice = servicePrice;
        this.serviceImage = serviceImage;
        this.status = status;
    }

    // Constructor for retrieving an existing service
    public ServiceData(int serviceId, int providerId, String serviceTitle,
                       String serviceDescription, String serviceCategory,
                       double servicePrice, String serviceImage,
                       String status) {

        this.serviceId = serviceId;
        this.providerId = providerId;
        this.serviceTitle = serviceTitle;
        this.serviceDescription = serviceDescription;
        this.serviceCategory = serviceCategory;
        this.servicePrice = servicePrice;
        this.serviceImage = serviceImage;
        this.status = status;
    }

    public int getServiceId() {
        return serviceId;
    }

    public int getProviderId() {
        return providerId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getServiceTitle() {
        return serviceTitle;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public double getServicePrice() {
        return servicePrice;
    }

    public String getServiceImage() {
        return serviceImage;
    }

    public String getStatus() {
        return status;
    }
    
    public double getAverageRating() {
        return averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }
    
    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public void setProviderId(int providerId) {
        this.providerId = providerId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public void setServiceTitle(String serviceTitle) {
        this.serviceTitle = serviceTitle;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public void setServicePrice(double servicePrice) {
        this.servicePrice = servicePrice;
    }

    public void setServiceImage(String serviceImage) {
        this.serviceImage = serviceImage;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }
}
