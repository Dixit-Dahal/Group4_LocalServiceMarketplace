/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 *
 * @author asus
 */
public class ImageUtilsTest {
     public static void main(String[] args) {

        JFrame frame = new JFrame("Image Test");

        JLabel imageLabel = new JLabel();

        ImageIcon image = ImageUtils.scaleImage(
            "products/plumbing.jpg", 400, 250
        );

        imageLabel.setIcon(image);

        frame.add(imageLabel);

        frame.setSize(450, 300);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }
}
