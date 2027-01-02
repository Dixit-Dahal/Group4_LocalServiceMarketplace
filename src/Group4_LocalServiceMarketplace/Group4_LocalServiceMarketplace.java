/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Group4_LocalServiceMarketplace;

/**
 *
 * @author asus
 */
public class Group4_LocalServiceMarketplace {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            view.login loginPage = new view.login();
            loginPage.setLocationRelativeTo(null);
            loginPage.setVisible(true);
        });
    }
    
}
