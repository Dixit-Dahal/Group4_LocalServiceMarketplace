/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import model.Skill;
import java.awt.Frame;

/**
 *
 * @author Kael
 */
public class EditSkillDialog extends javax.swing.JDialog {

    private boolean saved = false;

    public EditSkillDialog(Frame parent, boolean modal) {
        this(parent, modal, null);
    }
    
    public void setDialogTitle(String title) {
    dialogTitleLabel.setText(title);
    setTitle(title);
    }
    
    // Show the correct skill input based on the selected type.
    public void showDefaultSkillInput(boolean isDefault) {
        defaultSkillComboBox.setVisible(isDefault);
        skillNameField.setVisible(!isDefault);
    }
    
    // Select the appropriate input when editing an existing skill.
    public void setSkillType(String skillType) {
    skillTypeComboBox.setSelectedItem(skillType);

    boolean isDefault = "Default Skills".equals(skillType);
    showDefaultSkillInput(isDefault);
    }

    // Populate the predefined skills dropdown.
    public void setDefaultSkillOptions(String[] skills) {
        defaultSkillComboBox.setModel(
            new javax.swing.DefaultComboBoxModel<>(skills)
        );
    }

    // Return the selected skill type.
    public String getSelectedSkillType() {
        return (String) skillTypeComboBox.getSelectedItem();
    }

    // Return the selected predefined skill.
    public String getSelectedDefaultSkill() {
        return (String) defaultSkillComboBox.getSelectedItem();
    }
    
    // Select a predefined skill when editing.
    public void setSelectedDefaultSkill(String skillName) {
    defaultSkillComboBox.setSelectedItem(skillName);
    }

    // Allow the Controller to access the skill type dropdown.
    public javax.swing.JComboBox<String> getSkillTypeComboBox() {
        return skillTypeComboBox;
    }
    
    public void loadDefaultSkills(String[] skills) {
    defaultSkillComboBox.setModel(
        new javax.swing.DefaultComboBoxModel<>(skills)
    );
    }
    
    public boolean isDefaultSkillSelected() {
    return "Default Skills".equals(
        skillTypeComboBox.getSelectedItem()
    );
}

    public EditSkillDialog(Frame parent, boolean modal, Skill skill) {
        super(parent, modal);

        initComponents();

        setSize(520, 470);
        setResizable(false);
        setLocationRelativeTo(parent);

        if (skill != null) {
            setSkill(skill);
        }
    }

    // Display existing skill information.
    public void setSkill(Skill skill) {
        if (skill == null) {
            return;
        }

        skillNameField.setText(skill.getSkillName());

        if (skill.getSkillLogo() != null) {
            logoComboBox.setSelectedItem(skill.getSkillLogo());
        }

        if (skill.getSkillDescription() != null) {
            descriptionField.setText(skill.getSkillDescription());
        }
    }

    // Get values entered by the user.
    public String getSkillName() {

    if ("Default Skills".equals(getSelectedSkillType())) {
        return getSelectedDefaultSkill();
    }

    return skillNameField.getText().trim();
    }

    public String getSkillLogo() {
        return (String) logoComboBox.getSelectedItem();
    }

    public String getSkillDescription() {
        return descriptionField.getText().trim();
    }

    // Allow Controller to access buttons.
    public javax.swing.JButton getSaveButton() {
        return saveButton;
    }

    public javax.swing.JButton getCancelButton() {
        return cancelButton;
    }

    // Controller manages the saved state.
    public void setSaved(boolean saved) {
        this.saved = saved;
    }

    public boolean isSaved() {
        return saved;
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        dialogTitleLabel = new javax.swing.JLabel();
        skillTypeLabel = new javax.swing.JLabel();
        skillTypeComboBox = new javax.swing.JComboBox<>();
        logoLabel = new javax.swing.JLabel();
        logoComboBox = new javax.swing.JComboBox<>();
        skillNameLabel = new javax.swing.JLabel();
        defaultSkillComboBox = new javax.swing.JComboBox<>();
        skillNameField = new javax.swing.JTextField();
        descriptionLabel = new javax.swing.JLabel();
        descriptionField = new javax.swing.JTextField();
        cancelButton = new javax.swing.JButton();
        saveButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Edit Skill");
        setPreferredSize(new java.awt.Dimension(520, 430));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dialogTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        dialogTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dialogTitleLabel.setText("Edit Skill");
        getContentPane().add(dialogTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 480, 35));

        skillTypeLabel.setText("Skill Type");
        getContentPane().add(skillTypeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 60, 150, 25));

        skillTypeComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Default Skills", "Custom Skill" }));
        skillTypeComboBox.addActionListener(this::skillTypeComboBoxActionPerformed);
        getContentPane().add(skillTypeComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, 440, 38));

        logoLabel.setText("Choose Logo");
        getContentPane().add(logoLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 140, 150, 25));

        logoComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "⚡", "⚒", "✿", "▣", "✨", "◎", "♧", "♨", "▤", "◈", "✦" }));
        getContentPane().add(logoComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 170, 440, 38));

        skillNameLabel.setText("Skill Name");
        getContentPane().add(skillNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, 440, 25));

        defaultSkillComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(defaultSkillComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 250, 440, 38));

        skillNameField.addActionListener(this::skillNameFieldActionPerformed);
        getContentPane().add(skillNameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 250, 440, 38));

        descriptionLabel.setText("Short Description (25 characters max)");
        getContentPane().add(descriptionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 300, 440, 25));
        getContentPane().add(descriptionField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 330, 440, 38));

        cancelButton.setText("Cancel");
        getContentPane().add(cancelButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 380, 110, 38));

        saveButton.setText("Save");
        getContentPane().add(saveButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 380, 110, 38));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void skillNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_skillNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_skillNameFieldActionPerformed

    private void skillTypeComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_skillTypeComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_skillTypeComboBoxActionPerformed

    /**
     * @param args the command line arguments
     */
   public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            EditSkillDialog dialog =
                    new EditSkillDialog(new javax.swing.JFrame(), true);

            dialog.setVisible(true);
        });
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancelButton;
    private javax.swing.JComboBox<String> defaultSkillComboBox;
    private javax.swing.JTextField descriptionField;
    private javax.swing.JLabel descriptionLabel;
    private javax.swing.JLabel dialogTitleLabel;
    private javax.swing.JComboBox<String> logoComboBox;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JButton saveButton;
    private javax.swing.JTextField skillNameField;
    private javax.swing.JLabel skillNameLabel;
    private javax.swing.JComboBox<String> skillTypeComboBox;
    private javax.swing.JLabel skillTypeLabel;
    // End of variables declaration//GEN-END:variables
}
