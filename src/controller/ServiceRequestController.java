/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author acer
 */

import DAO.ServiceRequestDao;
import model.ServiceRequestModel;
import view.ServiceRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;

public class ServiceRequestController {
    private final ServiceRequest view;
    private final ServiceRequestDao dao = new ServiceRequestDao();
    private final int userId;

    public ServiceRequestController(ServiceRequest view, int userId) {
        this.view = view;
        this.userId = userId;
    }

    public ServiceRequestController(ServiceRequest view) {
        this(view, 0); // no logged-in user yet
    }

    public void loadCategories() {
        if (userId <= 0) return;
        try {
            var categories = DAO.MarketDao.categories();
            var menu = view.getCategoryCombo();
            menu.removeAllItems();
            menu.addItem("Select a service");
            categories.forEach(menu::addItem);
            if (categories.isEmpty()) showError("No categories configured. Run 01_categories.sql in Workbench.");
        } catch (java.sql.SQLException ex) {
            showError(Database.MySqlConnection.explain(ex));
        }
    }

    public void submitRequest(DAO.BookingDao.Job editing) {
        if (userId <= 0) {
            showError("Sign in as a customer before submitting a request.");
            return;
        }
        // 1. Read the inputs from the form
        Object categoryItem = view.getCategoryCombo().getSelectedItem();
        String category = (categoryItem == null) ? "" : categoryItem.toString().trim();
        String title = view.getTitleField().getText().trim();
        String description = view.getDescriptionArea().getText().trim();
        String dateText = view.getDateField().getText().trim();
        Object timeItem = view.getTimeWindowCombo().getSelectedItem();
        String timeWindow = (timeItem == null) ? "" : timeItem.toString().trim();
        String location = view.getLocationField().getText().trim();

        // 2. Validate
        if (category.isEmpty() || category.startsWith("Select")) {
            showError("Please select a category.");
            return;
        }
        if (title.isEmpty()) {
            showError("Please enter a title.");
            return;
        }
        if (title.length() > 100) {
            showError("Title must be 100 characters or less.");
            return;
        }
        if (description.isEmpty()) {
            showError("Please enter a description.");
            return;
        }
        if (dateText.isEmpty()) {
            showError("Please enter a preferred date (yyyy-MM-dd).");
            return;
        }

        LocalDate preferredDate;
        try {
            preferredDate = LocalDate.parse(dateText); // expects yyyy-MM-dd
        } catch (DateTimeParseException e) {
            showError("Date must be in the format yyyy-MM-dd (e.g. 2026-12-25).");
            return;
        }

        if (preferredDate.isBefore(LocalDate.now())) {
            showError("Preferred date cannot be in the past.");
            return;
        }
        if (timeWindow.isEmpty() || timeWindow.startsWith("Select")) {
            showError("Please select a time window.");
            return;
        }
        if (location.isEmpty()) {
            showError("Please enter a location.");
            return;
        }

        if (location.length()>500 || description.length()>4000 || preferredDate.getYear()>9999) {
            showError("Sign in and check the date, address (500 characters) and description (4000 characters).");
            return;
        }
        // 3. Build the model
        ServiceRequestModel request = new ServiceRequestModel(
                category, title, description, preferredDate, timeWindow, location);
        request.setUserId(userId);

        try {
            if (editing != null) {
                new DAO.BookingDao().edit(userId, editing, request);
                JOptionPane.showMessageDialog(view, "Request updated.");
                view.dispose();
            } else if (dao.insertRequest(request)) {
                JOptionPane.showMessageDialog(view, "Service request posted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                showError("Check your customer account and selected category.");
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (java.sql.SQLException ex) {
            showError(Database.MySqlConnection.explain(ex));
        }
    }
    private void clearForm() {
        view.getCategoryCombo().setSelectedIndex(0);
        view.getTitleField().setText("");
        view.getDescriptionArea().setText("");
        view.getDateField().setText("");
        view.getTimeWindowCombo().setSelectedIndex(0);
        view.getLocationField().setText("");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}