/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.ServiceData;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.function.Consumer;
import java.awt.Component;
import java.awt.Container;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetListener;

import model.CategoryData;
import java.util.List;


/**
 *
 * @author asus
 */
public class ServicePageController {
    
    private final CategoryController categoryController =
            new CategoryController();
    
    // Populate the Category Dropdown
    public void loadCategories(
            JComboBox<String> categoryMenu,
            CategoryController categoryController) {

        List<CategoryData> categories =
                categoryController.getAllParentCategories();

        categoryMenu.removeAllItems();

        for (CategoryData category : categories) {
            categoryMenu.addItem(category.getCategoryName());
        }

        categoryMenu.setSelectedIndex(-1);
    }
    
    
    // Clears the form after successful listing of a Service
    public void clearForm(
            JTextField titleField,
            JTextField descriptionField,
            JTextField priceField,
            JComboBox<?> categoryMenu,
            JToggleButton statusToggle,
            JLabel inactiveLabel) {

        titleField.setText("");
        descriptionField.setText("");
        priceField.setText("0");

        categoryMenu.setSelectedIndex(-1);

        statusToggle.setSelected(false);
        inactiveLabel.setVisible(false);
    }
    
    // Installs native drag-and-drop image selection.
    public void installImageDropHandler(
            JPanel panel, Consumer<File> onImageSelected) {

        DropTargetAdapter listener = new DropTargetAdapter() {

            @Override
            public void drop(DropTargetDropEvent event) {

                boolean dropAccepted = false;

                try {
                    if (!event.isDataFlavorSupported(
                            DataFlavor.javaFileListFlavor)) {
                        event.rejectDrop();
                        return;
                    }

                    // Accept the drop BEFORE retrieving transferred data.
                    event.acceptDrop(DnDConstants.ACTION_COPY);
                    dropAccepted = true;

                    List<?> files = (List<?>) event.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    if (files.isEmpty() || !(files.get(0) instanceof File)) {
                        event.dropComplete(false);
                        return;
                    }

                    File file = (File) files.get(0);
                    String name = file.getName().toLowerCase();

                    boolean validImage = file.isFile()
                            && (name.endsWith(".jpg")
                            || name.endsWith(".jpeg")
                            || name.endsWith(".png"));

                    if (!validImage) {
                        event.dropComplete(false);
                        return;
                    }

                    onImageSelected.accept(file);

                    event.dropComplete(true);

                    System.out.println("FILE DROPPED: " + file.getName());

                } catch (Exception e) {
                    e.printStackTrace();

                    if (dropAccepted) {
                        event.dropComplete(false);
                    }
                }
            }
        };

        installDropTargetRecursively(panel, listener);
    }

    // Applies the native drop target to the panel and its children.
    private void installDropTargetRecursively(
            Component component, DropTargetListener listener) {

        new DropTarget(
                component,
                DnDConstants.ACTION_COPY,
                listener,
                true
        );

        if (component instanceof Container) {
            for (Component child :
                    ((Container) component).getComponents()) {

                installDropTargetRecursively(child, listener);
            }
        }
    }
    
    
    // Editing and Adding new services Logic
    public boolean saveService(
            ServiceData editingService,
            int providerId,
            String title,
            String description,
            String category,
            double price,
            String imageFileName,
            String status,
            ServiceController serviceController) {

        String serviceImage = imageFileName;

        if (serviceImage == null && editingService != null) {
            serviceImage = editingService.getServiceImage();
        }

        ServiceData service;

        if (editingService == null) {
            service = new ServiceData(
                    providerId,
                    title,
                    description,
                    category,
                    price,
                    serviceImage,
                    status
            );
        } else {
            service = new ServiceData(
                    editingService.getServiceId(),
                    providerId,
                    title,
                    description,
                    category,
                    price,
                    serviceImage,
                    status
            );
        }

        CategoryData selectedCategory =
                categoryController.getCategoryByName(category);

        if (selectedCategory == null) {
            System.out.println("Selected category not found.");
            return false;
        }

        service.setCategoryId(selectedCategory.getCategoryId());

        if (editingService == null) {
            return serviceController.addService(service);
        } else {
            return serviceController.updateService(service);
        }
    }
    
    // Form Population logic
    public void populateEditForm(
            ServiceData service,
            JTextField titleField,
            JTextField descriptionField,
            JTextField priceField,
            JComboBox<?> categoryMenu,
            JTabbedPane tabbedPane,
            JPanel addServicePanel,
            JToggleButton statusToggle,
            JLabel inactiveLabel,
            JLabel uploadImageIcon) {

        titleField.setText(service.getServiceTitle());
        descriptionField.setText(service.getServiceDescription());
        priceField.setText(String.valueOf(service.getServicePrice()));

        categoryMenu.setSelectedItem(service.getServiceCategory());

        tabbedPane.setSelectedComponent(addServicePanel);

        boolean isActive = "Active".equalsIgnoreCase(service.getStatus());

        statusToggle.setSelected(isActive);
        inactiveLabel.setVisible(!isActive);
        
        if (service.getServiceImage() != null
                && !service.getServiceImage().trim().isEmpty()) {

            uploadImageIcon.setIcon(null);
            uploadImageIcon.setText(service.getServiceImage());

        } else {
            uploadImageIcon.setIcon(null);
            uploadImageIcon.setText("Choose Image");
        }
    }
    
    // Delete Service Logic
    public boolean deleteService(
            ServiceData service,
            int providerId,
            ServiceController serviceController,
            java.awt.Component parent) {

        int confirmation = javax.swing.JOptionPane.showConfirmDialog(
                parent,
                "Are you sure you want to delete \""
                + service.getServiceTitle() + "\"?",
                "Confirm Deletion",
                javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (confirmation != javax.swing.JOptionPane.YES_OPTION) {
            return false;
        }

        boolean deleted = serviceController.deleteService(
                service.getServiceId(),
                providerId
        );

        if (deleted) {
            javax.swing.JOptionPane.showMessageDialog(
                    parent,
                    "Service deleted successfully."
            );
        } else {
            javax.swing.JOptionPane.showMessageDialog(
                    parent,
                    "Failed to delete service.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }

        return deleted;
    }
    
    
    // Load Services Logic
    public void loadServices(
            javax.swing.JPanel servicePanel,
            int providerId,
            ServiceController serviceController,
            java.util.function.Consumer<ServiceData> onDelete,
            java.util.function.Consumer<ServiceData> onEdit) {

        java.util.List<ServiceData> services =
                serviceController.getServicesByProvider(providerId);

        servicePanel.removeAll();

        for (ServiceData service : services) {

            view.ServiceCard card = new view.ServiceCard(service);

            card.setOnDelete(onDelete);
            card.setOnEdit(onEdit);

            card.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

            card.setMaximumSize(
                    new java.awt.Dimension(
                            Integer.MAX_VALUE,
                            card.getPreferredSize().height
                    )
            );

            servicePanel.add(card);

            servicePanel.add(
                    javax.swing.Box.createVerticalStrut(10)
            );
        }

        servicePanel.revalidate();
        servicePanel.repaint();
    }
}
