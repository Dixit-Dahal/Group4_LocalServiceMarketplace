/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kael
 */
public class Provider {
    // Encapsulation
    private int providerId;
    private String providerName;
    private String email;
    private String phone;
    private String location;
    private double rating;
    private int experienceYears;

    // Default constructor
    public Provider() {
    }

    // Parameterized constructor
    public Provider(int providerId, String providerName,
                    String email, String phone,
                    String location, double rating,
                    int experienceYears) {

        this.providerId = providerId;
        this.providerName = providerName;
        this.email = email;
        this.phone = phone;
        this.location = location;
        this.rating = rating;
        this.experienceYears = experienceYears;
    }

    // Getters and Setters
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        if (experienceYears >= 0) {
            this.experienceYears = experienceYears;
        }
    }
}
