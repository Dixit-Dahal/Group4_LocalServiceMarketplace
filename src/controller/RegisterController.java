package controller;

import DAO.UserDAO;
import java.awt.event.ActionEvent;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.User;
import view.Register;
import view.CustomerDiscoveryPage;
import view.ServicesPage;

public class RegisterController {

    private final Register view;
    private final UserDAO userDAO = new UserDAO();
    private final Runnable onSuccess;

    public RegisterController(Register view) {
        this(view, view::dispose, () -> {});
    }

    public RegisterController(
            Register view,
            Runnable onLogin,
            Runnable onSuccess
    ) {
        this.view = view;

        view.onCustomer(e -> register("CUSTOMER"));
        view.onProvider(e -> register("PROVIDER"));

        view.addLoginListener(onLogin);

        this.onSuccess = onSuccess;
    }

    public void open() {
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    private void register(String role) {

        char[] password = view.getPasswordField().getPassword();
        char[] confirmation = view.confirmation();

        try {
            String fullName = view.getUsernameField().getText().trim();
            String email = view.getEmailField().getText().trim();

            if (fullName.isEmpty() || email.isEmpty()) {
                view.message("Please enter your full name and email.");
                return;
            }

            if (password.length < 8 || password.length > 256) {
                view.message("Password must contain 8 to 256 characters.");
                return;
            }

            if (!Arrays.equals(password, confirmation)) {
                view.message("Passwords do not match.");
                return;
            }

            if (!view.acceptedTerms()) {
                view.message("Please accept the terms and privacy policy.");
                return;
            }

            User user = userDAO.registerUser(
                    fullName,
                    email,
                    password,
                    role
            );

            view.message("Registration successful!");
            
            onSuccess.run();
            view.dispose();

            if ("CUSTOMER".equals(role)) {
                new CustomerDiscoveryPage(user.getId()).setVisible(true);
            } else {
                new ServicesPage(user.getId()).setVisible(true);
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                view.message("An account with this email already exists.");
            } else {
                e.printStackTrace();
                view.message("Registration failed due to a database error.");
            }

        } catch (GeneralSecurityException e) {
            e.printStackTrace();
            view.message("Password security processing failed.");

        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            view.clearPasswords();
        }
    }
}
