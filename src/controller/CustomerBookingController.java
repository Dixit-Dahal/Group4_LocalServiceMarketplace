/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.ServiceRequestDAO;
import model.ServiceRequest;
import view.CustomerBookingCard;
import view.CustomerManageBookings;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Kael
 */
public class CustomerBookingController {

    private final int customerId;
    private final CustomerManageBookings view;
    private final ServiceRequestDAO bookingDAO;
    private final PaymentController paymentController = new PaymentController();

    private List<ServiceRequest> allBookings;

    public CustomerBookingController(
            int customerId,
            CustomerManageBookings view
    ) {

        this.customerId = customerId;
        this.view = view;
        this.bookingDAO = new ServiceRequestDAO();

        this.allBookings = new ArrayList<>();

        loadCustomerBookings();
    }

    // Retrieves all bookings belonging to the customer.
    public void loadCustomerBookings() {

        allBookings = bookingDAO.getCustomerBookings(customerId);

        displayAllBookings();
        displayActiveBookings();
        displayCompletedBookings();
        displayCancelledBookings();
    }

    // Displays every booking.
    private void displayAllBookings() {

        view.getAllBookingsPanel().removeAll();

        if (allBookings.isEmpty()) {
            showEmptyMessage(view.getAllBookingsPanel(),
                    "You haven't made any bookings yet.");
        } else {
            for (ServiceRequest request : allBookings) {
                addBookingCard(view.getAllBookingsPanel(), request);
            }
        }

        refreshPanel(view.getAllBookingsPanel());
    }

    // Displays pending and accepted bookings.
    private void displayActiveBookings() {

        view.getActiveBookingsPanel().removeAll();

        boolean found = false;

        for (ServiceRequest request : allBookings) {

            String status = request.getStatus();

            if ("OPEN".equalsIgnoreCase(status)
                    || "ACCEPTED".equalsIgnoreCase(status)) {

                addBookingCard(view.getActiveBookingsPanel(), request);
                found = true;
            }
        }

        if (!found) {
            showEmptyMessage(view.getActiveBookingsPanel(),
                    "You have no active bookings.");
        }

        refreshPanel(view.getActiveBookingsPanel());
    }

    // Displays completed bookings.
    private void displayCompletedBookings() {

        view.getCompletedBookingsListPanel().removeAll();

        boolean found = false;

        for (ServiceRequest request : allBookings) {

            if ("COMPLETED".equalsIgnoreCase(request.getStatus())) {

                addBookingCard(
                        view.getCompletedBookingsListPanel(),
                        request
                );

                found = true;
            }
        }

        if (!found) {
            showEmptyMessage(view.getCompletedBookingsListPanel(),
                    "You have no completed bookings.");
        }

        refreshPanel(view.getCompletedBookingsListPanel());
    }

    // Displays cancelled bookings.
    private void displayCancelledBookings() {

        view.getCancelledBookingsPanel().removeAll();

        boolean found = false;

        for (ServiceRequest request : allBookings) {

            if ("CANCELLED".equalsIgnoreCase(request.getStatus())) {

                addBookingCard(view.getCancelledBookingsPanel(), request);
                found = true;
            }
        }

        if (!found) {
            showEmptyMessage(view.getCancelledBookingsPanel(),
                    "You have no cancelled bookings.");
        }

        refreshPanel(view.getCancelledBookingsPanel());
    }

    // Creates a booking card and connects its cancellation action.
    private void addBookingCard(
            javax.swing.JPanel panel,
            ServiceRequest request
    ) {
        CustomerBookingCard card = new CustomerBookingCard(request);

        card.setOnCancelAction(() -> cancelBooking(request));

        String paymentStatus = paymentController.getPaymentStatus(
                request.getRequestId(),
                customerId
        );

        if ("PENDING".equalsIgnoreCase(paymentStatus)) {
            card.setPaymentButtonText("Verify Payment");
        } else if ("PAID".equalsIgnoreCase(paymentStatus)) {
            card.setPaymentButtonText("Payment Completed");
            card.setPaymentButtonEnabled(false);
        }

        card.setOnPaymentAction(() -> handlePayment(request, card));

        panel.add(card);
        panel.add(javax.swing.Box.createVerticalStrut(15));
    }
    
    // Handles booking cancellation.
    private void cancelBooking(ServiceRequest request) {

        int choice = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to cancel this booking?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean cancelled = bookingDAO.cancelCustomerBooking(
                request.getRequestId(),
                customerId
        );

        if (cancelled) {

            JOptionPane.showMessageDialog(
                    view,
                    "Your booking has been cancelled successfully.",
                    "Booking Cancelled",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadCustomerBookings();

        } else {

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to cancel this booking. It may already have been updated.",
                    "Cancellation Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            loadCustomerBookings();
        }
    }

    // Displays an empty-state message.
    private void showEmptyMessage(
            javax.swing.JPanel panel,
            String message
    ) {

        javax.swing.JLabel label = new javax.swing.JLabel(message);

        label.setFont(new java.awt.Font("Segoe UI", 0, 15));
        label.setForeground(new java.awt.Color(110, 120, 135));
        label.setBorder(
                javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        panel.add(label);
    }

    // Refreshes a panel after adding booking cards.
    private void refreshPanel(javax.swing.JPanel panel) {

        panel.revalidate();
        panel.repaint();
    }
    
    private void handlePayment(
            ServiceRequest request,
            CustomerBookingCard card
    ) {
        String paymentStatus = paymentController.getPaymentStatus(
                request.getRequestId(),
                customerId
        );

        if ("PAID".equalsIgnoreCase(paymentStatus)) {
            JOptionPane.showMessageDialog(
                    view,
                    "This booking has already been paid.",
                    "Payment Completed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            card.setPaymentButtonText("Payment Completed");
            card.setPaymentButtonEnabled(false);
            return;
        }

        if ("PENDING".equalsIgnoreCase(paymentStatus)) {
            boolean verified = paymentController.verifyPayment(
                    request,
                    customerId
            );

            if (verified) {
                JOptionPane.showMessageDialog(
                        view,
                        "Payment verified successfully!",
                        "Payment Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadCustomerBookings();
            } else {
                JOptionPane.showMessageDialog(
                        view,
                        "Payment is not completed yet. Complete checkout in your browser, then click Verify Payment.",
                        "Payment Pending",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            return;
        }

        boolean started = paymentController.startCheckout(
                request,
                customerId
        );

        if (started) {
            card.setPaymentButtonText("Verify Payment");

            JOptionPane.showMessageDialog(
                    view,
                    "Checkout has been opened in your browser. Complete the payment there, then return and click Verify Payment.",
                    "Checkout Opened",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    view,
                    "Could not start checkout. Check your Stripe configuration and try again.",
                    "Payment Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
