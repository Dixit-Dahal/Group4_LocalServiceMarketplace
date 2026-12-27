/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package group4_localservicemarketplace;

import controller.RegisterController;
import view.Register;

/**
 *
 * @author User
 */
public class Group4_LocalServiceMarketplace {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Register registerForm = new Register();
        RegisterController controller = new RegisterController(registerForm);
        controller.open();
    }
}