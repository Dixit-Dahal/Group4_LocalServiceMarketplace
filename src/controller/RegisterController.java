/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import model.UserData;
import view.Register;

/**
 *
 * @author acer
 */
public class RegisterController {
    private final UserDao userDao = new UserDao();
    private final Register userView;

    public RegisterController(Register userView) {
        this.userView = userView;
        userView.addAddUserListener(new AddUserListener());
    }

    public void open() {
        this.userView.setVisible(true);
    }

    public void close() {
        this.userView.dispose();
    }

    class AddUserListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = userView.getUsernameField().getText();
                String email = userView.getEmailField().getText();
                String password = userView.getPasswordField().getText();
                UserData user = new UserData(name, email, password);
                boolean check = userDao.signUp(user, true) < 0;

                if (check) {
                    JOptionPane.showMessageDialog(userView, "Duplicate user");
                } else {

                    JOptionPane.showMessageDialog(userView, "User registered successfully");
                }
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(userView, Database.MySqlConnection.explain(ex));
            } catch (java.security.GeneralSecurityException ex) {
                JOptionPane.showMessageDialog(userView, "Could not secure the password. Account not created.");
            }
        }
    }
}