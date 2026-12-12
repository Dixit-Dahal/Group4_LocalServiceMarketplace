/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java
 */

package view;

import DAO.SkillDAO;
import model.Skill;
import java.util.List;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

/**
 *
 * @author Kael
 */
public class ManageProviderSkills extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ManageProviderSkills.class.getName());

    // Predefined skills
    private final String[] predefinedSkills = {
        "Home Cleaning",
        "Deep Cleaning",
        "Carpet Cleaning",
        "Window Cleaning",
        "Plumbing",
        "Electrical Repair",
        "Painting",
        "Furniture Assembly",
        "Carpentry",
        "Computer Repair",
        "Laptop Repair",
        "Software Installation",
        "Graphic Design",
        "Web Development",
        "Photography",
        "Tutoring",
        "Cooking",
        "Gardening",
        "Beauty Services",
        "Vehicle Repair"
    };

    private final int providerId = 3;
    private final SkillDAO skillDAO = new SkillDAO();

    // References to the 10 labels created manually in NetBeans Design
    private List<skillCard> skillCards = new ArrayList<>();

    public ManageProviderSkills() {
    initComponents();

    setResizable(false);
    setLocationRelativeTo(null);

    loadProviderSkills();
}

    // Load skills saved by the provider
    private void loadProviderSkills() {

        try {
            List<Skill> providerSkills =
                    skillDAO.getProviderSkills(providerId);

            displaySkills(providerSkills);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load provider skills.\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // Display saved skills using existing GUI components
    private void displaySkills(List<Skill> skills) {

    int skillCount = skills.size();

    skillCountLabel.setText(skillCount + "/10 Skills Added");

    // Clear previously displayed cards
    skillListPanel.removeAll();
    skillCards.clear();

    if (skills.isEmpty()) {

        emptySkillsLabel.setVisible(true);
        skillListPanel.add(emptySkillsLabel);

    } else {

        emptySkillsLabel.setVisible(false);

        for (Skill skill : skills) {

            skillCard card = new skillCard(
                skill.getSkillName(),
                "Showcase your " + skill.getSkillName().toLowerCase() + " expertise.",
                getSkillSymbol(skill.getSkillName()),

                e -> editSkill(skill),

                e -> deleteSkill(skill)
            );

            skillCards.add(card);
            skillListPanel.add(card);
        }
    }

    skillListPanel.revalidate();
    skillListPanel.repaint();
}

    
private String getSkillSymbol(String skillName) {

    String name = skillName.toLowerCase();

    if (name.contains("clean")) return "✨";
    if (name.contains("plumb")) return "🔧";
    if (name.contains("electrical")) return "⚡";
    if (name.contains("paint")) return "🎨";
    if (name.contains("computer") || name.contains("laptop")
            || name.contains("software") || name.contains("web")) return "💻";
    if (name.contains("garden")) return "🌱";
    if (name.contains("photo")) return "📷";
    if (name.contains("cook")) return "🍳";
    if (name.contains("vehicle")) return "🚗";
    if (name.contains("tutor")) return "📚";

    return "✦";
}


private void editSkill(Skill selectedSkill) {

    // Check for duplicate skill names before opening the dialog
    List<Skill> skills = skillDAO.getProviderSkills(providerId);

    EditSkillDialog dialog = new EditSkillDialog(
            this,
            true,
            selectedSkill
    );

    dialog.setVisible(true);

    // Stop if the user cancelled
    if (!dialog.isSaved()) {
        return;
    }

    String newSkillName = dialog.getUpdatedSkillName().trim();

    // Check whether the updated name already exists
    for (Skill skill : skills) {

        if (skill.getProviderSkillId()
                != selectedSkill.getProviderSkillId()
                && skill.getSkillName().equalsIgnoreCase(newSkillName)) {

            JOptionPane.showMessageDialog(
                    this,
                    "This skill already exists.",
                    "Duplicate Skill",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }
    }

    // Save all three updated fields
    boolean updated = skillDAO.updateSkill(
            selectedSkill.getProviderSkillId(),
            providerId,
            newSkillName,
            dialog.getUpdatedSkillLogo(),
            dialog.getUpdatedSkillDescription()
    );

    if (updated) {
        loadProviderSkills();
    } else {
        JOptionPane.showMessageDialog(
                this,
                "Unable to update skill. Please try again.",
                "Update Failed",
                JOptionPane.WARNING_MESSAGE
        );
    }
}


private void deleteSkill(Skill selectedSkill) {

    boolean deleted = skillDAO.deleteSkill(
            selectedSkill.getProviderSkillId(),
            providerId
    );

    if (deleted) {
        loadProviderSkills();
    } else {
        JOptionPane.showMessageDialog(
                this,
                "Unable to delete skill."
        );
    }
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        logoLabel1 = new javax.swing.JLabel();
        aboutButton = new javax.swing.JButton();
        homeButton = new javax.swing.JButton();
        menuButton = new javax.swing.JButton();
        profileButton = new javax.swing.JButton();
        mainContentPanel = new javax.swing.JPanel();
        jProgressBar = new javax.swing.JProgressBar();
        pageTitleLabel = new javax.swing.JLabel();
        pageSubtitleLabel = new javax.swing.JLabel();
        skillsDescriptionLabel = new javax.swing.JLabel();
        skillsCardPanel = new javax.swing.JPanel();
        jScrollPane = new javax.swing.JScrollPane();
        skillListPanel = new javax.swing.JPanel();
        emptySkillsLabel = new javax.swing.JLabel();
        skillCountLabel = new javax.swing.JLabel();
        addSkillButton = new javax.swing.JButton();
        skillHintLabel = new javax.swing.JLabel();
        skillsHeadingLabel = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        profileNoticeLabel = new javax.swing.JLabel();
        pageTitleLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        headerPanel.setBackground(new java.awt.Color(239, 248, 255));
        headerPanel.setMinimumSize(new java.awt.Dimension(1420, 76));
        headerPanel.setPreferredSize(new java.awt.Dimension(100, 80));
        headerPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        logoLabel1.setBackground(new java.awt.Color(255, 255, 255));
        logoLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logoLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/SetyuLogo.png"))); // NOI18N
        headerPanel.add(logoLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 220, 100));

        aboutButton.setBackground(new java.awt.Color(239, 248, 253));
        aboutButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        aboutButton.setForeground(new java.awt.Color(24, 59, 99));
        aboutButton.setText("About");
        aboutButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        aboutButton.setBorderPainted(false);
        aboutButton.setContentAreaFilled(false);
        aboutButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        aboutButton.setFocusPainted(false);
        aboutButton.addActionListener(this::aboutButtonActionPerformed);
        headerPanel.add(aboutButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 40, -1, -1));

        homeButton.setBackground(new java.awt.Color(239, 248, 253));
        homeButton.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        homeButton.setForeground(new java.awt.Color(25, 105, 180));
        homeButton.setText("Menu");
        homeButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        homeButton.setBorderPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        homeButton.setFocusPainted(false);
        homeButton.addActionListener(this::homeButtonActionPerformed);
        headerPanel.add(homeButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 40, -1, -1));

        menuButton.setBackground(new java.awt.Color(239, 248, 253));
        menuButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        menuButton.setForeground(new java.awt.Color(24, 59, 99));
        menuButton.setText("Home");
        menuButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        menuButton.setFocusPainted(false);
        menuButton.addActionListener(this::menuButtonActionPerformed);
        headerPanel.add(menuButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 40, -1, -1));

        profileButton.setBackground(new java.awt.Color(239, 248, 253));
        profileButton.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        profileButton.setForeground(new java.awt.Color(24, 59, 99));
        profileButton.setText("Profile");
        profileButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        profileButton.setBorderPainted(false);
        profileButton.setContentAreaFilled(false);
        profileButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        profileButton.setFocusPainted(false);
        profileButton.addActionListener(this::profileButtonActionPerformed);
        headerPanel.add(profileButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1330, 40, -1, -1));

        mainPanel.add(headerPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1440, 100));

        mainContentPanel.setBackground(new java.awt.Color(248, 250, 252));
        mainContentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        mainContentPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jProgressBar.setBackground(new java.awt.Color(228, 237, 251));
        jProgressBar.setMaximum(60);
        jProgressBar.setBorder(null);
        jProgressBar.setString("60%");
        jProgressBar.setStringPainted(true);
        mainContentPanel.add(jProgressBar, new org.netbeans.lib.awtextra.AbsoluteConstraints(36, 110, 1368, 56));

        pageTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        pageTitleLabel.setForeground(new java.awt.Color(35, 40, 50));
        pageTitleLabel.setText("Your Service & Skills");
        mainContentPanel.add(pageTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(55, 215, 450, 40));

        pageSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pageSubtitleLabel.setForeground(new java.awt.Color(110, 115, 125));
        pageSubtitleLabel.setText("Add atleast one service skill to publish your profile");
        mainContentPanel.add(pageSubtitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(55, 260, 600, 30));

        skillsDescriptionLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        skillsDescriptionLabel.setForeground(new java.awt.Color(110, 115, 125));
        skillsDescriptionLabel.setText("Manage the skills displayed on your public profile.");
        mainContentPanel.add(skillsDescriptionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(55, 300, 500, 25));

        skillsCardPanel.setBackground(new java.awt.Color(255, 255, 255));
        skillsCardPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 229, 235)));
        skillsCardPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        skillListPanel.setBackground(new java.awt.Color(255, 255, 255));
        skillListPanel.setLayout(new javax.swing.BoxLayout(skillListPanel, javax.swing.BoxLayout.X_AXIS));

        emptySkillsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        emptySkillsLabel.setForeground(new java.awt.Color(145, 150, 160));
        emptySkillsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        emptySkillsLabel.setText("No skills added yet. Click \"+ Add Skill\" to get started.");
        emptySkillsLabel.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        emptySkillsLabel.setPreferredSize(new java.awt.Dimension(550, 35));
        skillListPanel.add(emptySkillsLabel);

        jScrollPane.setViewportView(skillListPanel);

        skillsCardPanel.add(jScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 240, 1320, 275));

        skillCountLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        skillCountLabel.setForeground(new java.awt.Color(0, 56, 136));
        skillCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        skillCountLabel.setText("0/10 Skills Added");
        skillsCardPanel.add(skillCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 90, 228, 30));

        addSkillButton.setBackground(new java.awt.Color(228, 237, 251));
        addSkillButton.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        addSkillButton.setForeground(new java.awt.Color(0, 56, 136));
        addSkillButton.setText("+  Add  New Skill");
        addSkillButton.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(156, 192, 247)));
        addSkillButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        addSkillButton.addActionListener(this::addSkillButtonActionPerformed);
        skillsCardPanel.add(addSkillButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 20, 228, 64));

        skillHintLabel.setForeground(new java.awt.Color(130, 140, 155));
        skillHintLabel.setText("Add up to 10 skills to showcase your expertise to customers.");
        skillsCardPanel.add(skillHintLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 190, 350, 22));

        skillsHeadingLabel.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        skillsHeadingLabel.setForeground(new java.awt.Color(35, 40, 50));
        skillsHeadingLabel.setText("Your Added Skills");
        skillsCardPanel.add(skillsHeadingLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 300, 35));

        jButton1.setBackground(new java.awt.Color(0, 56, 136));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Save & Continue");
        jButton1.addActionListener(this::jButton1ActionPerformed);
        skillsCardPanel.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 590, 340, 68));

        profileNoticeLabel.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        profileNoticeLabel.setForeground(new java.awt.Color(90, 106, 130));
        profileNoticeLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profileNoticeLabel.setText("Minimum 1 skill required to publish");
        skillsCardPanel.add(profileNoticeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 550, 340, 30));

        mainContentPanel.add(skillsCardPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(36, 201, 1368, 679));

        pageTitleLabel1.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        pageTitleLabel1.setForeground(new java.awt.Color(35, 40, 50));
        pageTitleLabel1.setText("Profile 60% Complete");
        mainContentPanel.add(pageTitleLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 30, 450, 50));

        mainPanel.add(mainContentPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 94, 1440, 930));

        getContentPane().add(mainPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1440, 1024));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void aboutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_aboutButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_aboutButtonActionPerformed

    private void homeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_homeButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_homeButtonActionPerformed

    private void menuButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_menuButtonActionPerformed

    private void profileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profileButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profileButtonActionPerformed

    private void addSkillButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addSkillButtonActionPerformed
        // TODO add your handling code here:
    int skillCount = skillDAO.getSkillCount(providerId);

    if (skillCount >= 10) {
        JOptionPane.showMessageDialog(
                this,
                "You can add a maximum of 10 skills.",
                "Skill Limit Reached",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    String[] skillOptions = java.util.Arrays.copyOf(
            predefinedSkills,
            predefinedSkills.length + 1
    );

    skillOptions[skillOptions.length - 1] = "Enter a Custom Skill";

    String selectedSkill = (String) JOptionPane.showInputDialog(
            this,
            "Choose a skill to add:",
            "Add Skill",
            JOptionPane.PLAIN_MESSAGE,
            null,
            skillOptions,
            skillOptions[0]
    );

    if (selectedSkill == null) {
        return;
    }

    String skillToAdd;

    if (selectedSkill.equals("Enter a Custom Skill")) {

        String customSkill = JOptionPane.showInputDialog(
                this,
                "Enter your skill name:",
                "Custom Skill",
                JOptionPane.PLAIN_MESSAGE
        );

        if (customSkill == null) {
            return;
        }

        skillToAdd = customSkill.trim();

        if (skillToAdd.isEmpty() || skillToAdd.length() > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a skill name between 1 and 100 characters.",
                    "Invalid Skill",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

    } else {
        skillToAdd = selectedSkill;
    }

    boolean added;

    if (selectedSkill.equals("Enter a Custom Skill")) {
        added = skillDAO.addCustomSkill(providerId, skillToAdd);
    } else {
        added = skillDAO.addPredefinedSkill(providerId, skillToAdd);
    }

    if (added) {
        loadProviderSkills();
    } else {
        JOptionPane.showMessageDialog(
                this,
                "Unable to add. Skill already exists.",
                "Unable to Add Skill",
                JOptionPane.WARNING_MESSAGE
        );
    }
    }//GEN-LAST:event_addSkillButtonActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

 
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info :
                    javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

        } catch (ReflectiveOperationException |
                 javax.swing.UnsupportedLookAndFeelException ex) {

            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() ->
                new ManageProviderSkills().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton aboutButton;
    private javax.swing.JButton addSkillButton;
    private javax.swing.JLabel emptySkillsLabel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton homeButton;
    private javax.swing.JButton jButton1;
    private javax.swing.JProgressBar jProgressBar;
    private javax.swing.JScrollPane jScrollPane;
    private javax.swing.JLabel logoLabel1;
    private javax.swing.JPanel mainContentPanel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JButton menuButton;
    private javax.swing.JLabel pageSubtitleLabel;
    private javax.swing.JLabel pageTitleLabel;
    private javax.swing.JLabel pageTitleLabel1;
    private javax.swing.JButton profileButton;
    private javax.swing.JLabel profileNoticeLabel;
    private javax.swing.JLabel skillCountLabel;
    private javax.swing.JLabel skillHintLabel;
    private javax.swing.JPanel skillListPanel;
    private javax.swing.JPanel skillsCardPanel;
    private javax.swing.JLabel skillsDescriptionLabel;
    private javax.swing.JLabel skillsHeadingLabel;
    // End of variables declaration//GEN-END:variables
}
