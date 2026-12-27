/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author asus
 */
public class CategoryData {
    private int categoryId;
    private String categoryName;
    private String categoryIcon;
    private Integer parentCategoryId;

    // Constructor for creating a new category
    public CategoryData(String categoryName, String categoryIcon,
                        Integer parentCategoryId) {

        this.categoryName = categoryName;
        this.categoryIcon = categoryIcon;
        this.parentCategoryId = parentCategoryId;
    }

    // Constructor for retrieving an existing category
    public CategoryData(int categoryId, String categoryName,
                        String categoryIcon, Integer parentCategoryId) {

        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryIcon = categoryIcon;
        this.parentCategoryId = parentCategoryId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getCategoryIcon() {
        return categoryIcon;
    }

    public Integer getParentCategoryId() {
        return parentCategoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }

    public void setParentCategoryId(Integer parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
    
    @Override
    public String toString() {
        return categoryName;
    }
}
