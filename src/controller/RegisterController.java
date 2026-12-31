package controller;

import DAO.UserDao;
import Database.MySqlConnection;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import model.UserData;
import view.Register;

public final class RegisterController {
    private final UserDao users = new UserDao();
    private final Register view;

    public RegisterController(Register view) {
        this.view = view;
        view.onCustomer(e -> register(true));
        view.onProvider(e -> register(false));
        view.addLoginListener(() -> view.promptLogin(this::login));
    }

    public void open() { view.setVisible(true); }

    private void register(boolean customer) {
        final int id;
        char[] password = view.getPasswordField().getPassword();
        char[] repeat = view.confirmation();
        try (UserData user = new UserData(view.getUsernameField().getText(),
                view.getEmailField().getText(), password)) {
            user.validate(repeat, view.acceptedTerms());
            id = users.signUp(user, customer);
            if (id <= 0) {
                view.message(customer ? "Duplicate user. Email already registered." : "Email already registered.");
                return;
            }
        } catch (IllegalArgumentException ex) {
            view.message(ex.getMessage());
            return;
        } catch (SQLException ex) {
            view.message(MySqlConnection.explain(ex));
            return;
        } catch (GeneralSecurityException ex) {
            view.message("Could not secure the password. Account not created.");
            return;
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(repeat, '\0');
        }
        view.clearPasswords();
        openDashboard(id);
    }

    private void login(String email, char[] secret) {
        try {
            int id = users.login(email, secret);
            if (id <= 0) {
                view.message("Incorrect email or password.");
                return;
            }
            openDashboard(id);
        } catch (SQLException ex) {
            view.message(MySqlConnection.explain(ex));
        } catch (GeneralSecurityException ex) {
            view.message("Could not verify the password.");
        }
    }

    // Called only with a committed signup ID or a verified login ID.
    private void openDashboard(int id) {
        try {
            boolean provider = new DAO.BookingDao().isProvider(id);
            javax.swing.JFrame dashboard = provider
                    ? new view.CompleteBooking(id) : new view.ServiceRequest(id);
            dashboard.setVisible(true);
            view.dispose();
        } catch (SQLException ex) {
            view.message("Unable to open your dashboard. Please use Log in to retry.");
        }
    }
}