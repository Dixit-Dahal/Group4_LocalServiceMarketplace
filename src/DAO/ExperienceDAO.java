/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import database.MySQLConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import model.Experience;

/**
 *
 * @author Kael
 */
public class ExperienceDAO {

    private final MySQLConnection db = new MySQLConnection();

    // Get all experience records belonging to a provider
    public List<Experience> getProviderExperience(int providerId) {

        List<Experience> experiences = new ArrayList<>();

        String sql = "SELECT * FROM provider_experience "
                   + "WHERE provider_id = ? "
                   + "ORDER BY start_date DESC";

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, providerId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Date sqlStartDate = rs.getDate("start_date");
                    Date sqlEndDate = rs.getDate("end_date");

                    Experience experience = new Experience(
                            rs.getInt("experience_id"),
                            rs.getInt("provider_id"),
                            rs.getString("job_title"),
                            rs.getString("company_name"),
                            sqlStartDate.toLocalDate(),
                            sqlEndDate != null
                                    ? sqlEndDate.toLocalDate()
                                    : null,
                            rs.getString("description")
                    );

                    experiences.add(experience);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return experiences;
    }

    // Add a new experience record
    public boolean addExperience(Experience experience) {

        String sql = "INSERT INTO provider_experience "
                   + "(provider_id, job_title, company_name, "
                   + "start_date, end_date, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, experience.getProviderId());
            pst.setString(2, experience.getJobTitle());
            pst.setString(3, experience.getCompanyName());
            pst.setDate(4, Date.valueOf(experience.getStartDate()));

            if (experience.getEndDate() != null) {
                pst.setDate(5, Date.valueOf(experience.getEndDate()));
            } else {
                pst.setNull(5, java.sql.Types.DATE);
            }

            pst.setString(6, experience.getDescription());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update an existing experience record
    public boolean updateExperience(Experience experience) {

        String sql = "UPDATE provider_experience SET "
                   + "job_title = ?, company_name = ?, "
                   + "start_date = ?, end_date = ?, description = ? "
                   + "WHERE experience_id = ? AND provider_id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, experience.getJobTitle());
            pst.setString(2, experience.getCompanyName());
            pst.setDate(3, Date.valueOf(experience.getStartDate()));

            if (experience.getEndDate() != null) {
                pst.setDate(4, Date.valueOf(experience.getEndDate()));
            } else {
                pst.setNull(4, java.sql.Types.DATE);
            }

            pst.setString(5, experience.getDescription());
            pst.setInt(6, experience.getExperienceId());
            pst.setInt(7, experience.getProviderId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete an experience record
    public boolean deleteExperience(int experienceId, int providerId) {

        String sql = "DELETE FROM provider_experience "
                   + "WHERE experience_id = ? AND provider_id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, experienceId);
            pst.setInt(2, providerId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
