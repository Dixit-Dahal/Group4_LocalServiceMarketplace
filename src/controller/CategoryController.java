/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import DAO.CategoryDAO;
import model.CategoryData;
import java.util.List;
/**
 *
 * @author asus
 */
public class CategoryController {
    
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<CategoryData> getAllParentCategories() {
        return categoryDAO.getAllParentCategories();
    }
    
    public CategoryData getCategoryByName(String categoryName) {
        return categoryDAO.getCategoryByName(categoryName);
    }
    
    public List<CategoryData> getCategoriesWithActiveServices() {
        return categoryDAO.getCategoriesWithActiveServices();
    }

    public List<CategoryData> getSubcategoriesWithActiveServices(
        int parentCategoryId) {

    return categoryDAO.getSubcategoriesWithActiveServices(
            parentCategoryId
        );
    }
}
