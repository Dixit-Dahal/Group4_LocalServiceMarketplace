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
public class BookingCard extends javax.swing.JPanel {

    private ServiceRequest request;
    private Runnable onCompleteAction;
    private Runnable onAcceptAction;
    private javax.swing.JButton acceptBookingButton;

    public BookingCard() {
        initComponents();
    }

    // Constructor for dynamically creating booking cards.
       public BookingCard(ServiceRequest request) {
        initComponents();

        acceptBookingButton = new javax.swing.JButton("Accept Booking");
        acceptBookingButton.setBackground(new java.awt.Color(40, 140, 90));
        acceptBookingButton.setForeground(java.awt.Color.WHITE);
        acceptBookingButton.setFont(new java.awt.Font("Segoe UI", 1, 13));
        acceptBookingButton.setFocusable(false);
        acceptBookingButton.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );

        add(acceptBookingButton,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 65, 200, 40));

        setBookingData(request);
    }

    // Populate the card using booking information.

    public void setBookingData(ServiceRequest request) {

        this.request = request;

        serviceNameLabel.setText(request.getServiceName());
        customerNameLabel.setText("Customer: " + request.getCustomerName());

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

        bookingDateLabel.setText("Date: " + date + " | Time: " + time);

        bookingLocationLabel.setText("Location: " + request.getLocation());

        String description = request.getDescription();

        if (description == null || description.trim().isEmpty()) {
            description = "No description provided.";
        }

        bookingDescriptionLabel.setText("Description: " + description);

        // Display the actual agreed service price.
        java.math.BigDecimal price = request.getAgreedPrice();

        if (price != null) {
            bookingPriceLabel.setText(
                    "Agreed Price: Rs. " + String.format("%,.2f", price)
            );
        } else {
            bookingPriceLabel.setText("Agreed Price: Not specified");
        }

    // Display booking status with the appropriate color.
    String status = request.getStatus();

    if (status == null) {
        status = "UNKNOWN";
    }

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

    // Show completion button only for confirmed bookings.
    completeBookingButton.setVisible(
            "ACCEPTED".equalsIgnoreCase(status)
        );
    
    acceptBookingButton.setVisible(
                "OPEN".equalsIgnoreCase(status)
        );
    }
    // Allows the controller to define the completion action.
    public void setOnCompleteAction(Runnable action) {

        this.onCompleteAction = action;

        completeBookingButton.addActionListener(e -> {
            if (onCompleteAction != null) {
                onCompleteAction.run();
            }
        });
    }
    
    public void setOnAcceptAction(Runnable action) {

        this.onAcceptAction = action;

        acceptBookingButton.addActionListener(e -> {
            if (onAcceptAction != null) {
                onAcceptAction.run();
            }
        });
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
        customerNameLabel = new javax.swing.JLabel();
        bookingDateLabel = new javax.swing.JLabel();
        bookingLocationLabel = new javax.swing.JLabel();
        bookingDescriptionLabel = new javax.swing.JLabel();
        bookingStatusLabel = new javax.swing.JLabel();
        completeBookingButton = new javax.swing.JButton();
        bookingPriceLabel = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(66, 67, 68)));
        setPreferredSize(new java.awt.Dimension(1260, 180));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        serviceNameLabel.setBackground(new java.awt.Color(35, 45, 60));
        serviceNameLabel.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        serviceNameLabel.setText("Computer Repair");
        add(serviceNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, 500, 30));

        customerNameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        customerNameLabel.setForeground(new java.awt.Color(80, 90, 105));
        customerNameLabel.setText("Customer: Aarav Sharma");
        add(customerNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 55, 400, 25));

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

        completeBookingButton.setBackground(new java.awt.Color(40, 140, 90));
        completeBookingButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        completeBookingButton.setForeground(new java.awt.Color(255, 255, 255));
        completeBookingButton.setText("Mark as Completed");
        completeBookingButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        completeBookingButton.setFocusable(false);
        add(completeBookingButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 65, 200, 40));

        bookingPriceLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        bookingPriceLabel.setForeground(new java.awt.Color(35, 45, 60));
        bookingPriceLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bookingPriceLabel.setText("Agreed Price: Rs. 0.00");
        add(bookingPriceLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 15, 250, 25));
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bookingDateLabel;
    private javax.swing.JLabel bookingDescriptionLabel;
    private javax.swing.JLabel bookingLocationLabel;
    private javax.swing.JLabel bookingPriceLabel;
    private javax.swing.JLabel bookingStatusLabel;
    private javax.swing.JButton completeBookingButton;
    private javax.swing.JLabel customerNameLabel;
    private javax.swing.JLabel serviceNameLabel;
    // End of variables declaration//GEN-END:variables
}
