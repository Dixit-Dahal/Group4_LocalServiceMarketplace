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
import java.util.ArrayList;
import java.util.List;
import model.Skill;

/**
 *
 * @author Kael
 */
public class SkillDAO {

    private static final int MAX_SKILLS = 10;

    private final MySQLConnection db = new MySQLConnection();

    // Get all skills saved by a provider
    public List<Skill> getProviderSkills(int providerId) {

        List<Skill> skills = new ArrayList<>();

        String sql = """
                SELECT provider_skill_id, provider_id, skill_name,
                       skill_logo, skill_description
                FROM provider_skills
                WHERE provider_id = ?
                ORDER BY skill_name
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, providerId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    skills.add(new Skill(
                            rs.getInt("provider_skill_id"),
                            rs.getInt("provider_id"),
                            rs.getString("skill_name"),
                            rs.getString("skill_logo"),
                            rs.getString("skill_description")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return skills;
    }

    // Add a predefined skill
    public boolean addPredefinedSkill(int providerId, String skillName) {
        return addSkill(providerId, skillName);
    }

    // Add a custom skill
    public boolean addCustomSkill(int providerId, String skillName) {
        return addSkill(providerId, skillName);
    }

    // Common method for adding skills
    private boolean addSkill(int providerId, String skillName) {

        if (skillName == null || skillName.trim().isEmpty()
                || skillName.trim().length() > 100) {
            return false;
        }

        String sql = """
                INSERT INTO provider_skills (provider_id, skill_name)
                SELECT ?, ?
                WHERE (
                    SELECT COUNT(*)
                    FROM provider_skills
                    WHERE provider_id = ?
                ) < ?
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, providerId);
            pst.setString(2, skillName.trim());
            pst.setInt(3, providerId);
            pst.setInt(4, MAX_SKILLS);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Edit skill name, logo and description
    public boolean updateSkill(int providerSkillId,
                               int providerId,
                               String newSkillName,
                               String newSkillLogo,
                               String newSkillDescription) {

        if (newSkillName == null || newSkillName.trim().isEmpty()
                || newSkillName.trim().length() > 100
                || newSkillLogo == null || newSkillLogo.trim().isEmpty()
                || newSkillDescription == null
                || newSkillDescription.trim().length() > 25) {
            return false;
        }

        String sql = """
                UPDATE provider_skills
                SET skill_name = ?,
                    skill_logo = ?,
                    skill_description = ?
                WHERE provider_skill_id = ?
                AND provider_id = ?
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, newSkillName.trim());
            pst.setString(2, newSkillLogo.trim());
            pst.setString(3, newSkillDescription.trim());
            pst.setInt(4, providerSkillId);
            pst.setInt(5, providerId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a saved skill
    public boolean deleteSkill(int providerSkillId, int providerId) {

        String sql = """
                DELETE FROM provider_skills
                WHERE provider_skill_id = ?
                AND provider_id = ?
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, providerSkillId);
            pst.setInt(2, providerId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get total number of skills
    public int getSkillCount(int providerId) {

        String sql = """
                SELECT COUNT(*)
                FROM provider_skills
                WHERE provider_id = ?
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, providerId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}