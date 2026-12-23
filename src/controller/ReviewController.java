/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author shresthashreejen
 */
import DAO.ReviewDAO;
import model.ReviewData;
import javax.swing.JToggleButton;
import javax.swing.JLabel;


public class ReviewController {

    private final ReviewDAO reviewDAO = new ReviewDAO();

     private int selectedRating = 0;

    public void selectRating(
            int rating,
            JToggleButton[] stars,
            JLabel ratingText) {

        if (rating < 1 || rating > 5) {
            return;
        }

        selectedRating = rating;

        for (int i = 0; i < stars.length; i++) {
            stars[i].setSelected(i < rating);
        }

        ratingText.setText(rating + " out of 5 stars");
    }

    public int getSelectedRating() {
        return selectedRating;
    }
    
    public boolean submitReview(
            int serviceId,
            int userId,
            int rating,
            String title,
            String experience) {

        if (serviceId <= 0 || userId <= 0) {
            return false;
        }

        if (rating < 1 || rating > 5) {
            return false;
        }

        if (title == null || title.trim().isEmpty()) {
            return false;
        }

        if (experience == null || experience.trim().isEmpty()) {
            return false;
        }

        if (title.trim().length() > 150 ||
                experience.trim().length() > 500) {
            return false;
        }

        ReviewData review = new ReviewData(
                serviceId,
                userId,
                rating,
                title.trim(),
                experience.trim()
        );

        return reviewDAO.submitReview(review);
    }
}
