/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import model.ServiceRequest;
import java.text.SimpleDateFormat;

/**
 *
 * @author Kael
 */
public class CustomerBookingCard extends javax.swing.JPanel {

    private ServiceRequest request;
    private Runnable onCancelAction;
    private Runnable onPaymentAction;

    public CustomerBookingCard() {
        initComponents();
    }

    // Constructor for dynamically creating booking cards.
    public CustomerBookingCard(ServiceRequest request) {
        initComponents();
        setBookingData(request);
    }

    // Populate the card using booking information.
    public void setBookingData(ServiceRequest request) {

        this.request = request;

        serviceNameLabel.setText(request.getServiceName());

        String provider = request.getProviderName();

        if (provider == null || provider.trim().isEmpty()) {
            provider = "Not assigned yet";
        }

        providerNameLabel.setText("Provider: " + provider);

        String date = "Not specified";

        if (request.getPreferredDate() != null) {
            date = new SimpleDateFormat("dd MMM yyyy")
                    .format(request.getPreferredDate());
        }

        String time = "Not specified";

        if (request.getPreferredTime() != null) {
            time = new SimpleDateFormat("hh:mm a")
                    .format(request.getPreferredTime());
        }

        bookingDateLabel.setText(
                "Date: " + date + " | Time: " + time
        );

        bookingLocationLabel.setText(
                "Location: " + request.getLocation()
        );

        String description = request.getDescription();

        if (description == null || description.trim().isEmpty()) {
            description = "No description provided.";
        }

        bookingDescriptionLabel.setText(
                "Description: " + description
        );

        // Display the actual agreed service price.
        java.math.BigDecimal price = request.getAgreedPrice();

        if (price != null) {
            bookingPriceLabel.setText(
                    "Agreed Price: Rs. " + String.format("%,.2f", price)
            );
        } else {
            bookingPriceLabel.setText("Agreed Price: Not specified");
        }

        // Display the actual booking status.
        String status = request.getStatus();

        if (status == null) {
            status = "UNKNOWN";
        }

    // Display booking status with the appropriate color.
    bookingStatusLabel.setText(
            status.replace("_", " ").toUpperCase()
    );

    switch (status.toUpperCase()) {

        case "OPEN":
            bookingStatusLabel.setForeground(
                    new java.awt.Color(230, 145, 30)
            );
            break;

        case "ACCEPTED":
            bookingStatusLabel.setForeground(
                    new java.awt.Color(40, 110, 200)
            );
            break;

        case "COMPLETED":
            bookingStatusLabel.setForeground(
                    new java.awt.Color(40, 140, 90)
            );
            break;

        case "CANCELLED":
            bookingStatusLabel.setForeground(
                    new java.awt.Color(220, 53, 69)
            );
            break;

        default:
            bookingStatusLabel.setForeground(
                    new java.awt.Color(110, 120, 135)
            );
            break;
    }

        // Only accepted bookings can be cancelled.
        cancelBookingButton.setVisible(
                "ACCEPTED".equalsIgnoreCase(status)
        );
        
        paymentButton.setVisible(
                "ACCEPTED".equalsIgnoreCase(status)
                && price != null
                && price.compareTo(java.math.BigDecimal.ZERO) > 0
        );
    }

    // Allows the controller to define the cancellation action.
    public void setOnCancelAction(Runnable action) {

        this.onCancelAction = action;

        cancelBookingButton.addActionListener(e -> {
            if (onCancelAction != null) {
                onCancelAction.run();
            }
        });
    }
    
    
    public void setOnPaymentAction(Runnable action) {
        this.onPaymentAction = action;

        paymentButton.addActionListener(e -> {
            if (onPaymentAction != null) {
                onPaymentAction.run();
            }
        });
    }

    public void setPaymentButtonText(String text) {
        paymentButton.setText(text);
    }
    
    public void setPaymentButtonEnabled(boolean enabled) {
        paymentButton.setEnabled(enabled);
    }
    
    public ServiceRequest getRequest() {
        return request;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        serviceNameLabel = new javax.swing.JLabel();
        providerNameLabel = new javax.swing.JLabel();
        bookingDateLabel = new javax.swing.JLabel();
        bookingLocationLabel = new javax.swing.JLabel();
        bookingDescriptionLabel = new javax.swing.JLabel();
        bookingStatusLabel = new javax.swing.JLabel();
        cancelBookingButton = new javax.swing.JButton();
        bookingPriceLabel = new javax.swing.JLabel();
        paymentButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(66, 67, 68)));
        setPreferredSize(new java.awt.Dimension(1260, 180));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        serviceNameLabel.setBackground(new java.awt.Color(35, 45, 60));
        serviceNameLabel.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        serviceNameLabel.setText("Computer Repair");
        add(serviceNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, 500, 30));

        providerNameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        providerNameLabel.setForeground(new java.awt.Color(80, 90, 105));
        providerNameLabel.setText("\tProvider: Ram Khatri");
        add(providerNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 55, 400, 25));

        bookingDateLabel.setForeground(new java.awt.Color(80, 90, 105));
        bookingDateLabel.setText("Date: 10 Dec 2026 | Time: 10:00 AM");
        add(bookingDateLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 85, 450, 25));

        bookingLocationLabel.setForeground(new java.awt.Color(80, 90, 105));
        bookingLocationLabel.setText("Location: Kathmandu");
        add(bookingLocationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 115, 400, 25));

        bookingDescriptionLabel.setForeground(new java.awt.Color(80, 90, 105));
        bookingDescriptionLabel.setText("Description: My computer is running slowly.");
        add(bookingDescriptionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 145, 850, 25));

        bookingStatusLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        bookingStatusLabel.setForeground(new java.awt.Color(40, 140, 90));
        bookingStatusLabel.setText("CONFIRMED");
        add(bookingStatusLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 20, 200, 25));

        cancelBookingButton.setBackground(new java.awt.Color(220, 53, 69));
        cancelBookingButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        cancelBookingButton.setForeground(new java.awt.Color(255, 255, 255));
        cancelBookingButton.setText("Cancel Booking");
        cancelBookingButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cancelBookingButton.setFocusable(false);
        add(cancelBookingButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 60, 200, 40));

        bookingPriceLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        bookingPriceLabel.setForeground(new java.awt.Color(35, 45, 60));
        bookingPriceLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bookingPriceLabel.setText("Agreed Price: Rs. 0.00");
        add(bookingPriceLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 15, 250, 25));

        paymentButton.setBackground(new java.awt.Color(40, 110, 200));
        paymentButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        paymentButton.setForeground(java.awt.Color.white);
        paymentButton.setText("Pay Now");
        paymentButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        paymentButton.setFocusable(false);
        add(paymentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 110, 200, 40));
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bookingDateLabel;
    private javax.swing.JLabel bookingDescriptionLabel;
    private javax.swing.JLabel bookingLocationLabel;
    private javax.swing.JLabel bookingPriceLabel;
    private javax.swing.JLabel bookingStatusLabel;
    private javax.swing.JButton cancelBookingButton;
    private javax.swing.JButton paymentButton;
    private javax.swing.JLabel providerNameLabel;
    private javax.swing.JLabel serviceNameLabel;
    // End of variables declaration//GEN-END:variables
}
