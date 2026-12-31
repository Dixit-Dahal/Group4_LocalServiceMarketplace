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
        char[] password = view.getPasswordField().getPassword();
        char[] repeat = view.confirmation();
        try (UserData user = new UserData(view.getUsernameField().getText(),
                view.getEmailField().getText(), password)) {
            user.validate(repeat, view.acceptedTerms());
            if (users.signUp(user, customer) > 0)
                view.message(customer ? "User registered successfully" : "Provider registered. Log in to continue.");
            else
                view.message(customer ? "Duplicate user. Email already registered." : "Email already registered.");
        } catch (IllegalArgumentException ex) {
            view.message(ex.getMessage());
        } catch (SQLException ex) {
            view.message(MySqlConnection.explain(ex));
        } catch (GeneralSecurityException ex) {
            view.message("Could not secure the password. Account not created.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(repeat, '\0');
        }
    }

    private void login(String email, char[] secret) {
        try {
            int id = users.login(email, secret);
            if (id <= 0) {
                view.message("Incorrect email or password.");
                return;
            }
            javax.swing.JFrame next = new DAO.BookingDao().isProvider(id)
                    ? new view.CompleteBooking(id) : new view.ServiceRequest(id);
            next.setVisible(true);
            view.dispose();
        } catch (SQLException ex) {
            view.message(MySqlConnection.explain(ex));
        } catch (GeneralSecurityException ex) {
            view.message("Could not verify the password.");
        }
    }
}