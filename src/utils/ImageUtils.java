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


import com.github.weisj.jsvg.*;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;

import java.awt.Component;
import java.awt.Graphics;
import java.net.URL;

import javax.swing.Icon;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.UUID;

/**
 *
 * @author asus
 */
public class ImageUtils {
    
    // Loads an image from the specified project-relative path.
private static BufferedImage loadImage(String imagePath) {

    if (imagePath == null || imagePath.trim().isEmpty()) {
        return null;
    }

    File file = new File("src", imagePath);

    // Support filenames stored without the images/ prefix.
    if (!file.exists() && !imagePath.startsWith("view/")
            && !imagePath.startsWith("images/")) {
        file = new File("src/images", imagePath);
    }

    try {
        System.out.println("Loading image: " + file.getAbsolutePath());

        BufferedImage image = ImageIO.read(file);

        if (image == null) {
            System.out.println("Unsupported image format: " + imagePath);
        }

        return image;

    } catch (IOException e) {
        System.out.println("Failed image path: " + file.getAbsolutePath());
        e.printStackTrace();
        return null;
    }
}
    // Copies an uploaded image into the project's images directory.
    public static String saveImage(File imageFile) {

        if (imageFile == null || !imageFile.isFile()) {
            return null;
        }

        String fileName = imageFile.getName();
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1)
                .toLowerCase();

        if (!extension.equals("jpg")
                && !extension.equals("jpeg")
                && !extension.equals("png")) {
            return null;
        }

        try {
            BufferedImage image = ImageIO.read(imageFile);

            if (image == null) {
                return null;
            }

            Path imageDirectory = Paths.get("src", "images");
            Files.createDirectories(imageDirectory);

            String newFileName = UUID.randomUUID() + "." + extension;

            Path destination = imageDirectory.resolve(newFileName);

            Files.copy(imageFile.toPath(), destination);

            return newFileName;

        } catch (IOException e) {
            System.out.println("Error saving image: " + e.getMessage());
            return null;
        }
    }

    
    
    // Resizes and center-crops an image using high-quality multi-step scaling.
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

        int targetWidth = (int) Math.ceil(
                originalImage.getWidth() * scale
        );

        int targetHeight = (int) Math.ceil(
                originalImage.getHeight() * scale
        );

        BufferedImage currentImage = originalImage;

        while (currentImage.getWidth() > targetWidth * 2
                || currentImage.getHeight() > targetHeight * 2) {

            int newWidth = Math.max(
                    targetWidth,
                    currentImage.getWidth() / 2
            );

            int newHeight = Math.max(
                    targetHeight,
                    currentImage.getHeight() / 2
            );

            BufferedImage resized = new BufferedImage(
                    newWidth, newHeight, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2d = resized.createGraphics();

            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2d.drawImage(
                    currentImage, 0, 0, newWidth, newHeight, null
            );

            g2d.dispose();
            currentImage = resized;
        }

        BufferedImage finalImage = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = finalImage.createGraphics();

        g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g2d.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        int x = (width - targetWidth) / 2;
        int y = (height - targetHeight) / 2;

        g2d.drawImage(
                currentImage, x, y, targetWidth, targetHeight, null
        );

        g2d.dispose();

        return new ImageIcon(finalImage);
    }
    
    // Scales an image proportionally without cropping any part of it.
    public static ImageIcon scaleImageFit(
            String imagePath, int width, int height) {

        BufferedImage originalImage = loadImage(imagePath);

        if (originalImage == null || width <= 0 || height <= 0) {
            return null;
        }

        double scale = Math.min(
                (double) width / originalImage.getWidth(),
                (double) height / originalImage.getHeight()
        );

        int scaledWidth = (int) (originalImage.getWidth() * scale);
        int scaledHeight = (int) (originalImage.getHeight() * scale);

        BufferedImage resizedImage = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = resizedImage.createGraphics();

        g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        int x = (width - scaledWidth) / 2;
        int y = (height - scaledHeight) / 2;

        g2d.drawImage(
                originalImage, x, y, scaledWidth, scaledHeight, null
        );

        g2d.dispose();

        return new ImageIcon(resizedImage);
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
    
    
    public static Icon loadSvgIcon(String fileName, int width, int height) {

        URL svgUrl = ImageUtils.class.getResource(
              "/view/icons/" + fileName
        );

        if (svgUrl == null) {
            throw new IllegalArgumentException(
                    "SVG file not found: " + fileName
            );
        }

        SVGDocument document = new SVGLoader().load(svgUrl);

        if (document == null) {
            throw new IllegalArgumentException(
                    "Could not load SVG: " + fileName
            );
        }

        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics,
                    int x, int y) {

                Graphics2D g2 = (Graphics2D) graphics.create();

                document.render(
                        component,
                        g2,
                        new ViewBox(x, y, width, height)
                );

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return width;
            }

            @Override
            public int getIconHeight() {
                return height;
            }
        };
    }
    
    // Resizes and center-crops an externally selected image.
    public static ImageIcon scaleImage(
            File imageFile, int width, int height) {

        try {
            BufferedImage originalImage = ImageIO.read(imageFile);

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

        } catch (IOException e) {
            System.out.println("Error previewing image: " + e.getMessage());
            return null;
        }
    }

}
