/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import java.util.Map;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import java.util.List;
import java.util.function.Consumer;
import java.math.BigDecimal;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Box;
import javax.swing.BorderFactory;

import model.ServiceRequest;
import controller.ProviderBookingController;

/**
 *
 * @author Kael
 */
public class ManageBookings extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ManageBookings.class.getName());

    
    private final int providerId;
    
    // Statistics labels.
    private JLabel completedCountLabel;
    private JLabel totalEarningsLabel;

        public ManageBookings() {
        this(3); // Retain standalone testing support.
    }

    public ManageBookings(int providerId) {
        this.providerId = providerId;
        initComponents();

        allScrollPane.setViewportView(allBookingsPanel);
        activeScrollPane.setViewportView(activeBookingsPanel);
        completedScrollPane.setViewportView(completedContentPanel);
        cancelledScrollPane.setViewportView(cancelledBookingsPanel);

        setupCompletedStatistics();

        pieChartPanel.setPreferredSize(new Dimension(600, 350));
        pieChartPanel.setMinimumSize(new Dimension(600, 350));
        pieChartPanel.setLayout(new java.awt.BorderLayout());

        lineChartPanel.setPreferredSize(new Dimension(600, 350));
        lineChartPanel.setMinimumSize(new Dimension(600, 350));
        lineChartPanel.setLayout(new java.awt.BorderLayout());

        pieChartPanel.setBorder(
                BorderFactory.createTitledBorder("Booking Status Distribution")
        );

        lineChartPanel.setBorder(
                BorderFactory.createTitledBorder("Completed Bookings Over Time")
        );

        new ProviderBookingController(providerId, this);
        new controller.NavigationController(
                this,
                providerId,
                "PROVIDER",
                homeButton
        );
    }

    // Initializes statistics labels once.
    private void setupCompletedStatistics() {

        completedCountLabel = new JLabel("Completed Bookings: 0");
        totalEarningsLabel = new JLabel("Total Earnings: Rs. 0.00");

        completedCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalEarningsLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        completedCountLabel.setForeground(new Color(35, 45, 60));
        totalEarningsLabel.setForeground(new Color(35, 45, 60));

        completedCountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalEarningsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Insert statistics at the top of the Completed tab.
        completedContentPanel.add(
                Box.createVerticalStrut(15), 0
        );

        completedContentPanel.add(
                completedCountLabel, 1
        );

        completedContentPanel.add(
                totalEarningsLabel, 2
        );

        completedContentPanel.add(
                Box.createVerticalStrut(20), 3
        );
    }

    // Displays all bookings assigned to the provider.
    public void displayAllBookings(
            List<ServiceRequest> bookings,
            Consumer<ServiceRequest> onComplete,
            Consumer<ServiceRequest> onAccept) {

        displayBookingsInPanel(
                allBookingsPanel,
                bookings,
                onComplete,
                onAccept,
                "No bookings available."
        );
    }

    // Displays active bookings.
    public void displayActiveBookings(
            List<ServiceRequest> bookings,
            Consumer<ServiceRequest> onComplete) {

        displayBookingsInPanel(
                activeBookingsPanel,
                bookings,
                onComplete,
                null,
                "No active bookings available."
        );
    }

    // Displays completed bookings.
    public void displayCompletedBookings(
            List<ServiceRequest> bookings) {

        displayBookingsInPanel(
                completedBookingsListPanel,
                bookings,
                null,
                null,
                "No completed bookings available."
        );
    }

    // Displays cancelled bookings.
    public void displayCancelledBookings(
            List<ServiceRequest> bookings) {

        displayBookingsInPanel(
                cancelledBookingsPanel,
                bookings,
                null,
                null,
                "No cancelled bookings available."
        );
    }

    // Shared method for displaying booking cards.
    private void displayBookingsInPanel(
            JPanel panel,
            List<ServiceRequest> bookings,
            Consumer<ServiceRequest> onComplete,
            Consumer<ServiceRequest> onAccept,
            String emptyMessage) {

        panel.removeAll();

        if (bookings == null || bookings.isEmpty()) {

            JLabel emptyLabel = new JLabel(emptyMessage);

            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            emptyLabel.setForeground(new Color(110, 120, 135));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            panel.add(emptyLabel);

        } else {

            for (ServiceRequest request : bookings) {

                BookingCard card = new BookingCard(request);

                card.setAlignmentX(Component.CENTER_ALIGNMENT);

                if (onComplete != null) {
                    if (onAccept != null) {
                    card.setOnAcceptAction(
                            () -> onAccept.accept(request)
                    );
                }
                    card.setOnCompleteAction(
                            () -> onComplete.accept(request)
                    );
                }

                panel.add(card);
                panel.add(Box.createVerticalStrut(15));
            }
        }

        panel.revalidate();
        panel.repaint();
    }

    // Updates existing statistics labels.
    public void displayCompletedStatistics(
            int completedCount,
            BigDecimal totalEarnings) {

        if (totalEarnings == null) {
            totalEarnings = BigDecimal.ZERO;
        }

        completedCountLabel.setText(
                "Completed Bookings: " + completedCount
        );

        totalEarningsLabel.setText(
                "Total Earnings: Rs. "
                + String.format("%,.2f", totalEarnings)
        );

        completedContentPanel.revalidate();
        completedContentPanel.repaint();
    }

    // Clears the chart containers before new charts are inserted.
    public void clearChartPanels() {
        pieChartPanel.removeAll();
        lineChartPanel.removeAll();

        pieChartPanel.revalidate();
        pieChartPanel.repaint();

        lineChartPanel.revalidate();
        lineChartPanel.repaint();
    }

    // Allows chart components to be inserted later.
    public JPanel getPieChartPanel() {
        return pieChartPanel;
    }

    public JPanel getLineChartPanel() {
        return lineChartPanel;
    }

    // Displays booking status distribution using a pie chart.
    public void displayBookingStatusPieChart(
            Map<String, Integer> statusCounts) {

        pieChartPanel.removeAll();

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        int total = 0;

        if (statusCounts != null) {
            for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {

                int count = entry.getValue() == null ? 0 : entry.getValue();

                if (count > 0) {
                    dataset.setValue(entry.getKey(), count);
                    total += count;
                }
            }
        }

        if (total == 0) {

            JLabel emptyLabel = new JLabel("No booking data available.");

            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            pieChartPanel.add(emptyLabel, java.awt.BorderLayout.CENTER);

        } else {

            JFreeChart chart = ChartFactory.createPieChart(
                    null,
                    dataset,
                    true,
                    true,
                    false
            );

            chart.setBackgroundPaint(Color.WHITE);
            chart.getPlot().setBackgroundPaint(Color.WHITE);

            ChartPanel chartPanel = new ChartPanel(chart);
            chartPanel.setMouseWheelEnabled(true);

            pieChartPanel.add(
                    chartPanel,
                    java.awt.BorderLayout.CENTER
            );
        }

        pieChartPanel.revalidate();
        pieChartPanel.repaint();
    }

    // Displays completed bookings grouped by booking request month.
    public void displayCompletedBookingsLineChart(
            Map<String, Integer> monthlyCounts) {

        lineChartPanel.removeAll();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        if (monthlyCounts != null) {

            for (Map.Entry<String, Integer> entry : monthlyCounts.entrySet()) {

                String month = entry.getKey();

                int count = entry.getValue() == null ? 0 : entry.getValue();

                String formattedMonth;

                try {
                    formattedMonth = YearMonth.parse(month).format(
                            DateTimeFormatter.ofPattern("MMM yyyy")
                    );
                } catch (Exception e) {
                    formattedMonth = month;
                }

                dataset.addValue(
                        count,
                        "Completed Bookings",
                        formattedMonth
                );
            }
        }

        if (dataset.getColumnCount() == 0) {

            JLabel emptyLabel = new JLabel("No monthly booking data available.");

            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            lineChartPanel.add(emptyLabel, java.awt.BorderLayout.CENTER);

        } else {

            JFreeChart chart = ChartFactory.createLineChart(
                    null,
                    "Booking Request Month",
                    "Completed Bookings",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true,
                    true,
                    false
            );

            chart.setBackgroundPaint(Color.WHITE);
            chart.getPlot().setBackgroundPaint(Color.WHITE);

            ChartPanel chartPanel = new ChartPanel(chart);
            chartPanel.setMouseWheelEnabled(true);

            lineChartPanel.add(
                    chartPanel,
                    java.awt.BorderLayout.CENTER
            );
        }

        lineChartPanel.revalidate();
        lineChartPanel.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pageTitleLabel = new javax.swing.JLabel();
        pageSubtitleLabel = new javax.swing.JLabel();
        bookingTabbedPane = new javax.swing.JTabbedPane();
        allScrollPane = new javax.swing.JScrollPane();
        allBookingsPanel = new javax.swing.JPanel();
        activeScrollPane = new javax.swing.JScrollPane();
        activeBookingsPanel = new javax.swing.JPanel();
        completedScrollPane = new javax.swing.JScrollPane();
        completedContentPanel = new javax.swing.JPanel();
        pieChartPanel = new javax.swing.JPanel();
        lineChartPanel = new javax.swing.JPanel();
        completedBookingsListPanel = new javax.swing.JPanel();
        cancelledScrollPane = new javax.swing.JScrollPane();
        cancelledBookingsPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        logoLabel1 = new javax.swing.JLabel();
        aboutButton = new javax.swing.JButton();
        menuButton = new javax.swing.JButton();
        homeButton = new javax.swing.JButton();
        profileButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(248, 250, 252));
        setPreferredSize(new java.awt.Dimension(1440, 1024));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pageTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        pageTitleLabel.setForeground(new java.awt.Color(35, 45, 60));
        pageTitleLabel.setText("Manage Your Bookings");
        getContentPane().add(pageTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 130, 600, 45));

        pageSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pageSubtitleLabel.setForeground(new java.awt.Color(110, 120, 135));
        pageSubtitleLabel.setText("View and manage all your service bookings.");
        getContentPane().add(pageSubtitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 175, 700, 30));

        bookingTabbedPane.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        allScrollPane.setBorder(null);
        allScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        allScrollPane.setViewportView(allBookingsPanel);

        allBookingsPanel.setBackground(new java.awt.Color(255, 255, 255));
        allBookingsPanel.setLayout(new javax.swing.BoxLayout(allBookingsPanel, javax.swing.BoxLayout.Y_AXIS));
        allScrollPane.setViewportView(allBookingsPanel);

        bookingTabbedPane.addTab("All", allScrollPane);

        activeScrollPane.setBorder(null);
        activeScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        activeScrollPane.setViewportView(allBookingsPanel);

        activeBookingsPanel.setBackground(new java.awt.Color(255, 255, 255));
        activeBookingsPanel.setLayout(new javax.swing.BoxLayout(activeBookingsPanel, javax.swing.BoxLayout.Y_AXIS));
        activeScrollPane.setViewportView(activeBookingsPanel);

        bookingTabbedPane.addTab("Active", activeScrollPane);

        completedScrollPane.setBorder(null);
        completedScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        completedScrollPane.setViewportView(allBookingsPanel);

        completedContentPanel.setBackground(new java.awt.Color(255, 255, 255));
        completedContentPanel.setLayout(new javax.swing.BoxLayout(completedContentPanel, javax.swing.BoxLayout.Y_AXIS));

        pieChartPanel.setBackground(new java.awt.Color(255, 255, 255));
        completedContentPanel.add(pieChartPanel);

        lineChartPanel.setBackground(new java.awt.Color(255, 255, 255));
        completedContentPanel.add(lineChartPanel);

        completedBookingsListPanel.setBackground(new java.awt.Color(255, 255, 255));
        completedBookingsListPanel.setLayout(new javax.swing.BoxLayout(completedBookingsListPanel, javax.swing.BoxLayout.Y_AXIS));
        completedContentPanel.add(completedBookingsListPanel);

        completedScrollPane.setViewportView(completedContentPanel);

        bookingTabbedPane.addTab("Completed", completedScrollPane);

        cancelledScrollPane.setBorder(null);
        cancelledScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cancelledScrollPane.setViewportView(allBookingsPanel);

        cancelledBookingsPanel.setBackground(new java.awt.Color(255, 255, 255));
        cancelledBookingsPanel.setLayout(new javax.swing.BoxLayout(cancelledBookingsPanel, javax.swing.BoxLayout.Y_AXIS));
        cancelledScrollPane.setViewportView(cancelledBookingsPanel);

        bookingTabbedPane.addTab("Cancelled", cancelledScrollPane);

        getContentPane().add(bookingTabbedPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 220, 1340, 740));

        headerPanel.setBackground(new java.awt.Color(239, 248, 255));
        headerPanel.setMinimumSize(new java.awt.Dimension(1420, 76));
        headerPanel.setPreferredSize(new java.awt.Dimension(100, 80));
        headerPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        logoLabel1.setBackground(new java.awt.Color(255, 255, 255));
        logoLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logoLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/SetyuLogo.png"))); // NOI18N
        headerPanel.add(logoLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 220, 100));

        aboutButton.setBackground(new java.awt.Color(239, 248, 253));
        aboutButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        aboutButton.setForeground(new java.awt.Color(24, 59, 99));
        aboutButton.setText("About");
        aboutButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        aboutButton.setBorderPainted(false);
        aboutButton.setContentAreaFilled(false);
        aboutButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        aboutButton.setFocusPainted(false);
        aboutButton.addActionListener(this::aboutButtonActionPerformed);
        headerPanel.add(aboutButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 40, -1, -1));

        menuButton.setBackground(new java.awt.Color(239, 248, 253));
        menuButton.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        menuButton.setForeground(new java.awt.Color(25, 105, 180));
        menuButton.setText("Menu");
        menuButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        menuButton.setFocusPainted(false);
        menuButton.addActionListener(this::menuButtonActionPerformed);
        headerPanel.add(menuButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 40, -1, -1));

        homeButton.setBackground(new java.awt.Color(239, 248, 253));
        homeButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        homeButton.setForeground(new java.awt.Color(24, 59, 99));
        homeButton.setText("Home");
        homeButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        homeButton.setBorderPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        homeButton.setFocusPainted(false);
        homeButton.addActionListener(this::homeButtonActionPerformed);
        headerPanel.add(homeButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 40, -1, -1));

        profileButton.setBackground(new java.awt.Color(239, 248, 253));
        profileButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        profileButton.setForeground(new java.awt.Color(24, 59, 99));
        profileButton.setText("Profile");
        profileButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        profileButton.setBorderPainted(false);
        profileButton.setContentAreaFilled(false);
        profileButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        profileButton.setFocusPainted(false);
        profileButton.addActionListener(this::profileButtonActionPerformed);
        headerPanel.add(profileButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1330, 40, -1, -1));

        getContentPane().add(headerPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1440, 100));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void aboutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_aboutButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_aboutButtonActionPerformed

    private void menuButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_menuButtonActionPerformed

    private void homeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_homeButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_homeButtonActionPerformed

    private void profileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profileButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profileButtonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {

            ManageBookings view = new ManageBookings();

            view.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton aboutButton;
    private javax.swing.JPanel activeBookingsPanel;
    private javax.swing.JScrollPane activeScrollPane;
    private javax.swing.JPanel allBookingsPanel;
    private javax.swing.JScrollPane allScrollPane;
    private javax.swing.JTabbedPane bookingTabbedPane;
    private javax.swing.JPanel cancelledBookingsPanel;
    private javax.swing.JScrollPane cancelledScrollPane;
    private javax.swing.JPanel completedBookingsListPanel;
    private javax.swing.JPanel completedContentPanel;
    private javax.swing.JScrollPane completedScrollPane;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton homeButton;
    private javax.swing.JPanel lineChartPanel;
    private javax.swing.JLabel logoLabel1;
    private javax.swing.JButton menuButton;
    private javax.swing.JLabel pageSubtitleLabel;
    private javax.swing.JLabel pageTitleLabel;
    private javax.swing.JPanel pieChartPanel;
    private javax.swing.JButton profileButton;
    // End of variables declaration//GEN-END:variables
}
