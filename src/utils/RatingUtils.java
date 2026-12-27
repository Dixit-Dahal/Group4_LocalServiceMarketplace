/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

/**
 *
 * @author asus
 */
public class RatingUtils {
    public static String generateStars(Double rating) {

        if (rating == null) {
            return "Not rated yet";
        }

        int filledStars = (int) Math.round(rating);
        StringBuilder stars = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            if (i < filledStars) {
                stars.append("\u2605");
            } else {
                stars.append("\u2606");
            }
        }

        return stars.toString();
    }
}
