/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 *
 * @author asus
 */
public class ImageUtils {
    
    // Loads an image from the dynamic images directory.
    private static BufferedImage loadImage(String imagePath) {

        try {
            File file = new File("src/images/" + imagePath);

            BufferedImage image = ImageIO.read(file);

            if (image == null) {
                System.out.println("Unsupported image format: " + imagePath);
            }

            return image;

        } catch (IOException e) {
            System.out.println("Error loading image: " + e.getMessage());
            return null;
        }
    }

    // Resizes and center-crops an image to fit the specified dimensions.
    public static ImageIcon scaleImage(
        String imagePath, int width, int height) {

            BufferedImage originalImage = loadImage(imagePath);

            if (originalImage == null || width <= 0 || height <= 0) {
                return null;
            }

            double scale = Math.max(
                (double) width / originalImage.getWidth(),
                (double) height / originalImage.getHeight()
            );

            int scaledWidth = (int) (originalImage.getWidth() * scale);
            int scaledHeight = (int) (originalImage.getHeight() * scale);

            BufferedImage scaledImage = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2d = scaledImage.createGraphics();

            g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2d.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
            );

            int x = (width - scaledWidth) / 2;
            int y = (height - scaledHeight) / 2;

            g2d.drawImage(
                originalImage, x, y, scaledWidth, scaledHeight, null
            );

            g2d.dispose();

            return new ImageIcon(scaledImage);
        }
    
    // Resizes and crops an image into a circular profile picture.
    public static ImageIcon createCircularImage(
            String imagePath, int size) {

        BufferedImage originalImage = loadImage(imagePath);

        if (originalImage == null) {
            return null;
        }

        double scale = Math.max(
            (double) size / originalImage.getWidth(),
            (double) size / originalImage.getHeight()
        );

        int scaledWidth = (int) (originalImage.getWidth() * scale);
        int scaledHeight = (int) (originalImage.getHeight() * scale);

        int x = (size - scaledWidth) / 2;
        int y = (size - scaledHeight) / 2;

        BufferedImage circularImage = new BufferedImage(
            size, size, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = circularImage.createGraphics();

        g2d.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g2d.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2d.setClip(new Ellipse2D.Double(0, 0, size, size));

        g2d.drawImage(
            originalImage, x, y, scaledWidth, scaledHeight, null
        );

        g2d.dispose();

        return new ImageIcon(circularImage);
    }
}
