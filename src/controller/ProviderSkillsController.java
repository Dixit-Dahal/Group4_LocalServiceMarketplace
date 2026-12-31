
package controller;

import DAO.SkillDAO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Skill;
import view.EditSkillDialog;
import view.ManageProviderSkills;
import view.skillCard;

public class ProviderSkillsController {

    private final SkillDAO skillDAO;
    private final int providerId;
    private final ManageProviderSkills view;

    // Holds pending changes until Save & Continue is clicked.
    private List<Skill> pendingSkills = new ArrayList<>();

    // Original database records, kept for comparison when saving.
    private List<Skill> originalSkills = new ArrayList<>();

    private final String[] predefinedSkills = {
        "Home Cleaning", "Deep Cleaning", "Carpet Cleaning",
        "Window Cleaning", "Plumbing", "Electrical Repair",
        "Painting", "Furniture Assembly", "Carpentry",
        "Computer Repair", "Laptop Repair", "Software Installation",
        "Graphic Design", "Web Development", "Photography",
        "Tutoring", "Cooking", "Gardening",
        "Beauty Services", "Vehicle Repair"
    };

    public ProviderSkillsController(int providerId, ManageProviderSkills view) {
        this.providerId = providerId;
        this.view = view;
        this.skillDAO = new SkillDAO();

        // Load saved database skills into the temporary list.
        List<Skill> savedSkills = skillDAO.getProviderSkills(providerId);

        for (Skill skill : savedSkills) {

            originalSkills.add(new Skill(
                    skill.getProviderSkillId(),
                    skill.getProviderId(),
                    skill.getSkillName(),
                    skill.getSkillLogo(),
                    skill.getSkillDescription()
            ));

            pendingSkills.add(new Skill(
                    skill.getProviderSkillId(),
                    skill.getProviderId(),
                    skill.getSkillName(),
                    skill.getSkillLogo(),
                    skill.getSkillDescription()
            ));
        }

        attachListeners();
        loadSkills();
    }

    // Connect View buttons to Controller actions.
    private void attachListeners() {
        view.getAddSkillButton().addActionListener(e -> handleAddSkill());
        view.saveContinueButton.addActionListener(e -> handleSaveContinue());
    }

    // Configure the Add/Edit Skill dialog.
    private void configureSkillDialog(EditSkillDialog dialog) {

        dialog.setDefaultSkillOptions(predefinedSkills);
        dialog.getSkillTypeComboBox().setSelectedItem("Default Skills");
        dialog.showDefaultSkillInput(true);

        dialog.getSkillTypeComboBox().addActionListener(e -> {

            boolean isDefault =
                    "Default Skills".equals(dialog.getSelectedSkillType());

            dialog.showDefaultSkillInput(isDefault);
        });
    }

    // Display skills from the temporary list.
    public void loadSkills() {

        List<skillCard> cards = new ArrayList<>();

        for (Skill skill : pendingSkills) {

            Skill displaySkill = addDisplayInformation(skill);

            skillCard card = new skillCard(
                    displaySkill.getSkillName(),
                    displaySkill.getSkillDescription(),
                    displaySkill.getSkillLogo()
            );

            card.getEditButton().addActionListener(
                    e -> handleEditSkill(skill)
            );

            card.getRemoveButton().addActionListener(
                    e -> handleDeleteSkill(skill)
            );

            cards.add(card);
        }

        view.displaySkillCards(cards, pendingSkills.size());
    }

