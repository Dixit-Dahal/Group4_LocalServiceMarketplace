/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import model.Skill;
import java.awt.Frame;
import javax.swing.JOptionPane;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author Kael
 */
public class EditSkillDialog extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger
            = java.util.logging.Logger.getLogger(EditSkillDialog.class.getName());

    private boolean saved = false;

    private String updatedSkillName;
    private String updatedSkillLogo;
    private String updatedSkillDescription;

    public EditSkillDialog(Frame parent, boolean modal) {
        this(parent, modal, null);
    }

    public EditSkillDialog(Frame parent, boolean modal, Skill skill) {
        super(parent, modal);

        initComponents();

        setLocationRelativeTo(parent);

        // Clear the design-time sample text
        skillNameField.setText("");
        descriptionField.setText("");

        // Limit description to 25 characters
        ((AbstractDocument) descriptionField.getDocument())
                .setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(FilterBypass fb, int offset,
                    String string, AttributeSet attr)
                    throws BadLocationException {

                if (string != null
                        && fb.getDocument().getLength() + string.length() <= 25) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length,
                    String text, AttributeSet attrs)
                    throws BadLocationException {

                int currentLength = fb.getDocument().getLength();
                int newLength = currentLength - length
                        + (text == null ? 0 : text.length());

                if (newLength <= 25) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });

        // Load selected skill information
        if (skill != null) {

            skillNameField.setText(skill.getSkillName());

            String logo = skill.getSkillLogo();

            if (logo == null || logo.isEmpty()) {
                logo = getDefaultLogo(skill.getSkillName());
            }

            logoComboBox.setSelectedItem(logo);

            String description = skill.getSkillDescription();

            if (description == null || description.isEmpty()) {
                description = getDefaultDescription(skill.getSkillName());
            }

            descriptionField.setText(description);
        }

        // Cancel button
        cancelButton.addActionListener(e -> dispose());

        // Save button
        saveButton.addActionListener(e -> saveSkill());
    }

    // Default logo based on skill name
    private String getDefaultLogo(String skillName) {

        String name = skillName.toLowerCase();

        if (name.contains("clean")) return "✨";
        if (name.contains("plumb")) return "🔧";
        if (name.contains("electrical")) return "⚡";
        if (name.contains("paint")) return "🎨";

        if (name.contains("computer") || name.contains("laptop")
                || name.contains("software") || name.contains("web")) {
            return "💻";
        }

        if (name.contains("garden")) return "🌱";
        if (name.contains("photo")) return "📷";
        if (name.contains("cook")) return "🍳";
        if (name.contains("vehicle")) return "🚗";
        if (name.contains("tutor")) return "📚";

        return "✦";
    }

    // Default description stored in Java source
    private String getDefaultDescription(String skillName) {

        String name = skillName.toLowerCase();

        if (name.contains("clean")) return "Clean and tidy spaces";
        if (name.contains("plumb")) return "Reliable plumbing work";
        if (name.contains("electrical")) return "Safe electrical repairs";
        if (name.contains("paint")) return "Quality painting work";

        if (name.contains("computer") || name.contains("laptop")) {
            return "Computer repair expert";
        }

        if (name.contains("software")) return "Software installation";
        if (name.contains("web")) return "Creative web solutions";
        if (name.contains("garden")) return "Beautiful garden care";
        if (name.contains("photo")) return "Professional photography";
        if (name.contains("cook")) return "Fresh homemade meals";
        if (name.contains("vehicle")) return "Vehicle repair expert";
        if (name.contains("tutor")) return "Personalized tutoring";

        return "Skilled service provider";
    }

    // Save entered information
    private void saveSkill() {

        String name = skillNameField.getText().trim();
        String description = descriptionField.getText().trim();
        String logo = (String) logoComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Skill name cannot be empty.",
                    "Invalid Skill Name",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (name.length() > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "Skill name cannot exceed 100 characters.",
                    "Invalid Skill Name",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (description.length() > 25) {
            JOptionPane.showMessageDialog(
                    this,
                    "Description cannot exceed 25 characters.",
                    "Invalid Description",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (logo == null || logo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a logo.",
                    "Missing Logo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        updatedSkillName = name;
        updatedSkillLogo = logo;
        updatedSkillDescription = description;

        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public String getUpdatedSkillName() {
        return updatedSkillName;
    }

    public String getUpdatedSkillLogo() {
        return updatedSkillLogo;
    }

    public String getUpdatedSkillDescription() {
        return updatedSkillDescription;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        dialogTitleLabel = new javax.swing.JLabel();
        logoLabel = new javax.swing.JLabel();
        logoComboBox = new javax.swing.JComboBox<>();
        skillNameLabel = new javax.swing.JLabel();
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

        logoLabel.setText("Choose Logo");
        getContentPane().add(logoLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 85, 150, 25));

        logoComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "⚡", "🔧", "🎨", "💻", "✨", "📷", "🌱", "🍳", "📚", "🚗" }));
        getContentPane().add(logoComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 115, 440, 40));

        skillNameLabel.setText("Skill Name");
        getContentPane().add(skillNameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 175, 440, 25));

        skillNameField.setText("Electrical Repair");
        getContentPane().add(skillNameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 205, 440, 38));

        descriptionLabel.setText("Short Description (25 characters max)");
        getContentPane().add(descriptionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 265, 440, 25));

        descriptionField.setText("jTextField2");
        getContentPane().add(descriptionField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 295, 440, 38));

        cancelButton.setText("Cancel");
        getContentPane().add(cancelButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 360, 110, 38));

        saveButton.setText("Save");
        getContentPane().add(saveButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 360, 110, 38));

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
    private javax.swing.JTextField descriptionField;
    private javax.swing.JLabel descriptionLabel;
    private javax.swing.JLabel dialogTitleLabel;
    private javax.swing.JComboBox<String> logoComboBox;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JButton saveButton;
    private javax.swing.JTextField skillNameField;
    private javax.swing.JLabel skillNameLabel;
    // End of variables declaration//GEN-END:variables
}
