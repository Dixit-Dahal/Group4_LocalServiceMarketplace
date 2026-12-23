/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author shresthashreejen
 */

import Database.MySQLConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.ReviewData;

public class ReviewDAO {

    private final MySQLConnection db = new MySQLConnection();

    public boolean submitReview(ReviewData review) {

        String sql = "INSERT INTO reviews "
                + "(service_id, user_id, rating, review_title, review_comment) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection con = null;

        try {
            con = db.openConnection();

            if (con == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, review.getServiceId());
                pst.setInt(2, review.getUserId());
                pst.setInt(3, review.getRating());
                pst.setString(4, review.getReviewTitle());
                pst.setString(5, review.getReviewComment());

                return pst.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error submitting review: " + e.getMessage());
            e.printStackTrace();
            return false;

        } finally {
            if (con != null) {
                db.closeConnection(con);
            }
        }
    }
}