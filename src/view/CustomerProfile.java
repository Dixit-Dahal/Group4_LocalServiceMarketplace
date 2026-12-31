package view;

import javax.swing.*;
import java.awt.*;

public class CustomerProfile extends JFrame {
    public CustomerProfile() { this(null, 0); }

    CustomerProfile(ServiceRequest home, int id) {
        initComponents();
        SetyuIcon.SEARCH.inside(txtSearch);
        txtSearch.setToolTipText("Search services by category and press Enter");
        txtSearch.getAccessibleContext().setAccessibleName("Search services");
        photo.setHorizontalAlignment(SwingConstants.CENTER);
        JTextField[] inputs = {first, last, email, phone, birth, language};
        JLabel[] labels = {firstLabel, lastLabel, emailLabel, phoneLabel, birthLabel, languageLabel};
        for (int i=0; i<inputs.length; i++) labels[i].setLabelFor(inputs[i]);
        setMinimumSize(new Dimension(720, 600));
        setSize(920, 660);
        setLocationRelativeTo(null);
        new controller.ProfileController(this, home, id, inputs, fullName, photo, txtSearch,
                upload, remove, save, cancel, btnAbout, btnMenu, btnHome);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new CustomerProfile().setVisible(true));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        header = new javax.swing.JPanel();
        nav = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        links = new javax.swing.JPanel();
        btnAbout = new javax.swing.JButton();
        btnHome = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        banner = new javax.swing.JPanel();
        kicker = new javax.swing.JLabel();
        heading = new javax.swing.JLabel();
        canvas = new javax.swing.JPanel();
        account = new javax.swing.JPanel();
        identity = new javax.swing.JPanel();
        photo = new javax.swing.JLabel();
        details = new javax.swing.JPanel();
        fullName = new javax.swing.JLabel();
        caption = new javax.swing.JLabel();
        photoActions = new javax.swing.JPanel();
        upload = new javax.swing.JButton();
        remove = new javax.swing.JButton();
        fields = new javax.swing.JPanel();
        firstGroup = new javax.swing.JPanel();
        firstLabel = new javax.swing.JLabel();
        first = new javax.swing.JTextField();
        lastGroup = new javax.swing.JPanel();
        lastLabel = new javax.swing.JLabel();
        last = new javax.swing.JTextField();
        emailGroup = new javax.swing.JPanel();
        emailLabel = new javax.swing.JLabel();
        email = new javax.swing.JTextField();
        phoneGroup = new javax.swing.JPanel();
        phoneLabel = new javax.swing.JLabel();
        phone = new javax.swing.JTextField();
        birthGroup = new javax.swing.JPanel();
        birthLabel = new javax.swing.JLabel();
        birth = new javax.swing.JTextField();
        languageGroup = new javax.swing.JPanel();
        languageLabel = new javax.swing.JLabel();
        language = new javax.swing.JTextField();
        footer = new javax.swing.JPanel();
        info = new javax.swing.JLabel();
        changes = new javax.swing.JPanel();
        cancel = new javax.swing.JButton();
        save = new javax.swing.JButton();

        setTitle("Setyu | My profile");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        header.setBackground(new java.awt.Color(255, 255, 255));
        header.setLayout(new java.awt.BorderLayout(0, 0));

