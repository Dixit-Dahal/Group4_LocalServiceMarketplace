/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


/**
 *
 * @author acer
 */
public class Register extends JFrame {
    private static final java.util.logging.Logger logger=java.util.logging.Logger.getLogger(Register.class.getName());
    public Register() {
        initComponents();
        lblPrivacyPolicy.setOpaque(false);
        jPasswordField2.setToolTipText("Use 8 to 256 characters");
        btnSignupCustomer.setBackground(new java.awt.Color(0,119,111));
        btnSignupProvider.setBackground(new java.awt.Color(0,105,103));
        String terms = """
                Setyu is a university demonstration project. These sample terms are for classroom use.

                1. Accounts
                Use accurate details, choose the right role and keep your password private.

                2. Requests and bookings
                Describe the work, location and date accurately. Check the price and schedule before confirming. Providers should mark work complete only after delivery.

                3. Cancellations
                If plans change, use the cancellation option when available. A pending or paid booking may restrict cancellation.

                4. Conduct
                Treat others respectfully. Do not post misleading listings, unsafe requests or dishonest reviews.

                5. Privacy
                Assigned providers can see your name, service address and job details. Share only what the job requires. Never include passwords or payment details in a request.

                6. Service limits
                Setyu does not guarantee availability, quality or results. Use sample data for demonstrations.
                """;
        link(txtterms, terms);
        txtterms.setToolTipText("Read the Terms and Conditions");
        txtterms.setFocusable(true);
        txtterms.registerKeyboardAction(e -> showTerms(terms), javax.swing.KeyStroke.getKeyStroke("ENTER"),
                javax.swing.JComponent.WHEN_FOCUSED);
        link(txtprivacypolicy, "Your account and photo are stored in the selected database. Your assigned provider sees your name and job details.");
        setTitle("Get Started with Setyu");
        // Keep the GUI Builder canvas intact and centre its card on laptop displays.
        var canvas = getContentPane();
        var background = ((javax.swing.ImageIcon) txtimage.getIcon()).getImage();
        var viewport = new javax.swing.JViewport();
        viewport.setView(canvas);
        setContentPane(viewport);
        var bounds = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1200, bounds.width), Math.min(800, bounds.height));
        setMinimumSize(new java.awt.Dimension(480, 560));
        viewport.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent event) {
                int width = Math.min(1550, viewport.getWidth()), height = Math.min(1190, viewport.getHeight());
                if (width < 1 || height < 1) return;
                int x = Math.max(0, 775 - width/2), y = Math.max(0, 455 - height/2);
                viewport.setViewPosition(new java.awt.Point(x, y));
                var image = new java.awt.image.BufferedImage(1550, 1280, java.awt.image.BufferedImage.TYPE_INT_RGB);
                var graphics = image.createGraphics();
                graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                graphics.drawImage(background, x, y + 90, width, height, null);
                graphics.dispose();
                txtimage.setIcon(new javax.swing.ImageIcon(image));
                txtimage.setBounds(0, -90, 1550, 1280);
            }
        });
        setLocationRelativeTo(null);
        txtimage.setText("");
        btnSignupProvider.setMargin(new java.awt.Insets(2, 2, 2, 2));
        for (JLabel label : new JLabel[]{text, txtterms, txtand, txtprivacypolicy, txtAlreadyhaveanaccount, lblLogin})
            label.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        chkTerms.setOpaque(false);
        canvas.setComponentZOrder(txtterms, 0);
        canvas.setComponentZOrder(jTextField4, 0);
        btnSignupProvider.addActionListener(e -> {
            if (!validSignup()) return;
            try {
                var user = new model.UserData(jTextField4.getText().strip(), jTextField2.getText().strip(),
                        new String(jPasswordField2.getPassword()));
                int id = new DAO.UserDao().signUp(user, false);
                message(id > 0 ? "Provider registered. Log in to continue." : "Email already registered.");
            } catch (java.sql.SQLException | java.security.GeneralSecurityException ex) {
                message(ex instanceof java.sql.SQLException sql ? Database.MySqlConnection.explain(sql) : "Could not secure the password.");
            }
        });
        addLoginListener(this::login);
    }

    private void showTerms(String terms) {
        var body = new javax.swing.JTextArea(terms, 19, 44);
        body.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        body.setMargin(new java.awt.Insets(12, 16, 12, 16));
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setEditable(false);
        body.setCaretPosition(0);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(body),
                "Setyu | Terms and Conditions", javax.swing.JOptionPane.PLAIN_MESSAGE);
    }

    private void link(JLabel label, String message) {
        label.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (label == txtterms) showTerms(message);
                else javax.swing.JOptionPane.showMessageDialog(Register.this, message);
            }
        });
    }
    public void addLoginListener(Runnable login) {
        lblLogin.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        lblLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent event) { login.run(); }
        });
        getRootPane().registerKeyboardAction(e -> login.run(),
                javax.swing.KeyStroke.getKeyStroke("control L"), javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        lblLogin.setToolTipText("Customer or provider login (Ctrl+L)");
    }
    public void addAddUserListener(ActionListener listener) {
        btnSignupCustomer.addActionListener(e -> {
            if (validSignup()) listener.actionPerformed(e);
        });
    }

    public JTextField getUsernameField() { return jTextField4; }
    public JTextField getEmailField() { return jTextField2; }
    public JPasswordField getPasswordField() { return jPasswordField2; }

    private void message(String text) {
        javax.swing.JOptionPane.showMessageDialog(this, text);
    }

    private boolean validSignup() {
        String name = jTextField4.getText().strip();
        String email = jTextField2.getText().strip();
        char[] password = jPasswordField2.getPassword();
        char[] repeat = jPasswordField4.getPassword();
        try {
            if (name.length() > 120 || name.contains("<") || !name.matches(".*\\p{L}.*")) message("Enter your full name.");
            else if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || email.length()>254) message("Enter a valid email.");
            else if (password.length < 8 || password.length > 256 || java.nio.CharBuffer.wrap(password).chars().allMatch(Character::isWhitespace)) message("Use 8 to 256 characters, including a non-space character.");
            else if (!java.util.Arrays.equals(password, repeat)) message("Passwords do not match.");
            else if (!chkTerms.isSelected()) message("Please accept the terms and privacy policy.");
            else return true;
            return false;
        } finally {
            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(repeat, '\0');
        }
    }

    private void login() {
        var email = new JTextField(jTextField2.getText(), 24);
        var password = new JPasswordField();
        Object[] fields = {"Email", email, "Password", password};
        if (javax.swing.JOptionPane.showConfirmDialog(this, fields, "Log in",
                javax.swing.JOptionPane.OK_CANCEL_OPTION) != javax.swing.JOptionPane.OK_OPTION) return;
        char[] secret = password.getPassword();
        try {
            int id = new DAO.UserDao().login(email.getText(), secret);
            if (id <= 0) { message("Incorrect email or password."); return; }
            JFrame next = new DAO.BookingDao().isProvider(id) ? new CompleteBooking(id) : new ServiceRequest(id);
            next.setVisible(true);
            dispose();
        } catch (java.sql.SQLException | java.security.GeneralSecurityException ex) {
            message(ex instanceof java.sql.SQLException sql ? Database.MySqlConnection.explain(sql) : "Could not verify the password.");
        } finally {
            java.util.Arrays.fill(secret, '\0');
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPasswordField1 = new javax.swing.JPasswordField();
        jTextField1 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jPasswordField5 = new javax.swing.JPasswordField();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPasswordField6 = new javax.swing.JPasswordField();
        jLabel15 = new javax.swing.JLabel();
        jPasswordField7 = new javax.swing.JPasswordField();
        jLabel16 = new javax.swing.JLabel();
        jCheckBox2 = new javax.swing.JCheckBox();
        Text = new javax.swing.JLabel();
        txtFullName = new javax.swing.JLabel();
        txtEmail = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        btnSignupCustomer = new javax.swing.JButton();
        btnSignupProvider = new javax.swing.JButton();
        txtPassword = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        text = new javax.swing.JLabel();
        jPasswordField2 = new javax.swing.JPasswordField();
        txtConfirmPassword = new javax.swing.JLabel();
        jPasswordField4 = new javax.swing.JPasswordField();
        chkTerms = new javax.swing.JCheckBox();
        lblLogin = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        lblPrivacyPolicy = new javax.swing.JPanel();
        jTextField4 = new javax.swing.JTextField();
        txtAlreadyhaveanaccount = new javax.swing.JLabel();
        txtterms = new javax.swing.JLabel();
        txtand = new javax.swing.JLabel();
        txtprivacypolicy = new javax.swing.JLabel();
        txtimage = new javax.swing.JLabel();

        jPasswordField1.setText("jPasswordField1");

        jTextField1.setText("jTextField1");

        jLabel9.setText("Get Started with Setyu");

        jLabel10.setText("Full Name");

        jLabel11.setText("Email");

        jPasswordField5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        jButton3.setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        jButton3.setText("Sign up as Customer");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        jButton4.setText("Sign up as Service Provider");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jLabel12.setText("Password");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel13.setText("Create your account");

        jLabel14.setText("Join our community and discover trusted local services near you");

        jPasswordField6.addActionListener(this::jPasswordField6ActionPerformed);

        jLabel15.setText("Confirm Password");

        jLabel16.setForeground(new java.awt.Color(102, 153, 255));
        jLabel16.setText("Already have an account? Log in");

        jCheckBox2.setText("I agree to the Terms of service and Privacy Policy");
        jCheckBox2.addActionListener(this::jCheckBox2ActionPerformed);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Text.setText("Get Started with Setyu");
        getContentPane().add(Text, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 270, -1, -1));

        txtFullName.setText("Full Name");
        getContentPane().add(txtFullName, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 370, -1, -1));

        txtEmail.setText("Email");
        getContentPane().add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 420, 37, -1));
        getContentPane().add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 440, 200, -1));

        btnSignupCustomer.setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        btnSignupCustomer.setForeground(new java.awt.Color(255, 255, 255));
        btnSignupCustomer.setText("Sign up as Customer");
        btnSignupCustomer.addActionListener(this::btnSignupCustomerActionPerformed);
        getContentPane().add(btnSignupCustomer, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 600, 180, -1));

        btnSignupProvider.setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        btnSignupProvider.setForeground(new java.awt.Color(255, 255, 255));
        btnSignupProvider.setText("Sign up as Service Provider");
        btnSignupProvider.addActionListener(this::btnSignupProviderActionPerformed);
        getContentPane().add(btnSignupProvider, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 630, 180, -1));

        txtPassword.setText("Password");
        getContentPane().add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 470, 87, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setText("Create your account");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 290, 253, -1));

        text.setText("Join our community and discover trusted local services near you");
        getContentPane().add(text, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 340, 350, -1));

        jPasswordField2.addActionListener(this::jPasswordField2ActionPerformed);
        getContentPane().add(jPasswordField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 490, 203, -1));

        txtConfirmPassword.setText("Confirm Password");
        getContentPane().add(txtConfirmPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 520, 122, -1));
        getContentPane().add(jPasswordField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 540, 200, -1));

        chkTerms.setText("I agree to the          ");
        chkTerms.addActionListener(this::chkTermsActionPerformed);
        getContentPane().add(chkTerms, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 570, 150, -1));

        lblLogin.setForeground(new java.awt.Color(102, 153, 255));
        lblLogin.setText(" Log in");
        getContentPane().add(lblLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 660, 50, -1));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(64, 6, -1, -1));
        getContentPane().add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 360, -1, -1));

        lblPrivacyPolicy.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        lblPrivacyPolicy.setOpaque(false);
        lblPrivacyPolicy.setLayout(new java.awt.BorderLayout());
        getContentPane().add(lblPrivacyPolicy, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 210, 410, 490));
        getContentPane().add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 390, 200, -1));

        txtAlreadyhaveanaccount.setText("Already have an account?");
        getContentPane().add(txtAlreadyhaveanaccount, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 660, -1, -1));

        txtterms.setForeground(new java.awt.Color(102, 153, 255));
        txtterms.setText("Terms of service");
        getContentPane().add(txtterms, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 570, -1, -1));

        txtand.setText(" and");
        getContentPane().add(txtand, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 570, -1, -1));

        txtprivacypolicy.setForeground(new java.awt.Color(102, 153, 255));
        txtprivacypolicy.setText("Privacy Policy");
        getContentPane().add(txtprivacypolicy, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 570, -1, -1));

        txtimage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/UI Image.jpg"))); // NOI18N
        txtimage.setText("jLabel21");
        getContentPane().add(txtimage, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -90, 1550, 1280));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSignupCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignupCustomerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSignupCustomerActionPerformed

    private void jPasswordField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField2ActionPerformed

    private void btnSignupProviderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignupProviderActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSignupProviderActionPerformed

    private void chkTermsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkTermsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkTermsActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jPasswordField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField6ActionPerformed

    private void jCheckBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new controller.RegisterController(new Register()).open());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Text;
    private javax.swing.JButton btnSignupCustomer;
    private javax.swing.JButton btnSignupProvider;
    private javax.swing.JCheckBox chkTerms;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JPasswordField jPasswordField2;
    private javax.swing.JPasswordField jPasswordField4;
    private javax.swing.JPasswordField jPasswordField5;
    private javax.swing.JPasswordField jPasswordField6;
    private javax.swing.JPasswordField jPasswordField7;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JLabel lblLogin;
    private javax.swing.JPanel lblPrivacyPolicy;
    private javax.swing.JLabel text;
    private javax.swing.JLabel txtAlreadyhaveanaccount;
    private javax.swing.JLabel txtConfirmPassword;
    private javax.swing.JLabel txtEmail;
    private javax.swing.JLabel txtFullName;
    private javax.swing.JLabel txtPassword;
    private javax.swing.JLabel txtand;
    private javax.swing.JLabel txtimage;
    private javax.swing.JLabel txtprivacypolicy;
    private javax.swing.JLabel txtterms;
    // End of variables declaration//GEN-END:variables
}
