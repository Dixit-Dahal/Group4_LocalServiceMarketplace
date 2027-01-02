
package controller;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import view.CustomerDiscoveryPage;
import view.CustomerManageBookings;
import view.ServicesPage;

public class NavigationController {

    private final JFrame currentPage;
    private final int userId;
    private final String userRole;

    public NavigationController(
            JFrame currentPage,
            int userId,
            String userRole,
            JButton homeButton
    ) {
        this(currentPage, userId, userRole, homeButton, null);
    }

    public NavigationController(
            JFrame currentPage,
            int userId,
            String userRole,
            JButton homeButton,
            JButton menuButton
    ) {
        this.currentPage = currentPage;
        this.userId = userId;
        this.userRole = userRole;

        if (homeButton != null) {
            homeButton.addActionListener(e -> goHome());
        }

        if (menuButton != null
                && "CUSTOMER".equalsIgnoreCase(userRole)) {
            JPopupMenu popupMenu = new JPopupMenu();

            JMenuItem bookingsItem =
                    new JMenuItem("My Bookings");

            bookingsItem.addActionListener(e -> openCustomerBookings());

            popupMenu.add(bookingsItem);

            menuButton.addActionListener(e ->
                    popupMenu.show(
                            menuButton,
                            0,
                            menuButton.getHeight()
                    )
            );
        }
    }

    public void goHome() {

        JFrame homePage;

        if ("CUSTOMER".equalsIgnoreCase(userRole)) {
            homePage = new CustomerDiscoveryPage(userId);

        } else if ("PROVIDER".equalsIgnoreCase(userRole)) {
            homePage = new ServicesPage(userId);

        } else {
            return;
        }

        homePage.setLocationRelativeTo(null);
        homePage.setVisible(true);
        currentPage.dispose();
    }

    private void openCustomerBookings() {
        CustomerManageBookings bookingsPage =
                new CustomerManageBookings(userId);

        bookingsPage.setLocationRelativeTo(null);
        bookingsPage.setVisible(true);
        currentPage.dispose();
    }
}
