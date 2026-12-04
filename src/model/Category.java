/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kael
 */
public class Category {
    // Encapsulation
    private int categoryId;
    private String categoryName;
    private String description;
    private String icon;

    // Default constructor
    public Category() {
    }

    // Parameterized constructor
    public Category(int categoryId, String categoryName,
                    String description, String icon) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.icon = icon;
    }

    // Getters and Setters
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
