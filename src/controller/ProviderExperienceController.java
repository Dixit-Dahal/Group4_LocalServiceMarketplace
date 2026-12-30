/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package controller;

import DAO.ExperienceDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Experience;
import view.ExperienceCard;
import view.ExperienceDialog;
import view.ManageProviderExperience;

/**
 *
 * @author Kael
 */
public class ProviderExperienceController {

    private final ExperienceDAO experienceDAO;
    private final int providerId;
    private final ManageProviderExperience view;

    public ProviderExperienceController(
            int providerId,
            ManageProviderExperience view) {

        this.providerId = providerId;
        this.view = view;
        this.experienceDAO = new ExperienceDAO();

        attachListeners();
        loadExperience();
    }

    // Connect View buttons to Controller actions.
    private void attachListeners() {
        view.getAddExperienceButton()
                .addActionListener(e -> handleAddExperience());
    }

    // Load saved experience records and display their cards.
    public void loadExperience() {

        List<Experience> experiences =
                experienceDAO.getProviderExperience(providerId);

        List<ExperienceCard> cards = new ArrayList<>();

        for (Experience experience : experiences) {

            ExperienceCard card = new ExperienceCard(experience);

            card.getEditExperienceButton().addActionListener(
                    e -> handleEditExperience(experience)
            );

            card.getDeleteExperienceButton().addActionListener(
                    e -> handleDeleteExperience(experience)
            );

            cards.add(card);
        }

        view.displayExperienceCards(cards);
    }

    // Open dialog to add a new experience.
    private void handleAddExperience() {

        ExperienceDialog dialog =
                new ExperienceDialog(view, true);

        dialog.clearFields();
        dialog.setDialogTitle("Add Work Experience");

        attachDialogListeners(dialog, null);

        dialog.setLocationRelativeTo(view);
        dialog.setVisible(true);
    }

    // Open dialog to edit an existing experience.
    private void handleEditExperience(Experience experience) {

        ExperienceDialog dialog =
                new ExperienceDialog(view, true);

        dialog.setExperienceData(experience);
        dialog.setDialogTitle("Edit Work Experience");

        attachDialogListeners(dialog, experience);

        dialog.setLocationRelativeTo(view);
        dialog.setVisible(true);
    }

    // Connect Save and Cancel buttons to Controller actions.
    private void attachDialogListeners(
            ExperienceDialog dialog,
            Experience existingExperience) {

        dialog.getSaveExperienceButton().addActionListener(e -> {

            String jobTitle = dialog.getJobTitle();
            String companyName = dialog.getCompanyName();
            String startDateText = dialog.getStartDate();
            String endDateText = dialog.getEndDate();
            String description = dialog.getDescription();

            // Validate required fields.
            if (jobTitle == null || jobTitle.trim().isEmpty()) {
                showValidationMessage(
                        dialog,
                        "Job title is required."
                );
                return;
            }

            if (jobTitle.trim().length() > 100) {
                showValidationMessage(
                        dialog,
                        "Job title cannot exceed 100 characters."
                );
                return;
            }

            if (companyName != null && companyName.trim().length() > 100) {
                showValidationMessage(
                        dialog,
                        "Company name cannot exceed 100 characters."
                );
                return;
            }

            // Validate start date.
            if (startDateText == null || startDateText.trim().isEmpty()) {
                showValidationMessage(
                        dialog,
                        "Start date is required."
                );
                return;
            }

            LocalDate startDate;
            LocalDate endDate = null;

            try {
                startDate = LocalDate.parse(startDateText.trim());

                if (startDate.isAfter(LocalDate.now())) {
                    showValidationMessage(
                            dialog,
                            "Start date cannot be in the future."
                    );
                    return;
                }

                // An unchecked current-work checkbox requires an end date.
                if (!dialog.isCurrentlyWorking()) {

                    if (endDateText == null
                            || endDateText.trim().isEmpty()) {
                        showValidationMessage(
                                dialog,
                                "Enter an end date or select currently working here."
                        );
                        return;
                    }

                    endDate = LocalDate.parse(endDateText.trim());

                    if (endDate.isBefore(startDate)) {
                        showValidationMessage(
                                dialog,
                                "End date cannot be before the start date."
                        );
                        return;
                    }

                    if (endDate.isAfter(LocalDate.now())) {
                        showValidationMessage(
                                dialog,
                                "End date cannot be in the future."
                        );
                        return;
                    }
                }

            } catch (DateTimeParseException ex) {
                showValidationMessage(
                        dialog,
                        "Enter dates in YYYY-MM-DD format."
                );
                return;
            }

            // Create the experience model.
            Experience experience = new Experience(
                    existingExperience == null
                            ? 0
                            : existingExperience.getExperienceId(),
                    providerId,
                    jobTitle.trim(),
                    companyName == null ? null : companyName.trim(),
                    startDate,
                    endDate,
                    description
            );

            // Save or update through DAO.
            boolean saved;

            if (existingExperience == null) {
                saved = experienceDAO.addExperience(experience);
            } else {
                saved = experienceDAO.updateExperience(experience);
            }

            if (saved) {

                JOptionPane.showMessageDialog(
                        dialog,
                        existingExperience == null
                                ? "Experience added successfully."
                                : "Experience updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();
                loadExperience();

            } else {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Unable to save experience. Please try again.",
                        "Save Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        dialog.getCancelButton().addActionListener(
                e -> dialog.dispose()
        );
    }

    // Delete an experience after confirmation.
    private void handleDeleteExperience(Experience experience) {

        int choice = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete "
                        + experience.getJobTitle() + "?",
                "Delete Experience",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            boolean deleted = experienceDAO.deleteExperience(
                    experience.getExperienceId(),
                    providerId
            );

            if (deleted) {

                JOptionPane.showMessageDialog(
                        view,
                        "Experience deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadExperience();

            } else {
                JOptionPane.showMessageDialog(
                        view,
                        "Unable to delete experience. Please try again.",
                        "Delete Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Display validation messages.
    private void showValidationMessage(
            java.awt.Component parent,
            String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Invalid Experience Details",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
