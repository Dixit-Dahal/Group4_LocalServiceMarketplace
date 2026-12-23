/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author shresthashreejen
 */


public class ReviewData {

    private int reviewId;
    private int serviceId;
    private int userId;
    private int rating;
    private String reviewTitle;
    private String reviewComment;

    public ReviewData(int serviceId, int userId, int rating,
                      String reviewTitle, String reviewComment) {
        this.serviceId = serviceId;
        this.userId = userId;
        this.rating = rating;
        this.reviewTitle = reviewTitle;
        this.reviewComment = reviewComment;
    }

    public int getReviewId() {
        return reviewId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public int getUserId() {
        return userId;
    }

    public int getRating() {
        return rating;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public String getReviewComment() {
        return reviewComment;
    }
}

