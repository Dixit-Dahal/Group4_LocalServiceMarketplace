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
                SELECT provider_skill_id, provider_id, skill_name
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
                            rs.getString("skill_name")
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

    // Update only the skill name
    public boolean updateSkill(int providerSkillId,
                               int providerId,
                               String newSkillName) {

        if (newSkillName == null || newSkillName.trim().isEmpty()
                || newSkillName.trim().length() > 100) {
            return false;
        }

        String sql = """
                UPDATE provider_skills
                SET skill_name = ?
                WHERE provider_skill_id = ?
                AND provider_id = ?
                """;

        try (Connection conn = db.openConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, newSkillName.trim());
            pst.setInt(2, providerSkillId);
            pst.setInt(3, providerId);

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
    
    // Save all pending skill changes in one transaction.
    public boolean saveProviderSkills(
            int providerId,
            List<Skill> originalSkills,
            List<Skill> pendingSkills) {

        String insertSQL = """
                INSERT INTO provider_skills
                (provider_id, skill_name, skill_logo, skill_description)
                VALUES (?, ?, ?, ?)
                """;

        String updateSQL = """
                UPDATE provider_skills
                SET skill_name = ?, skill_logo = ?, skill_description = ?
                WHERE provider_skill_id = ? AND provider_id = ?
                """;

        String deleteSQL = """
                DELETE FROM provider_skills
                WHERE provider_skill_id = ? AND provider_id = ?
                """;

        try (Connection conn = db.openConnection()) {

            conn.setAutoCommit(false);

            try {
                // Update existing skills and insert new ones.
                for (Skill skill : pendingSkills) {

                    if (skill.getProviderSkillId() > 0) {

                        try (PreparedStatement pst =
                                conn.prepareStatement(updateSQL)) {

                            pst.setString(1, skill.getSkillName());
                            pst.setString(2, skill.getSkillLogo());
                            pst.setString(3, skill.getSkillDescription());
                            pst.setInt(4, skill.getProviderSkillId());
                            pst.setInt(5, providerId);

                            pst.executeUpdate();
                        }

                    } else {

                        try (PreparedStatement pst =
                                conn.prepareStatement(
                                        insertSQL,
                                        java.sql.Statement.RETURN_GENERATED_KEYS)) {

                            pst.setInt(1, providerId);
                            pst.setString(2, skill.getSkillName());
                            pst.setString(3, skill.getSkillLogo());
                            pst.setString(4, skill.getSkillDescription());

                            pst.executeUpdate();

                            try (ResultSet rs = pst.getGeneratedKeys()) {
                                if (rs.next()) {
                                    skill.setProviderSkillId(rs.getInt(1));
                                }
                            }
                        }
                    }
                }

                // Delete skills removed from the pending list.
                for (Skill original : originalSkills) {

                    boolean stillExists = false;

                    for (Skill pending : pendingSkills) {
                        if (pending.getProviderSkillId()
                                == original.getProviderSkillId()) {
                            stillExists = true;
                            break;
                        }
                    }

                    if (!stillExists) {
                        try (PreparedStatement pst =
                                conn.prepareStatement(deleteSQL)) {

                            pst.setInt(1, original.getProviderSkillId());
                            pst.setInt(2, providerId);
                            pst.executeUpdate();
                        }
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
