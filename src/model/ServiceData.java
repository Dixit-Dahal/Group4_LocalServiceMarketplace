package model;

import java.math.BigDecimal;

public class ServiceData {

    private int serviceId;
    private int providerId;
    private Integer categoryId;

    // Original branch fields
    private String title;
    private String description;
    private String category;
    private BigDecimal price;
    private String imagePath;

    // Develop branch fields
    private String serviceTitle;
    private String serviceDescription;
    private String serviceCategory;
    private double servicePrice;
    private String serviceImage;

    private String status;
    private double averageRating;
    private int reviewCount;

    // Default constructor
    public ServiceData() {
    }

    // Original branch constructor
    public ServiceData(int serviceId, int providerId,
            String title, String description,
            String category, BigDecimal price,
            String imagePath, String status, int categoryId) {

        this.serviceId = serviceId;
        this.providerId = providerId;
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setPrice(price);
        setImagePath(imagePath);
        this.status = status;
        this.categoryId = categoryId;
    }

    // Develop branch: create new service
    public ServiceData(int providerId, String title,
            String description, String category,
            double price, String image, String status) {

        this.providerId = providerId;
        setServiceTitle(title);
        setServiceDescription(description);
        setServiceCategory(category);
        setServicePrice(price);
        setServiceImage(image);
        this.status = status;
    }

    // Develop branch: retrieve existing service
    public ServiceData(int serviceId, int providerId,
            String title, String description,
            String category, double price,
            String image, String status) {

        this(providerId, title, description, category,
                price, image, status);
        this.serviceId = serviceId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getProviderId() {
        return providerId;
    }

    public void setProviderId(int providerId) {
        this.providerId = providerId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    // Original branch getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.serviceTitle = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.serviceDescription = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
        this.serviceCategory = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
        this.servicePrice = price == null ? 0.0 : price.doubleValue();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        this.serviceImage = imagePath;
    }

    // Develop branch getters and setters
    public String getServiceTitle() {
        return serviceTitle;
    }

    public void setServiceTitle(String serviceTitle) {
        this.serviceTitle = serviceTitle;
        this.title = serviceTitle;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
        this.description = serviceDescription;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
        this.category = serviceCategory;
    }

    public double getServicePrice() {
        return servicePrice;
    }

    public void setServicePrice(double servicePrice) {
        this.servicePrice = servicePrice;
        this.price = BigDecimal.valueOf(servicePrice);
    }

    public String getServiceImage() {
        return serviceImage;
    }

    public void setServiceImage(String serviceImage) {
        this.serviceImage = serviceImage;
        this.imagePath = serviceImage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }
}