        nav.setBackground(new java.awt.Color(255, 255, 255));
        nav.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 24, 10, 24));
        nav.setLayout(new java.awt.BorderLayout(20, 20));

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Setyuuuuu (1) (1).jpg"))); // NOI18N
        nav.add(logo, java.awt.BorderLayout.WEST);

        txtSearch.setForeground(new java.awt.Color(18, 43, 86));
        txtSearch.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSearch.setPreferredSize(new java.awt.Dimension(190, 32));
        nav.add(txtSearch, java.awt.BorderLayout.CENTER);

        links.setBackground(new java.awt.Color(255, 255, 255));
        links.setLayout(new java.awt.GridLayout(1, 3, 4, 4));

        btnAbout.setIcon(view.SetyuIcon.INFO);
        btnAbout.setIconTextGap(6);
        btnAbout.setText("About");
        btnAbout.setForeground(new java.awt.Color(18, 43, 86));
        btnAbout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAbout.setOpaque(true);
        btnAbout.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        links.add(btnAbout);

        btnHome.setIcon(view.SetyuIcon.HOME);
        btnHome.setIconTextGap(6);
        btnHome.setText("Home");
        btnHome.setForeground(new java.awt.Color(18, 43, 86));
        btnHome.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHome.setOpaque(true);
        btnHome.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        links.add(btnHome);

        btnMenu.setIcon(view.SetyuIcon.MENU);
        btnMenu.setIconTextGap(6);
        btnMenu.setText("Menu");
        btnMenu.setForeground(new java.awt.Color(18, 43, 86));
        btnMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMenu.setOpaque(true);
        btnMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        links.add(btnMenu);

        nav.add(links, java.awt.BorderLayout.EAST);

        header.add(nav, java.awt.BorderLayout.NORTH);

        banner.setBackground(new java.awt.Color(18, 43, 86));
        banner.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 28, 16, 28));
        banner.setLayout(new java.awt.BorderLayout(4, 4));

        kicker.setText("CUSTOMER    /    ACCOUNT");
        kicker.setForeground(new java.awt.Color(148, 239, 224));
        kicker.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        banner.add(kicker, java.awt.BorderLayout.NORTH);

        heading.setText("My profile");
        heading.setForeground(new java.awt.Color(255, 255, 255));
        heading.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        banner.add(heading, java.awt.BorderLayout.CENTER);

        header.add(banner, java.awt.BorderLayout.CENTER);

        getContentPane().add(header, java.awt.BorderLayout.NORTH);

        canvas.setBackground(new java.awt.Color(241, 245, 249));
        canvas.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        canvas.setLayout(new java.awt.BorderLayout(0, 0));

        account.setBackground(new java.awt.Color(255, 255, 255));
        account.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 24, 18, 24));
        account.setLayout(new java.awt.BorderLayout(16, 16));

        identity.setBackground(new java.awt.Color(255, 255, 255));
        identity.setLayout(new java.awt.BorderLayout(12, 12));

        photo.setText("No photo");
        photo.setForeground(new java.awt.Color(80, 100, 124));
        photo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        photo.setPreferredSize(new java.awt.Dimension(78, 74));
        identity.add(photo, java.awt.BorderLayout.WEST);

        details.setBackground(new java.awt.Color(255, 255, 255));
        details.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 10, 0));
        details.setLayout(new java.awt.BorderLayout(4, 4));

        fullName.setText("Your name");
        fullName.setForeground(new java.awt.Color(18, 43, 86));
        fullName.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        details.add(fullName, java.awt.BorderLayout.CENTER);

        caption.setText("Customer account");
        caption.setForeground(new java.awt.Color(80, 100, 124));
        caption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        details.add(caption, java.awt.BorderLayout.SOUTH);

        identity.add(details, java.awt.BorderLayout.CENTER);

        photoActions.setBackground(new java.awt.Color(255, 255, 255));
        photoActions.setLayout(new java.awt.BorderLayout(3, 3));

        upload.setIcon(view.SetyuIcon.UPLOAD);
        upload.setIconTextGap(6);
        upload.setText("Add Profile Photo");
        upload.setForeground(new java.awt.Color(255, 255, 255));
        upload.setBackground(new java.awt.Color(18, 43, 86));
        upload.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        upload.setOpaque(true);
        upload.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        photoActions.add(upload, java.awt.BorderLayout.CENTER);

        remove.setIcon(view.SetyuIcon.REMOVE);
        remove.setIconTextGap(6);
        remove.setText("Remove");
        remove.setForeground(new java.awt.Color(0, 117, 110));
        remove.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        remove.setOpaque(true);
        remove.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        photoActions.add(remove, java.awt.BorderLayout.SOUTH);

        identity.add(photoActions, java.awt.BorderLayout.EAST);

        account.add(identity, java.awt.BorderLayout.NORTH);

        fields.setBackground(new java.awt.Color(255, 255, 255));
        fields.setLayout(new java.awt.GridLayout(3, 2, 14, 14));

        firstGroup.setBackground(new java.awt.Color(255, 255, 255));
        firstGroup.setLayout(new java.awt.BorderLayout(4, 4));

        firstLabel.setText("First name");
        firstLabel.setForeground(new java.awt.Color(18, 43, 86));
        firstLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        firstGroup.add(firstLabel, java.awt.BorderLayout.NORTH);

        first.setForeground(new java.awt.Color(18, 43, 86));
        first.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        first.setPreferredSize(new java.awt.Dimension(210, 36));
        firstGroup.add(first, java.awt.BorderLayout.CENTER);

        fields.add(firstGroup);

        lastGroup.setBackground(new java.awt.Color(255, 255, 255));
        lastGroup.setLayout(new java.awt.BorderLayout(4, 4));

        lastLabel.setText("Last name");
        lastLabel.setForeground(new java.awt.Color(18, 43, 86));
        lastLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lastGroup.add(lastLabel, java.awt.BorderLayout.NORTH);

        last.setForeground(new java.awt.Color(18, 43, 86));
        last.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        last.setPreferredSize(new java.awt.Dimension(210, 36));
        lastGroup.add(last, java.awt.BorderLayout.CENTER);

        fields.add(lastGroup);

        emailGroup.setBackground(new java.awt.Color(255, 255, 255));
        emailGroup.setLayout(new java.awt.BorderLayout(4, 4));

        emailLabel.setText("Email address");
        emailLabel.setForeground(new java.awt.Color(18, 43, 86));
        emailLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        emailGroup.add(emailLabel, java.awt.BorderLayout.NORTH);

        email.setForeground(new java.awt.Color(18, 43, 86));
        email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        email.setPreferredSize(new java.awt.Dimension(210, 36));
        emailGroup.add(email, java.awt.BorderLayout.CENTER);

        fields.add(emailGroup);

        phoneGroup.setBackground(new java.awt.Color(255, 255, 255));
        phoneGroup.setLayout(new java.awt.BorderLayout(4, 4));

        phoneLabel.setText("Phone number");
        phoneLabel.setForeground(new java.awt.Color(18, 43, 86));
        phoneLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        phoneGroup.add(phoneLabel, java.awt.BorderLayout.NORTH);

        phone.setForeground(new java.awt.Color(18, 43, 86));
        phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        phone.setPreferredSize(new java.awt.Dimension(210, 36));
        phoneGroup.add(phone, java.awt.BorderLayout.CENTER);

        fields.add(phoneGroup);

        birthGroup.setBackground(new java.awt.Color(255, 255, 255));
        birthGroup.setLayout(new java.awt.BorderLayout(4, 4));

        birthLabel.setText("Date of birth   (DD/MM/YYYY)");
        birthLabel.setForeground(new java.awt.Color(18, 43, 86));
        birthLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        birthGroup.add(birthLabel, java.awt.BorderLayout.NORTH);

        birth.setForeground(new java.awt.Color(18, 43, 86));
        birth.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        birth.setPreferredSize(new java.awt.Dimension(210, 36));
        birthGroup.add(birth, java.awt.BorderLayout.CENTER);

        fields.add(birthGroup);

        languageGroup.setBackground(new java.awt.Color(255, 255, 255));
        languageGroup.setLayout(new java.awt.BorderLayout(4, 4));

        languageLabel.setText("Preferred language");
        languageLabel.setForeground(new java.awt.Color(18, 43, 86));
        languageLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        languageGroup.add(languageLabel, java.awt.BorderLayout.NORTH);

        language.setForeground(new java.awt.Color(18, 43, 86));
        language.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        language.setPreferredSize(new java.awt.Dimension(210, 36));
        languageGroup.add(language, java.awt.BorderLayout.CENTER);

        fields.add(languageGroup);

        account.add(fields, java.awt.BorderLayout.CENTER);

        canvas.add(account, java.awt.BorderLayout.CENTER);

        getContentPane().add(canvas, java.awt.BorderLayout.CENTER);

        footer.setBackground(new java.awt.Color(255, 255, 255));
        footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 24, 14, 24));
        footer.setLayout(new java.awt.BorderLayout(12, 12));

        info.setText("Personal information");
        info.setForeground(new java.awt.Color(0, 117, 110));
        info.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        footer.add(info, java.awt.BorderLayout.WEST);

        changes.setBackground(new java.awt.Color(255, 255, 255));
        changes.setLayout(new java.awt.GridLayout(1, 2, 12, 12));

        cancel.setIcon(view.SetyuIcon.CLOSE);
        cancel.setIconTextGap(6);
        cancel.setText("Cancel");
        cancel.setForeground(new java.awt.Color(18, 43, 86));
        cancel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cancel.setOpaque(true);
        cancel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        changes.add(cancel);

        save.setIcon(view.SetyuIcon.CHECK);
        save.setIconTextGap(6);
        save.setText("Save profile");
        save.setForeground(new java.awt.Color(255, 255, 255));
        save.setBackground(new java.awt.Color(0, 117, 110));
        save.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        save.setOpaque(true);
        save.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        changes.add(save);

        footer.add(changes, java.awt.BorderLayout.EAST);

        getContentPane().add(footer, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel account;
    private javax.swing.JPanel banner;
    private javax.swing.JTextField birth;
    private javax.swing.JPanel birthGroup;
    private javax.swing.JLabel birthLabel;
    private javax.swing.JButton btnAbout;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton cancel;
    private javax.swing.JPanel canvas;
    private javax.swing.JLabel caption;
    private javax.swing.JPanel changes;
    private javax.swing.JPanel details;
    private javax.swing.JTextField email;
    private javax.swing.JPanel emailGroup;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JPanel fields;
    private javax.swing.JTextField first;
    private javax.swing.JPanel firstGroup;
    private javax.swing.JLabel firstLabel;
    private javax.swing.JPanel footer;
    private javax.swing.JLabel fullName;
    private javax.swing.JPanel header;
    private javax.swing.JLabel heading;
    private javax.swing.JPanel identity;
    private javax.swing.JLabel info;
    private javax.swing.JLabel kicker;
    private javax.swing.JTextField language;
    private javax.swing.JPanel languageGroup;
    private javax.swing.JLabel languageLabel;
    private javax.swing.JTextField last;
    private javax.swing.JPanel lastGroup;
    private javax.swing.JLabel lastLabel;
    private javax.swing.JPanel links;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel nav;
    private javax.swing.JTextField phone;
    private javax.swing.JPanel phoneGroup;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JLabel photo;
    private javax.swing.JPanel photoActions;
    private javax.swing.JButton remove;
    private javax.swing.JButton save;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JButton upload;
    // End of variables declaration//GEN-END:variables
}
