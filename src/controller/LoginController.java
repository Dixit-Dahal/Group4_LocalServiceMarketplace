package controller;

import DAO.UserDAO;
import java.awt.Window;
import javax.swing.JOptionPane;
import model.User;
import view.CustomerDiscoveryPage;
import view.ServicesPage;

public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    // 1. Standard "Log in" button
    public void handleLogin(Window loginWindow, String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Please enter both email and password.",
                    "Login Status",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User user = userDAO.loginUser(email.trim(), password);
        if (user != null) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Login successful! Welcome, " + user.getEmail(),
                    "Login Status",
                    JOptionPane.INFORMATION_MESSAGE
            );
            loginWindow.dispose();
            if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
                new CustomerDiscoveryPage(user.getId()).setVisible(true);
            } else if ("PROVIDER".equalsIgnoreCase(user.getRole())) {
                new ServicesPage(user.getId()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Your account has an unsupported role.",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE
                );
}
            
        } else {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Login failed: Invalid email or password.",
                    "Login Status",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // 2. "Continue as an Admin" button
    public void handleAdminLogin(Window loginWindow, String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Please enter admin email and password.",
                    "Admin Login Status",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User admin = userDAO.loginAdmin(email.trim(), password);
        if (admin != null) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Admin login successful!",
                    "Admin Login Status",
                    JOptionPane.INFORMATION_MESSAGE
            );
//            loginWindow.dispose();
//            new CustomerDiscoveryPage().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Admin login failed: Invalid credentials or not an admin.",
                    "Admin Login Status",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // 3. "Forget password?" button
    public void handleForgotPassword(Window loginWindow) {
        String email = JOptionPane.showInputDialog(
                loginWindow,
                "Enter your registered email:"
        );
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        String cleanEmail = email.trim();
        if (!userDAO.emailExists(cleanEmail)) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "No account found with that email.",
                    "Forgot Password",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String newPassword = JOptionPane.showInputDialog(
                loginWindow,
                "Enter your new password:"
        );
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return;
        }

        boolean updated = userDAO.resetPassword(cleanEmail, newPassword.trim());
        if (updated) {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Password updated successfully!",
                    "Forgot Password",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    loginWindow,
                    "Failed to update password.",
                    "Forgot Password",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
        
    // 4. "Continue with Google" button
    public void handleGoogleLogin(Window loginWindow) {

        GoogleAuthController googleAuth = new GoogleAuthController();

        googleAuth.authenticate(
                identity -> javax.swing.SwingUtilities.invokeLater(() -> {

                    String cleanEmail = identity.getEmail()
                            .trim()
                            .toLowerCase();

                    User user = userDAO.findGoogleUserByEmail(cleanEmail);

                    if (user != null) {

                        JOptionPane.showMessageDialog(
                                loginWindow,
                                "Google login successful! Welcome, "
                                + identity.getName(),
                                "Login Successful",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        loginWindow.dispose();

                        if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
                            new CustomerDiscoveryPage(user.getId()).setVisible(true);

                        } else if ("PROVIDER".equalsIgnoreCase(user.getRole())) {
                            new ServicesPage(user.getId()).setVisible(true);

                        } else {
                            JOptionPane.showMessageDialog(
                                    null,
                                    "Your account has an unsupported role.",
                                    "Login Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } else {

                        JOptionPane.showMessageDialog(
                                loginWindow,
                                "No existing marketplace account was found for "
                                + cleanEmail + ". Please register first.",
                                "Account Not Found",
                                JOptionPane.WARNING_MESSAGE
                        );

                        openRegister(loginWindow);
                    }
                }),

                error -> javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                loginWindow,
                                error,
                                "Google Sign-In Failed",
                                JOptionPane.ERROR_MESSAGE
                        )
                )
        );
    }
    

    // 5. "Sign up" button
    public void openRegister(Window loginWindow) {

        view.Register registerWindow = new view.Register();

        RegisterController registerController = new RegisterController(
                registerWindow,
                () -> {
                    registerWindow.dispose();
                    loginWindow.setVisible(true);
                },
                loginWindow::dispose
        );

        loginWindow.setVisible(false);
        registerController.open();
    }
}