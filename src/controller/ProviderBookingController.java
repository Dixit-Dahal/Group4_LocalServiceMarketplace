/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.ServiceRequestDAO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import model.ServiceRequest;
import view.ManageBookings;

public class ProviderBookingController {

    private final int providerId;
    private final ServiceRequestDAO requestDAO;
    private final ManageBookings view;

    public ProviderBookingController(int providerId, ManageBookings view) {

        this.providerId = providerId;
        this.view = view;
        this.requestDAO = new ServiceRequestDAO();

        loadBookings();
    }

    // Loads booking records for all four tabs.
    private void loadBookings() {

        List<ServiceRequest> allBookings =
                requestDAO.getAllBookingsByProviderId(providerId);

        List<ServiceRequest> activeBookings =
                requestDAO.getConfirmedBookingsByProviderId(providerId);

        List<ServiceRequest> completedBookings =
                requestDAO.getCompletedBookingsByProviderId(providerId);

        List<ServiceRequest> cancelledBookings =
                requestDAO.getCancelledBookingsByProviderId(providerId);

        view.displayAllBookings(
                allBookings,
                this::confirmCompletion,
                this::confirmAcceptance
        );
        
        view.displayActiveBookings(activeBookings, this::confirmCompletion);

        view.displayCompletedBookings(completedBookings);

        view.displayCancelledBookings(cancelledBookings);

        // Load completed booking statistics.
        int completedCount =
                requestDAO.getCompletedBookingCount(providerId);

        BigDecimal totalEarnings =
                requestDAO.getTotalEarnings(providerId);

        view.displayCompletedStatistics(completedCount, totalEarnings);

        // Load pie chart data.
        Map<String, Integer> statusCounts =
                requestDAO.getBookingStatusCounts(providerId);

        view.displayBookingStatusPieChart(statusCounts);

        // Load line graph data.
        Map<String, Integer> monthlyCounts =
                requestDAO.getCompletedBookingsByMonth(providerId);

        view.displayCompletedBookingsLineChart(monthlyCounts);
    }

    // Asks the provider to confirm before completing a booking.
    private void confirmCompletion(ServiceRequest request) {

        int choice = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to mark this booking as completed?",
                "Confirm Completion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            boolean success = requestDAO.completeBooking(
                    request.getRequestId(),
                    providerId
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        view,
                        "Booking marked as completed successfully."
                );

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Unable to complete this booking. It may already be completed or may not belong to your account.",
                        "Update Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            // Refresh all tabs, statistics, and charts.
            loadBookings();
        }
    }
    
    // Asks the provider to confirm before accepting a booking.
    private void confirmAcceptance(ServiceRequest request) {

        int choice = JOptionPane.showConfirmDialog(
                view,
                "Do you want to accept this booking request?",
                "Confirm Booking Acceptance",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            boolean success = requestDAO.acceptBooking(
                    request.getRequestId(),
                    providerId
            );

            if (success) {
                JOptionPane.showMessageDialog(
                        view,
                        "Booking accepted successfully."
                );
            } else {
                JOptionPane.showMessageDialog(
                        view,
                        "Unable to accept this booking. It may already have been processed or may not belong to your account.",
                        "Update Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            loadBookings();
        }
    }
}
