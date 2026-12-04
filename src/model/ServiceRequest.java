/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kael
 */
public class ServiceRequest {
    // Encapsulation
    private int requestId;
    private int customerId;
    private String serviceName;
    private String category;
    private String description;
    private double budget;
    private String location;
    private String preferredDate;
    private String preferredTime;
    private String status;

    // Default constructor
    public ServiceRequest() {
    }

    // Parameterized constructor
    public ServiceRequest(int requestId, int customerId,
            String serviceName, String category,
            String description, double budget,
            String location, String preferredDate,
            String preferredTime, String status) {

        this.requestId = requestId;
        this.customerId = customerId;
        this.serviceName = serviceName;
        this.category = category;
        this.description = description;
        this.budget = budget;
        this.location = location;
        this.preferredDate = preferredDate;
        this.preferredTime = preferredTime;
        this.status = status;
    }

    // Getters and Setters
    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        if (budget >= 0) {
            this.budget = budget;
        }
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPreferredDate() {
        return preferredDate;
    }

    public void setPreferredDate(String preferredDate) {
        this.preferredDate = preferredDate;
    }

    public String getPreferredTime() {
        return preferredTime;
    }

    public void setPreferredTime(String preferredTime) {
        this.preferredTime = preferredTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