    // Add a skill to the temporary list only.
    private void handleAddSkill() {

        if (pendingSkills.size() >= 10) {
            JOptionPane.showMessageDialog(
                    view,
                    "You can add a maximum of 10 skills.",
                    "Skill Limit Reached",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        EditSkillDialog dialog = new EditSkillDialog(view, true);
        configureSkillDialog(dialog);
        dialog.setDialogTitle("Add Skill");

        dialog.getSaveButton().addActionListener(e -> {

            String skillName = dialog.getSkillName();
            String skillLogo = dialog.getSkillLogo();
            String skillDescription = dialog.getSkillDescription();

            if (!isValidSkillName(skillName)) {
                showValidationMessage();
                return;
            }

            if (skillDescription.length() > 25) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Description cannot exceed 25 characters.",
                        "Invalid Description",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            for (Skill skill : pendingSkills) {
                if (skill.getSkillName().equalsIgnoreCase(skillName.trim())) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "This skill has already been added.",
                            "Duplicate Skill",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
            }

            Skill newSkill = new Skill(
                    0,
                    providerId,
                    skillName.trim(),
                    skillLogo,
                    skillDescription
            );

            pendingSkills.add(newSkill);

            dialog.dispose();
            loadSkills();
        });

        dialog.getCancelButton().addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // Edit a skill in the temporary list only.
    private void handleEditSkill(Skill skill) {

        EditSkillDialog dialog = new EditSkillDialog(view, true, skill);
        configureSkillDialog(dialog);

        if (isPredefinedSkill(skill.getSkillName())) {
            dialog.setSkillType("Default Skills");
            dialog.setSelectedDefaultSkill(skill.getSkillName());
        } else {
            dialog.setSkillType("Custom Skill");
        }

        dialog.setDialogTitle("Edit Skill");

        dialog.getSaveButton().addActionListener(e -> {

            String newSkillName = dialog.getSkillName();
            String newLogo = dialog.getSkillLogo();
            String newDescription = dialog.getSkillDescription();

            if (!isValidSkillName(newSkillName)) {
                showValidationMessage();
                return;
            }

            if (newDescription.length() > 25) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Description cannot exceed 25 characters.",
                        "Invalid Description",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            for (Skill existing : pendingSkills) {
                if (existing != skill
                        && existing.getSkillName().equalsIgnoreCase(newSkillName.trim())) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "This skill already exists.",
                            "Duplicate Skill",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
            }

            skill.setSkillName(newSkillName.trim());
            skill.setSkillLogo(newLogo);
            skill.setSkillDescription(newDescription);

            dialog.dispose();
            loadSkills();
        });

        dialog.getCancelButton().addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // Remove a skill from the temporary list only.
    private void handleDeleteSkill(Skill skill) {

        int choice = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to remove "
                        + skill.getSkillName() + "?",
                "Remove Skill",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            pendingSkills.remove(skill);
            loadSkills();
        }
    }

    // Save pending changes to the database.
    private void handleSaveContinue() {

        if (pendingSkills.isEmpty()) {
            JOptionPane.showMessageDialog(
                    view,
                    "You must add at least one skill before continuing.",
                    "No Skills Added",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean saved = skillDAO.saveProviderSkills(
                providerId,
                originalSkills,
                pendingSkills
        );

        if (saved) {

            originalSkills.clear();

            for (Skill skill : pendingSkills) {
                originalSkills.add(new Skill(
                        skill.getProviderSkillId(),
                        skill.getProviderId(),
                        skill.getSkillName(),
                        skill.getSkillLogo(),
                        skill.getSkillDescription()
                ));
            }

            JOptionPane.showMessageDialog(
                    view,
                    "Your skills have been saved successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadSkills();

        } else {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to save your skills. Please try again.",
                    "Save Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean isValidSkillName(String skillName) {
        return skillName != null
                && !skillName.trim().isEmpty()
                && skillName.trim().length() <= 100;
    }

    private boolean isPredefinedSkill(String skillName) {

        if (skillName == null) {
            return false;
        }

        for (String predefinedSkill : predefinedSkills) {
            if (predefinedSkill.equalsIgnoreCase(skillName.trim())) {
                return true;
            }
        }

        return false;
    }

    // Assign default logo and description from Java source.
    private Skill addDisplayInformation(Skill skill) {

        String name = skill.getSkillName();
        String logo = "✦";
        String description = "Professional service";

        switch (name.toLowerCase()) {
            case "home cleaning":
                logo = "🧹";
                description = "Home cleaning service";
                break;
            case "deep cleaning":
                logo = "✨";
                description = "Detailed deep cleaning";
                break;
            case "carpet cleaning":
                logo = "🧼";
                description = "Carpet cleaning service";
                break;
            case "window cleaning":
                logo = "🪟";
                description = "Window cleaning service";
                break;
            case "plumbing":
                logo = "🔧";
                description = "Plumbing and repairs";
                break;
            case "electrical repair":
                logo = "⚡";
                description = "Electrical repair work";
                break;
            case "painting":
                logo = "🎨";
                description = "Painting services";
                break;
            case "furniture assembly":
                logo = "🪑";
                description = "Furniture assembly";
                break;
            case "carpentry":
                logo = "🪚";
                description = "Woodwork and carpentry";
                break;
            case "computer repair":
                logo = "💻";
                description = "Computer repair service";
                break;
            case "laptop repair":
                logo = "🖥";
                description = "Laptop repair service";
                break;
            case "software installation":
                logo = "📀";
                description = "Software installation";
                break;
            case "graphic design":
                logo = "🖌";
                description = "Creative graphic design";
                break;
            case "web development":
                logo = "🌐";
                description = "Website development";
                break;
            case "photography":
                logo = "📷";
                description = "Photography services";
                break;
            case "tutoring":
                logo = "📚";
                description = "Private tutoring";
                break;
            case "cooking":
                logo = "🍳";
                description = "Cooking services";
                break;
            case "gardening":
                logo = "🌱";
                description = "Garden maintenance";
                break;
            case "beauty services":
                logo = "💄";
                description = "Personal beauty care";
                break;
            case "vehicle repair":
                logo = "🚗";
                description = "Vehicle repair service";
                break;
        }

        // Keep saved custom logo and description when present.
        if (skill.getSkillLogo() != null
                && !skill.getSkillLogo().trim().isEmpty()) {
            logo = skill.getSkillLogo();
        }

        if (skill.getSkillDescription() != null
                && !skill.getSkillDescription().trim().isEmpty()) {
            description = skill.getSkillDescription();
        }

        return new Skill(
                skill.getProviderSkillId(),
                skill.getProviderId(),
                skill.getSkillName(),
                logo,
                description
        );
    }

    private void showValidationMessage() {
        JOptionPane.showMessageDialog(
                view,
                "Skill name cannot be empty and must not exceed 100 characters.",
                "Invalid Skill Name",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
