package view;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

/** Customer service request form. Data access stays in the existing controller and DAOs. */
public class ServiceRequest extends JFrame {
    private final int userId;
    private DAO.BookingDao.Job editing;

    public ServiceRequest(){this(0);}
    public ServiceRequest(int userId){
        this.userId=userId;
        initComponents();
        btnHome.setText(userId > 0 ? "My profile" : "Register");
        for (var button : new JButton[]{btnHome,btnServices,btnAbout,btnmyrequests,clearButton})
            button.setBackground(Color.WHITE);
        txtSearchServices.setToolTipText("Type a category and press Enter");
        bxRequestTitle.setToolTipText("For example, Laptop keeps overheating");
        for(var input:new JTextField[]{txtSearchServices,bxRequestTitle,jComboBox1,bxLocation}){
            input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(201,214,226)),
                BorderFactory.createEmptyBorder(5,10,5,10)));
        }
        jTextField4.setMargin(new Insets(9,10,9,10));
        descriptionScroll.setBorder(BorderFactory.createLineBorder(new Color(201,214,226)));
        for(var button:new JButton[]{btnHome,btnServices,btnAbout,btnmyrequests,clearButton,btnsubmit})
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        DateControl.attach(jComboBox1,false);
        for(Component component:jComboBox1.getComponents()){
            if(component instanceof JButton calendar){
                calendar.setText("\u25bc");
                calendar.setForeground(new Color(0,117,110));
                calendar.setFont(new Font("Dialog",Font.BOLD,11));
                calendar.setMargin(new Insets(0,0,0,0));
            }
        }
        jTextField4.registerKeyboardAction(this::jTextField4ActionPerformed,
            KeyStroke.getKeyStroke("control ENTER"),JComponent.WHEN_FOCUSED);
        cmbServiceCategory.setLabelFor(bxcategory);
        txtRequestTitle.setLabelFor(bxRequestTitle);
        txtDescription.setLabelFor(jTextField4);
        cmbPreferredDate.setLabelFor(jComboBox1);
        cmbTimeWindow.setLabelFor(bxTimeWindow);
        txtLocation.setLabelFor(bxLocation);
        searchLabel.setLabelFor(txtSearchServices);
        Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(820,bounds.width),Math.min(680,bounds.height)));
        setSize(Math.min(1060,bounds.width),Math.min(728,bounds.height));
        setLocationRelativeTo(null);
    }

    public JComboBox<String> getCategoryCombo(){return bxcategory;}
    public JComboBox<String> getTimeWindowCombo(){return bxTimeWindow;}
    public JTextField getTitleField(){return bxRequestTitle;}
    public JTextArea getDescriptionArea(){return jTextField4;}
    public JTextField getLocationField(){return bxLocation;}
    public JTextField getDateField(){return jComboBox1;}

    void showRequests(Component owner){new RequestActions(userId,owner).show();}
    boolean selectCategory(String term){
        if(term==null || term.isBlank())return false;
        for(int i=1;i<bxcategory.getItemCount();i++){
            if(bxcategory.getItemAt(i).toLowerCase(java.util.Locale.ROOT).contains(term.strip().toLowerCase(java.util.Locale.ROOT))){
                bxcategory.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }
    void startEdit(DAO.BookingDao.Job job){
        editing=job;
        lblcreate.setText("Edit request #"+job.id());
        btnsubmit.setText("Save changes");
        clearButton.setText("Reset");
        btnHome.setText("Back");
        btnmyrequests.setEnabled(false);
        bxcategory.setSelectedItem(job.category());
        bxRequestTitle.setText(job.title());
        jTextField4.setText(job.description());
        jComboBox1.setText(job.date().toString());
        bxTimeWindow.setSelectedItem(job.time());
        bxLocation.setText(job.location());
    }

    private void saveEdit(){
        try{
            String title=bxRequestTitle.getText().strip();
            String description=jTextField4.getText().strip();
            String address=bxLocation.getText().strip();
            if(bxcategory.getSelectedIndex()<1 || bxTimeWindow.getSelectedIndex()<1 ||
                title.isEmpty() || title.length()>100 || description.isEmpty() || description.length()>4000 ||
                address.isEmpty() || address.length()>500){
                JOptionPane.showMessageDialog(this,"Check all fields. Use up to 100 characters for the title, 4000 for the description and 500 for the address.");
                return;
            }
            LocalDate date=LocalDate.parse(jComboBox1.getText().strip());
            var request=new model.ServiceRequestModel((String)bxcategory.getSelectedItem(),title,description,
                date,(String)bxTimeWindow.getSelectedItem(),address);
            request.setUserId(userId);
            new DAO.BookingDao().edit(userId,editing,request);
            JOptionPane.showMessageDialog(this,"Request updated.");
            dispose();
        }catch(java.time.format.DateTimeParseException ex){
            JOptionPane.showMessageDialog(this,"Enter a valid date in YYYY-MM-DD format.");
        }catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }catch(java.sql.SQLException ex){
            JOptionPane.showMessageDialog(this,RequestActions.databaseMessage(ex));
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        header = new javax.swing.JPanel();
        nav = new javax.swing.JPanel();
        pnlFormCard = new javax.swing.JLabel();
        searchBar = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        txtSearchServices = new javax.swing.JTextField();
        navigation = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnServices = new javax.swing.JButton();
        btnmyrequests = new javax.swing.JButton();
        btnAbout = new javax.swing.JButton();
        hero = new javax.swing.JPanel();
        lblservices = new javax.swing.JLabel();
        lblcreate = new javax.swing.JLabel();
        lblmsg = new javax.swing.JLabel();
        workspace = new javax.swing.JPanel();
        columns = new javax.swing.JPanel();
        workCard = new javax.swing.JPanel();
        workTop = new javax.swing.JPanel();
        workTitle = new javax.swing.JLabel();
        cmbServiceCategoryBox = new javax.swing.JPanel();
        cmbServiceCategory = new javax.swing.JLabel();
        bxcategory = new javax.swing.JComboBox<>();
        txtRequestTitleBox = new javax.swing.JPanel();
        txtRequestTitle = new javax.swing.JLabel();
        bxRequestTitle = new javax.swing.JTextField();
        txtDescriptionBox = new javax.swing.JPanel();
        txtDescription = new javax.swing.JLabel();
        descriptionScroll = new javax.swing.JScrollPane();
        jTextField4 = new javax.swing.JTextArea();
        txtDescriptionTip = new javax.swing.JLabel();
        scheduleCard = new javax.swing.JPanel();
        scheduleTop = new javax.swing.JPanel();
        scheduleTitle = new javax.swing.JLabel();
        cmbPreferredDateBox = new javax.swing.JPanel();
        cmbPreferredDate = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JTextField();
        cmbTimeWindowBox = new javax.swing.JPanel();
        cmbTimeWindow = new javax.swing.JLabel();
        bxTimeWindow = new javax.swing.JComboBox<>();
        addressArea = new javax.swing.JPanel();
        txtLocationBox = new javax.swing.JPanel();
        txtLocation = new javax.swing.JLabel();
        bxLocation = new javax.swing.JTextField();
        txtLocationTip = new javax.swing.JLabel();
        availability = new javax.swing.JLabel();
        footer = new javax.swing.JPanel();
        notes = new javax.swing.JPanel();
        txtfreetopost = new javax.swing.JLabel();
        lbldescribe = new javax.swing.JLabel();
        buttons = new javax.swing.JPanel();
        clearButton = new javax.swing.JButton();
        btnsubmit = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Setyu | Service Requests");

        header.setBackground(new java.awt.Color(255, 255, 255));
        header.setLayout(new java.awt.BorderLayout(0, 0));

        nav.setBackground(new java.awt.Color(255, 255, 255));
        nav.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 22, 6, 22));
        nav.setLayout(new java.awt.BorderLayout(8, 8));

        pnlFormCard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Setyuuuuu (1) (1).jpg"))); // NOI18N
        nav.add(pnlFormCard, java.awt.BorderLayout.WEST);

        searchBar.setBackground(new java.awt.Color(255, 255, 255));
        searchBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(11, 12, 11, 12));
        searchBar.setLayout(new java.awt.BorderLayout(8, 8));

        searchLabel.setText("Search");
        searchLabel.setForeground(new java.awt.Color(80, 100, 124));
        searchLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        searchBar.add(searchLabel, java.awt.BorderLayout.WEST);

        txtSearchServices.setForeground(new java.awt.Color(18, 43, 86));
        txtSearchServices.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSearchServices.setPreferredSize(new java.awt.Dimension(140, 32));
        txtSearchServices.addActionListener(this::txtSearchServicesActionPerformed);
        searchBar.add(txtSearchServices, java.awt.BorderLayout.CENTER);

        nav.add(searchBar, java.awt.BorderLayout.CENTER);

        navigation.setBackground(new java.awt.Color(255, 255, 255));
        navigation.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));

        btnHome.setText("My profile");
        btnHome.setForeground(new java.awt.Color(18, 43, 86));
        btnHome.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHome.setOpaque(true);
        btnHome.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnHome.addActionListener(this::btnHomeActionPerformed);
        navigation.add(btnHome);

        btnServices.setText("Services");
        btnServices.setForeground(new java.awt.Color(18, 43, 86));
        btnServices.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnServices.setOpaque(true);
        btnServices.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnServices.addActionListener(this::btnServicesActionPerformed);
        navigation.add(btnServices);

        btnmyrequests.setText("My Requests");
        btnmyrequests.setForeground(new java.awt.Color(18, 43, 86));
        btnmyrequests.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnmyrequests.setOpaque(true);
        btnmyrequests.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnmyrequests.addActionListener(this::btnmyrequestsActionPerformed);
        navigation.add(btnmyrequests);

        btnAbout.setText("About");
        btnAbout.setForeground(new java.awt.Color(18, 43, 86));
        btnAbout.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAbout.setOpaque(true);
        btnAbout.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnAbout.addActionListener(this::btnAboutActionPerformed);
        navigation.add(btnAbout);

        nav.add(navigation, java.awt.BorderLayout.EAST);

        header.add(nav, java.awt.BorderLayout.NORTH);

        hero.setBackground(new java.awt.Color(18, 43, 86));
        hero.setBorder(javax.swing.BorderFactory.createEmptyBorder(11, 30, 11, 30));
        hero.setLayout(new java.awt.BorderLayout(5, 5));

        lblservices.setText("CUSTOMER   /   SERVICE REQUESTS");
        lblservices.setForeground(new java.awt.Color(163, 239, 224));
        lblservices.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        hero.add(lblservices, java.awt.BorderLayout.NORTH);

        lblcreate.setText("Post a service request");
        lblcreate.setForeground(new java.awt.Color(255, 255, 255));
        lblcreate.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        hero.add(lblcreate, java.awt.BorderLayout.CENTER);

        lblmsg.setText("Describe the job and choose a time that works for you.");
        lblmsg.setForeground(new java.awt.Color(214, 228, 245));
        lblmsg.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        hero.add(lblmsg, java.awt.BorderLayout.SOUTH);

        header.add(hero, java.awt.BorderLayout.CENTER);

        getContentPane().add(header, java.awt.BorderLayout.NORTH);

        workspace.setBackground(new java.awt.Color(241, 245, 249));
        workspace.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 24, 14, 24));
        workspace.setLayout(new java.awt.BorderLayout(8, 8));

        columns.setBackground(new java.awt.Color(241, 245, 249));
        columns.setLayout(new java.awt.GridLayout(1, 2, 18, 18));

        workCard.setBackground(new java.awt.Color(255, 255, 255));
        workCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 23, 16, 23));
        workCard.setLayout(new java.awt.BorderLayout(14, 14));

        workTop.setBackground(new java.awt.Color(255, 255, 255));
        workTop.setLayout(new java.awt.BorderLayout(14, 14));

        workTitle.setText("01    Service details");
        workTitle.setForeground(new java.awt.Color(0, 117, 110));
        workTitle.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        workTop.add(workTitle, java.awt.BorderLayout.NORTH);

        cmbServiceCategoryBox.setBackground(new java.awt.Color(255, 255, 255));
        cmbServiceCategoryBox.setLayout(new java.awt.BorderLayout(6, 6));

        cmbServiceCategory.setText("Category");
        cmbServiceCategory.setForeground(new java.awt.Color(18, 43, 86));
        cmbServiceCategory.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbServiceCategoryBox.add(cmbServiceCategory, java.awt.BorderLayout.NORTH);

        bxcategory.setForeground(new java.awt.Color(18, 43, 86));
        bxcategory.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        bxcategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select a service", "Laptop & IT Repair", "Electrical & Wiring", "Plumbing & Pipework", "Home Appliances", "Deep Cleaning", "Carpentry & Woodwork" }));
        bxcategory.setPreferredSize(new java.awt.Dimension(170, 38));
        cmbServiceCategoryBox.add(bxcategory, java.awt.BorderLayout.CENTER);

        workTop.add(cmbServiceCategoryBox, java.awt.BorderLayout.CENTER);

        txtRequestTitleBox.setBackground(new java.awt.Color(255, 255, 255));
        txtRequestTitleBox.setLayout(new java.awt.BorderLayout(6, 6));

        txtRequestTitle.setText("Request title");
        txtRequestTitle.setForeground(new java.awt.Color(18, 43, 86));
        txtRequestTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtRequestTitleBox.add(txtRequestTitle, java.awt.BorderLayout.NORTH);

        bxRequestTitle.setForeground(new java.awt.Color(18, 43, 86));
        bxRequestTitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        bxRequestTitle.setPreferredSize(new java.awt.Dimension(170, 38));
        txtRequestTitleBox.add(bxRequestTitle, java.awt.BorderLayout.CENTER);

        workTop.add(txtRequestTitleBox, java.awt.BorderLayout.SOUTH);

        workCard.add(workTop, java.awt.BorderLayout.NORTH);

        txtDescriptionBox.setBackground(new java.awt.Color(255, 255, 255));
        txtDescriptionBox.setLayout(new java.awt.BorderLayout(6, 6));

        txtDescription.setText("Work needed");
        txtDescription.setForeground(new java.awt.Color(18, 43, 86));
        txtDescription.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDescriptionBox.add(txtDescription, java.awt.BorderLayout.NORTH);

        descriptionScroll.setPreferredSize(new java.awt.Dimension(280, 100));

        jTextField4.setForeground(new java.awt.Color(18, 43, 86));
        jTextField4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTextField4.setLineWrap(true);
        jTextField4.setWrapStyleWord(true);
        jTextField4.setRows(4);
        descriptionScroll.setViewportView(jTextField4);

        txtDescriptionBox.add(descriptionScroll, java.awt.BorderLayout.CENTER);

        txtDescriptionTip.setText("Include the issue, model and any special requirements.");
        txtDescriptionTip.setForeground(new java.awt.Color(80, 100, 124));
        txtDescriptionTip.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtDescriptionBox.add(txtDescriptionTip, java.awt.BorderLayout.SOUTH);

        workCard.add(txtDescriptionBox, java.awt.BorderLayout.CENTER);

        columns.add(workCard);

        scheduleCard.setBackground(new java.awt.Color(255, 255, 255));
        scheduleCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 23, 16, 23));
        scheduleCard.setLayout(new java.awt.BorderLayout(14, 14));

        scheduleTop.setBackground(new java.awt.Color(255, 255, 255));
        scheduleTop.setLayout(new java.awt.BorderLayout(14, 14));

        scheduleTitle.setText("02    Time and location");
        scheduleTitle.setForeground(new java.awt.Color(0, 117, 110));
        scheduleTitle.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        scheduleTop.add(scheduleTitle, java.awt.BorderLayout.NORTH);

        cmbPreferredDateBox.setBackground(new java.awt.Color(255, 255, 255));
        cmbPreferredDateBox.setLayout(new java.awt.BorderLayout(6, 6));

        cmbPreferredDate.setText("Preferred date   (YYYY-MM-DD)");
        cmbPreferredDate.setForeground(new java.awt.Color(18, 43, 86));
        cmbPreferredDate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbPreferredDateBox.add(cmbPreferredDate, java.awt.BorderLayout.NORTH);

        jComboBox1.setForeground(new java.awt.Color(18, 43, 86));
        jComboBox1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jComboBox1.setPreferredSize(new java.awt.Dimension(170, 38));
        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);
        cmbPreferredDateBox.add(jComboBox1, java.awt.BorderLayout.CENTER);

        scheduleTop.add(cmbPreferredDateBox, java.awt.BorderLayout.CENTER);

        cmbTimeWindowBox.setBackground(new java.awt.Color(255, 255, 255));
        cmbTimeWindowBox.setLayout(new java.awt.BorderLayout(6, 6));

        cmbTimeWindow.setText("Time window");
        cmbTimeWindow.setForeground(new java.awt.Color(18, 43, 86));
        cmbTimeWindow.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbTimeWindowBox.add(cmbTimeWindow, java.awt.BorderLayout.NORTH);

        bxTimeWindow.setForeground(new java.awt.Color(18, 43, 86));
        bxTimeWindow.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        bxTimeWindow.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select a time slot", "Morning (8:00 AM - 12:00 PM)", "Afternoon (12:00 PM - 4:00 PM)", "Evening (4:00 PM - 7:30 PM)" }));
        bxTimeWindow.setPreferredSize(new java.awt.Dimension(170, 38));
        cmbTimeWindowBox.add(bxTimeWindow, java.awt.BorderLayout.CENTER);

        scheduleTop.add(cmbTimeWindowBox, java.awt.BorderLayout.SOUTH);

        scheduleCard.add(scheduleTop, java.awt.BorderLayout.NORTH);

        addressArea.setBackground(new java.awt.Color(255, 255, 255));
        addressArea.setLayout(new java.awt.BorderLayout(8, 8));

        txtLocationBox.setBackground(new java.awt.Color(255, 255, 255));
        txtLocationBox.setLayout(new java.awt.BorderLayout(6, 6));

        txtLocation.setText("Service address");
        txtLocation.setForeground(new java.awt.Color(18, 43, 86));
        txtLocation.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtLocationBox.add(txtLocation, java.awt.BorderLayout.NORTH);

        bxLocation.setForeground(new java.awt.Color(18, 43, 86));
        bxLocation.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        bxLocation.setPreferredSize(new java.awt.Dimension(170, 38));
        txtLocationBox.add(bxLocation, java.awt.BorderLayout.CENTER);

        txtLocationTip.setText("Enter the street, neighbourhood and city.");
        txtLocationTip.setForeground(new java.awt.Color(80, 100, 124));
        txtLocationTip.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtLocationBox.add(txtLocationTip, java.awt.BorderLayout.SOUTH);

        addressArea.add(txtLocationBox, java.awt.BorderLayout.NORTH);

        availability.setText("Choose today or a future date.");
        availability.setBackground(new java.awt.Color(227, 247, 243));
        availability.setForeground(new java.awt.Color(0, 117, 110));
        availability.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        availability.setOpaque(true);
        availability.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        addressArea.add(availability, java.awt.BorderLayout.SOUTH);

        scheduleCard.add(addressArea, java.awt.BorderLayout.CENTER);

        columns.add(scheduleCard);

        workspace.add(columns, java.awt.BorderLayout.CENTER);

        getContentPane().add(workspace, java.awt.BorderLayout.CENTER);

        footer.setBackground(new java.awt.Color(255, 255, 255));
        footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(13, 24, 13, 24));
        footer.setLayout(new java.awt.BorderLayout(8, 8));

        notes.setBackground(new java.awt.Color(255, 255, 255));
        notes.setLayout(new java.awt.BorderLayout(3, 3));

        txtfreetopost.setText("Free to post");
        txtfreetopost.setForeground(new java.awt.Color(0, 117, 110));
        txtfreetopost.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        notes.add(txtfreetopost, java.awt.BorderLayout.NORTH);

        lbldescribe.setText("Track your request and choose a provider in My Requests.");
        lbldescribe.setForeground(new java.awt.Color(80, 100, 124));
        lbldescribe.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        notes.add(lbldescribe, java.awt.BorderLayout.CENTER);

        footer.add(notes, java.awt.BorderLayout.CENTER);

        buttons.setBackground(new java.awt.Color(255, 255, 255));

        clearButton.setText("Clear");
        clearButton.setForeground(new java.awt.Color(18, 43, 86));
        clearButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        clearButton.setOpaque(true);
        clearButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        clearButton.addActionListener(this::clearButtonActionPerformed);
        buttons.add(clearButton);

        btnsubmit.setText("Submit request");
        btnsubmit.setBackground(new java.awt.Color(0, 117, 110));
        btnsubmit.setForeground(new java.awt.Color(255, 255, 255));
        btnsubmit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnsubmit.setOpaque(true);
        btnsubmit.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnsubmit.addActionListener(this::btnsubmitActionPerformed);
        buttons.add(btnsubmit);

        footer.add(buttons, java.awt.BorderLayout.EAST);

        getContentPane().add(footer, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSearchServicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchServicesActionPerformed
        String term=txtSearchServices.getText().strip();
        if(!selectCategory(term)){
            JOptionPane.showMessageDialog(this,"Enter part of a category, such as repair or plumbing.");
            return;
        }
        bxRequestTitle.requestFocusInWindow();
    }//GEN-LAST:event_txtSearchServicesActionPerformed

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        if(editing!=null){dispose();return;}
        if(userId<=0){
            var signIn = new Register();
            new controller.RegisterController(signIn).open();
            dispose();
            return;
        }
        var home=new Customer(this,userId);
        home.setVisible(true);
        setVisible(false);
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnServicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnServicesActionPerformed
        bxcategory.requestFocusInWindow();
        bxcategory.showPopup();
    }//GEN-LAST:event_btnServicesActionPerformed

    private void btnmyrequestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnmyrequestsActionPerformed
        showRequests(this);
    }//GEN-LAST:event_btnmyrequestsActionPerformed

    private void btnAboutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAboutActionPerformed
        ProfileActions.about(this);
    }//GEN-LAST:event_btnAboutActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        bxTimeWindow.requestFocusInWindow();
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        if(editing!=null){startEdit(editing);return;}
        bxcategory.setSelectedIndex(0);
        bxRequestTitle.setText("");
        jTextField4.setText("");
        jComboBox1.setText("");
        bxTimeWindow.setSelectedIndex(0);
        bxLocation.setText("");
        txtSearchServices.setText("");
        bxcategory.requestFocusInWindow();
    }//GEN-LAST:event_clearButtonActionPerformed

    private void btnsubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsubmitActionPerformed
        if(userId<=0){
            JOptionPane.showMessageDialog(this,"Sign in as a customer before submitting a request.");
            return;
        }
        if(editing==null)new controller.ServiceRequestController(this,userId).submitRequest();
        else saveEdit();
    }//GEN-LAST:event_btnsubmitActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt){
        jComboBox1.requestFocusInWindow();
    }

    public static void main(String[] args){
        EventQueue.invokeLater(()->new ServiceRequest().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel addressArea;
    private javax.swing.JLabel availability;
    private javax.swing.JButton btnAbout;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnServices;
    private javax.swing.JButton btnmyrequests;
    private javax.swing.JButton btnsubmit;
    private javax.swing.JPanel buttons;
    private javax.swing.JTextField bxLocation;
    private javax.swing.JTextField bxRequestTitle;
    private javax.swing.JComboBox<String> bxTimeWindow;
    private javax.swing.JComboBox<String> bxcategory;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel cmbPreferredDate;
    private javax.swing.JPanel cmbPreferredDateBox;
    private javax.swing.JLabel cmbServiceCategory;
    private javax.swing.JPanel cmbServiceCategoryBox;
    private javax.swing.JLabel cmbTimeWindow;
    private javax.swing.JPanel cmbTimeWindowBox;
    private javax.swing.JPanel columns;
    private javax.swing.JScrollPane descriptionScroll;
    private javax.swing.JPanel footer;
    private javax.swing.JPanel header;
    private javax.swing.JPanel hero;
    private javax.swing.JTextField jComboBox1;
    private javax.swing.JTextArea jTextField4;
    private javax.swing.JLabel lblcreate;
    private javax.swing.JLabel lbldescribe;
    private javax.swing.JLabel lblmsg;
    private javax.swing.JLabel lblservices;
    private javax.swing.JPanel nav;
    private javax.swing.JPanel navigation;
    private javax.swing.JPanel notes;
    private javax.swing.JLabel pnlFormCard;
    private javax.swing.JPanel scheduleCard;
    private javax.swing.JLabel scheduleTitle;
    private javax.swing.JPanel scheduleTop;
    private javax.swing.JPanel searchBar;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JLabel txtDescription;
    private javax.swing.JPanel txtDescriptionBox;
    private javax.swing.JLabel txtDescriptionTip;
    private javax.swing.JLabel txtLocation;
    private javax.swing.JPanel txtLocationBox;
    private javax.swing.JLabel txtLocationTip;
    private javax.swing.JLabel txtRequestTitle;
    private javax.swing.JPanel txtRequestTitleBox;
    private javax.swing.JTextField txtSearchServices;
    private javax.swing.JLabel txtfreetopost;
    private javax.swing.JPanel workCard;
    private javax.swing.JLabel workTitle;
    private javax.swing.JPanel workTop;
    private javax.swing.JPanel workspace;
    // End of variables declaration//GEN-END:variables
}
