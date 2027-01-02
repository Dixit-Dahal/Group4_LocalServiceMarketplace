/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.ServicePageController;
import controller.ServiceController;
import controller.CategoryController;

import model.ServiceData;

import javax.swing.Icon;
import utils.ImageUtils;

import java.io.File;


/**
 *
 * @author asus
 */
public class ServicesPage extends javax.swing.JFrame {

    private final ServiceController serviceController = new ServiceController();
    private ServiceData editingService = null;
    private File selectedImageFile = null;
    
    private final CategoryController categoryController =
        new CategoryController();
    
    private final ServicePageController pageController =
        new ServicePageController();
    
    private Icon toggleOnIcon;
    private Icon toggleOffIcon;

    private final int currentProviderId;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ServicesPage.class.getName());

    /**
     * Creates new form ServicesPage
     */
    public ServicesPage(){
        this(1);    // Retain standalone testing support.
    }
    
    public ServicesPage(int providerId) {
        this.currentProviderId = providerId;
        initComponents();
        
        MyProfileButton.setText("My Profile");
        MyProfileButton.addActionListener(evt -> {
            ManageProviderExperience experiencePage =
                    new ManageProviderExperience(currentProviderId);
            experiencePage.setVisible(true);
            dispose();
        });
        MyServicesButton.setText("My Services");
        MyServicesButton.addActionListener(evt -> {
            ManageProviderSkills skillsPage =
                    new ManageProviderSkills(currentProviderId);
            skillsPage.setVisible(true);
            dispose();
        });
        SettingsButton.setText("Settings");
        LogoutButton.setText("Logout");

        javax.swing.JMenuItem manageBookingsItem =
                new javax.swing.JMenuItem("Manage Bookings");

        popupMenu.addSeparator();
        popupMenu.add(manageBookingsItem);

        manageBookingsItem.addActionListener(evt -> {
            ManageBookings bookingsView = new ManageBookings(currentProviderId);
            bookingsView.setVisible(true);
            dispose();
        });
        
        pageController.loadCategories(
        serviceCategorySelectionMenu,
        categoryController
        );
        System.out.println("Icon width: " + uploadImageIcon.getPreferredSize().width);
        System.out.println("Icon height: " + uploadImageIcon.getPreferredSize().height);
        uploadImageIcon.setIcon(
            ImageUtils.scaleImageFit(
                "view/icons/dragAndDrop.jpeg",
                uploadImageIcon.getPreferredSize().width,
                uploadImageIcon.getPreferredSize().height
            )
        );
        
        pageController.installImageDropHandler(
            dragAndDropArea,
            file -> {
                System.out.println("FILE DROPPED: " + file.getAbsolutePath());
                selectedImageFile = file;

                uploadImageIcon.setIcon(null);
                uploadImageIcon.setText(file.getName());
            }
        );
        
        toggleOnIcon = ImageUtils.loadSvgIcon("toggleOn.svg", 112, 35);
        toggleOffIcon = ImageUtils.loadSvgIcon("toggleOff.svg", 112, 35);

        statusToggleButton.setIcon(toggleOffIcon);

        statusToggleButton.addItemListener(e -> {
            if (statusToggleButton.isSelected()) {
                statusToggleButton.setIcon(toggleOnIcon);
            } else {
                statusToggleButton.setIcon(toggleOffIcon);
            }

            statusToggleButton.repaint();
        });
        
        loadServices();
        
        new controller.NavigationController(
                this,
                providerId,
                "PROVIDER",
                homeButton
        );
    }
    
    
    // Edit Services
    private void handleEditService(ServiceData service) {

        editingService = service;

        pageController.populateEditForm(
                service,
                serviceTitleVal,
                serviceDescriptionVal,
                servicePriceVal,
                serviceCategorySelectionMenu,
                jTabbedPane1,
                addServicePanel,
                statusToggleButton,
                inactiveServiceFact,
                uploadImageIcon
        );
    }
    
    
    // Delete Services
    private void handleDeleteService(ServiceData service) {

        boolean deleted = pageController.deleteService(
                service,
                currentProviderId,
                serviceController,
                this
        );

        if (deleted) {
            loadServices();
        }
    }
    
    
    // Load Services
    private void loadServices() {

        pageController.loadServices(
                servicePanel,
                currentProviderId,
                serviceController,
                this::handleDeleteService,
                this::handleEditService
        );
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        popupMenu = new javax.swing.JPopupMenu();
        MyProfileButton = new javax.swing.JMenuItem();
        MyServicesButton = new javax.swing.JMenuItem();
        SettingsButton = new javax.swing.JMenuItem();
        LogoutButton = new javax.swing.JMenuItem();
        statusPopupMenu = new javax.swing.JPopupMenu();
        AllStatusButton = new javax.swing.JMenuItem();
        ActiveButton = new javax.swing.JMenuItem();
        InactiveButton = new javax.swing.JMenuItem();
        pageBackground = new javax.swing.JPanel();
        navigationBar = new javax.swing.JPanel();
        searchField = new javax.swing.JPanel();
        searchIcon = new javax.swing.JLabel();
        searchBar = new java.awt.TextField();
        setyuLogo = new javax.swing.JLabel();
        homeButton = new javax.swing.JButton();
        profileIcon = new javax.swing.JButton();
        aboutButton = new javax.swing.JButton();
        menuButton = new javax.swing.JButton();
        navigationBarSeparator = new javax.swing.JSeparator();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        serviceListingPanel = new javax.swing.JPanel();
        myServicesScrollableTab = new javax.swing.JScrollPane();
        serviceListing = new javax.swing.JPanel();
        servicePanel = new javax.swing.JPanel();
        addServicePanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        addServicePageBackground = new javax.swing.JPanel();
        addServiceMetaField = new javax.swing.JPanel();
        addServiceTitle = new javax.swing.JLabel();
        addServiceDescription = new javax.swing.JLabel();
        serviceStatusLabel = new javax.swing.JLabel();
        serviceTitleVal = new javax.swing.JTextField();
        serviceTitleLabel = new javax.swing.JLabel();
        serviceDescriptionVal = new javax.swing.JTextField();
        serviceImageLabel = new javax.swing.JLabel();
        serviceCategoryLabel = new javax.swing.JLabel();
        serviceDescriptionLabel = new javax.swing.JLabel();
        inactiveServiceFact = new javax.swing.JLabel();
        statusToggleButton = new javax.swing.JToggleButton();
        servicePriceLabel = new javax.swing.JLabel();
        dragAndDropArea = new javax.swing.JPanel();
        uploadImageIcon = new javax.swing.JLabel();
        servicePriceField = new javax.swing.JPanel();
        nprLabel = new javax.swing.JLabel();
        servicePriceVal = new javax.swing.JTextField();
        activeLabel = new javax.swing.JLabel();
        serviceCategorySelectionMenu = new javax.swing.JComboBox<>();
        saveButton = new javax.swing.JButton();
        metaDescription = new javax.swing.JLabel();
        metaTitle = new javax.swing.JLabel();

        MyProfileButton.setText("jMenuItem1");
        popupMenu.add(MyProfileButton);

        MyServicesButton.setText("jMenuItem2");
        popupMenu.add(MyServicesButton);

        SettingsButton.setText("jMenuItem4");
        popupMenu.add(SettingsButton);

        LogoutButton.setText("jMenuItem3");
        popupMenu.add(LogoutButton);

        AllStatusButton.setText("jMenuItem3");
        statusPopupMenu.add(AllStatusButton);

        ActiveButton.setText("jMenuItem2");
        statusPopupMenu.add(ActiveButton);

        InactiveButton.setText("jMenuItem1");
        statusPopupMenu.add(InactiveButton);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(248, 249, 253));
        setPreferredSize(new java.awt.Dimension(1440, 850));
        setSize(new java.awt.Dimension(1440, 850));

        pageBackground.setBackground(new java.awt.Color(248, 249, 253));
        pageBackground.setPreferredSize(new java.awt.Dimension(1480, 750));

        navigationBar.setBackground(new java.awt.Color(248, 249, 253));

        searchField.setBackground(new java.awt.Color(255, 255, 255));
        searchField.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        searchIcon.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("view\\icons\\searchIcon.svg", 49, 54));
        searchIcon.setText("icon");

        searchBar.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        searchBar.setText("Search");
        searchBar.addActionListener(this::searchBarActionPerformed);

        javax.swing.GroupLayout searchFieldLayout = new javax.swing.GroupLayout(searchField);
        searchField.setLayout(searchFieldLayout);
        searchFieldLayout.setHorizontalGroup(
            searchFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchFieldLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(searchIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(searchBar, javax.swing.GroupLayout.PREFERRED_SIZE, 785, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        searchFieldLayout.setVerticalGroup(
            searchFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(searchBar, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
            .addComponent(searchIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        setyuLogo.setFont(new java.awt.Font("Copperplate Gothic Bold", 0, 24)); // NOI18N
        setyuLogo.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("view\\icons\\setyuLogo.svg", 120, 56));
        setyuLogo.setText("Setyu");
        setyuLogo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        homeButton.setFont(new java.awt.Font("Cascadia Mono", 0, 14)); // NOI18N
        homeButton.setText("Home");

        profileIcon.setText("profile");
        profileIcon.addActionListener(this::profileIconActionPerformed);

        aboutButton.setFont(new java.awt.Font("Cascadia Mono", 0, 14)); // NOI18N
        aboutButton.setText("About");
        aboutButton.addActionListener(this::aboutButtonActionPerformed);

        menuButton.setFont(new java.awt.Font("Cascadia Mono", 0, 14)); // NOI18N
        menuButton.setText("Menu");
        menuButton.addActionListener(this::menuButtonActionPerformed);

        javax.swing.GroupLayout navigationBarLayout = new javax.swing.GroupLayout(navigationBar);
        navigationBar.setLayout(navigationBarLayout);
        navigationBarLayout.setHorizontalGroup(
            navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, navigationBarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(navigationBarLayout.createSequentialGroup()
                        .addComponent(setyuLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(aboutButton, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(homeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(menuButton, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(profileIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26))
                    .addGroup(navigationBarLayout.createSequentialGroup()
                        .addComponent(navigationBarSeparator)
                        .addContainerGap())))
        );
        navigationBarLayout.setVerticalGroup(
            navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(navigationBarLayout.createSequentialGroup()
                .addGroup(navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(homeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(aboutButton, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(menuButton, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(profileIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(navigationBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(navigationBarLayout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, navigationBarLayout.createSequentialGroup()
                            .addGap(14, 14, 14)
                            .addComponent(setyuLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(navigationBarSeparator, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jTabbedPane1.setPreferredSize(new java.awt.Dimension(1474, 800));

        serviceListingPanel.setBackground(new java.awt.Color(255, 255, 255));
        serviceListingPanel.setPreferredSize(new java.awt.Dimension(1438, 700));

        myServicesScrollableTab.setPreferredSize(new java.awt.Dimension(1400, 800));

        servicePanel.setBackground(new java.awt.Color(255, 255, 255));
        servicePanel.setLayout(new javax.swing.BoxLayout(servicePanel, javax.swing.BoxLayout.Y_AXIS));

        javax.swing.GroupLayout serviceListingLayout = new javax.swing.GroupLayout(serviceListing);
        serviceListing.setLayout(serviceListingLayout);
        serviceListingLayout.setHorizontalGroup(
            serviceListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1470, Short.MAX_VALUE)
            .addGroup(serviceListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(serviceListingLayout.createSequentialGroup()
                    .addComponent(servicePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 1463, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 7, Short.MAX_VALUE)))
        );
        serviceListingLayout.setVerticalGroup(
            serviceListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 740, Short.MAX_VALUE)
            .addGroup(serviceListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(serviceListingLayout.createSequentialGroup()
                    .addComponent(servicePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 731, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 9, Short.MAX_VALUE)))
        );

        myServicesScrollableTab.setViewportView(serviceListing);

        javax.swing.GroupLayout serviceListingPanelLayout = new javax.swing.GroupLayout(serviceListingPanel);
        serviceListingPanel.setLayout(serviceListingPanelLayout);
        serviceListingPanelLayout.setHorizontalGroup(
            serviceListingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(serviceListingPanelLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(myServicesScrollableTab, javax.swing.GroupLayout.DEFAULT_SIZE, 1464, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        serviceListingPanelLayout.setVerticalGroup(
            serviceListingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(serviceListingPanelLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(myServicesScrollableTab, javax.swing.GroupLayout.DEFAULT_SIZE, 652, Short.MAX_VALUE)
                .addGap(9, 9, 9))
        );

        jTabbedPane1.addTab("My Services", serviceListingPanel);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(1380, 700));

        addServicePageBackground.setBackground(new java.awt.Color(255, 255, 255));

        addServiceMetaField.setBackground(new java.awt.Color(255, 255, 255));

        addServiceTitle.setFont(new java.awt.Font("Georgia", 1, 24)); // NOI18N
        addServiceTitle.setText("Add New Service");

        addServiceDescription.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        addServiceDescription.setText("Create a new service listing to showcase your skills and services");

        javax.swing.GroupLayout addServiceMetaFieldLayout = new javax.swing.GroupLayout(addServiceMetaField);
        addServiceMetaField.setLayout(addServiceMetaFieldLayout);
        addServiceMetaFieldLayout.setHorizontalGroup(
            addServiceMetaFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(addServiceMetaFieldLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(addServiceMetaFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(addServiceTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 478, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addServiceDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 954, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        addServiceMetaFieldLayout.setVerticalGroup(
            addServiceMetaFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(addServiceMetaFieldLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(addServiceTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(addServiceDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        serviceStatusLabel.setText("Service Status");

        serviceTitleVal.addActionListener(this::serviceTitleValActionPerformed);

        serviceTitleLabel.setText("Service Title");

        serviceImageLabel.setText("Service Image");

        serviceCategoryLabel.setText("Category");

        serviceDescriptionLabel.setText("Description");

        inactiveServiceFact.setText("Inactive Services Won't appear in Customer Search results.");

        statusToggleButton.setText("jToggleButton1");
        statusToggleButton.setBorder(null);
        statusToggleButton.setBorderPainted(false);
        statusToggleButton.setContentAreaFilled(false);
        statusToggleButton.setFocusPainted(false);
        statusToggleButton.setPreferredSize(new java.awt.Dimension(112, 35));
        statusToggleButton.addActionListener(this::statusToggleButtonActionPerformed);

        servicePriceLabel.setText("Price (NPR)");

        dragAndDropArea.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        uploadImageIcon.setPreferredSize(new java.awt.Dimension(587, 152));
        uploadImageIcon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                uploadImageIconMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout dragAndDropAreaLayout = new javax.swing.GroupLayout(dragAndDropArea);
        dragAndDropArea.setLayout(dragAndDropAreaLayout);
        dragAndDropAreaLayout.setHorizontalGroup(
            dragAndDropAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(uploadImageIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 587, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        dragAndDropAreaLayout.setVerticalGroup(
            dragAndDropAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dragAndDropAreaLayout.createSequentialGroup()
                .addComponent(uploadImageIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        servicePriceField.setBackground(new java.awt.Color(255, 255, 255));
        servicePriceField.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(204, 204, 204), 1, true));

        nprLabel.setBackground(java.awt.Color.cyan);
        nprLabel.setForeground(new java.awt.Color(51, 51, 255));
        nprLabel.setText("  NPR");
        nprLabel.setAlignmentX(0.5F);

        servicePriceVal.setText("0");
        servicePriceVal.setBorder(null);
        servicePriceVal.addActionListener(this::servicePriceValActionPerformed);

        javax.swing.GroupLayout servicePriceFieldLayout = new javax.swing.GroupLayout(servicePriceField);
        servicePriceField.setLayout(servicePriceFieldLayout);
        servicePriceFieldLayout.setHorizontalGroup(
            servicePriceFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(servicePriceFieldLayout.createSequentialGroup()
                .addComponent(nprLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(servicePriceVal, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        servicePriceFieldLayout.setVerticalGroup(
            servicePriceFieldLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(nprLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(servicePriceVal, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        activeLabel.setText("Active");

        serviceCategorySelectionMenu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        serviceCategorySelectionMenu.addActionListener(this::serviceCategorySelectionMenuActionPerformed);

        saveButton.setText("Save");
        saveButton.addActionListener(this::saveButtonActionPerformed);

        javax.swing.GroupLayout addServicePageBackgroundLayout = new javax.swing.GroupLayout(addServicePageBackground);
        addServicePageBackground.setLayout(addServicePageBackgroundLayout);
        addServicePageBackgroundLayout.setHorizontalGroup(
            addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(addServiceMetaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(serviceCategoryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(serviceTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(servicePriceLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(serviceDescriptionLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(serviceStatusLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(serviceImageLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                                .addGap(65, 65, 65)
                                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(serviceCategorySelectionMenu, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(serviceTitleVal)
                                        .addComponent(servicePriceField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                                        .addComponent(statusToggleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(activeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(inactiveServiceFact, javax.swing.GroupLayout.PREFERRED_SIZE, 408, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(serviceDescriptionVal, javax.swing.GroupLayout.PREFERRED_SIZE, 1108, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                                .addGap(177, 177, 177)
                                .addComponent(dragAndDropArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                        .addGap(583, 583, 583)
                        .addComponent(saveButton, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(99, Short.MAX_VALUE))
        );
        addServicePageBackgroundLayout.setVerticalGroup(
            addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                .addComponent(addServiceMetaField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(serviceTitleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(serviceTitleVal, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(serviceCategoryLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(serviceCategorySelectionMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(servicePriceField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(servicePriceLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(serviceDescriptionVal, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(serviceDescriptionLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(serviceStatusLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(addServicePageBackgroundLayout.createSequentialGroup()
                        .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(activeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(statusToggleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(1, 1, 1)
                        .addComponent(inactiveServiceFact)))
                .addGap(24, 24, 24)
                .addGroup(addServicePageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(serviceImageLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dragAndDropArea, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(saveButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(170, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(addServicePageBackground);

        javax.swing.GroupLayout addServicePanelLayout = new javax.swing.GroupLayout(addServicePanel);
        addServicePanel.setLayout(addServicePanelLayout);
        addServicePanelLayout.setHorizontalGroup(
            addServicePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1470, Short.MAX_VALUE)
        );
        addServicePanelLayout.setVerticalGroup(
            addServicePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(addServicePanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Add New Service", addServicePanel);

        metaDescription.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        metaDescription.setText("Create, edit, and manage your service listings. Changes are reflected immediately in customer search results.");

        metaTitle.setFont(new java.awt.Font("Georgia", 1, 24)); // NOI18N
        metaTitle.setText("Manage Service Listings");

        javax.swing.GroupLayout pageBackgroundLayout = new javax.swing.GroupLayout(pageBackground);
        pageBackground.setLayout(pageBackgroundLayout);
        pageBackgroundLayout.setHorizontalGroup(
            pageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pageBackgroundLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(pageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pageBackgroundLayout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addGroup(pageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(metaTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 323, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(metaDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 887, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(519, 519, 519))
                    .addComponent(navigationBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pageBackgroundLayout.createSequentialGroup()
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        pageBackgroundLayout.setVerticalGroup(
            pageBackgroundLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pageBackgroundLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(navigationBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(metaTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(metaDescription)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(pageBackground, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pageBackground, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 97, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchBarActionPerformed

    private void profileIconActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profileIconActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profileIconActionPerformed

    private void aboutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_aboutButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_aboutButtonActionPerformed

    private void menuButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuButtonActionPerformed
        
        popupMenu.show(menuButton, 0, menuButton.getHeight());
    }//GEN-LAST:event_menuButtonActionPerformed

    private void serviceTitleValActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_serviceTitleValActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_serviceTitleValActionPerformed

    private void serviceCategorySelectionMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_serviceCategorySelectionMenuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_serviceCategorySelectionMenuActionPerformed

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed
        
        String title = serviceTitleVal.getText().trim();
        String description = serviceDescriptionVal.getText().trim();
        String category = String.valueOf(
                serviceCategorySelectionMenu.getSelectedItem()
        );
        String priceText = servicePriceVal.getText().trim();

        double price;

        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid service price.",
                    "Invalid Price",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String status = statusToggleButton.isSelected()
                ? "Active"
                : "Inactive";

        boolean isNewService = editingService == null;

        String imageFileName = null;

        if (selectedImageFile != null) {
            imageFileName = ImageUtils.saveImage(selectedImageFile);

            if (imageFileName == null) {
                javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Unable to save the selected image.",
                    "Image Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }

        boolean success = pageController.saveService(
                editingService,
                currentProviderId,
                title,
                description,
                category,
                price,
                imageFileName,
                status,
                serviceController
            );

        if (success) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    isNewService
                            ? "Service added successfully!"
                            : "Service updated successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE
            );

            pageController.clearForm(
                    serviceTitleVal,
                    serviceDescriptionVal,
                    servicePriceVal,
                    serviceCategorySelectionMenu,
                    statusToggleButton,
                    inactiveServiceFact
            );

            editingService = null;
            loadServices();
            selectedImageFile = null;
        }
    }//GEN-LAST:event_saveButtonActionPerformed

    private void statusToggleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusToggleButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_statusToggleButtonActionPerformed

    private void uploadImageIconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_uploadImageIconMouseClicked
       
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();

        fileChooser.setDialogTitle("Select Service Image");

        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image Files (JPG, JPEG, PNG)", "jpg", "jpeg", "png"
        ));

        int result = fileChooser.showOpenDialog(this);

        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            selectedImageFile = selectedFile;

            uploadImageIcon.setIcon(null);
            uploadImageIcon.setText(selectedFile.getName());
        }
    }//GEN-LAST:event_uploadImageIconMouseClicked

    private void servicePriceValActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_servicePriceValActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_servicePriceValActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ServicesPage().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem ActiveButton;
    private javax.swing.JMenuItem AllStatusButton;
    private javax.swing.JMenuItem InactiveButton;
    private javax.swing.JMenuItem LogoutButton;
    private javax.swing.JMenuItem MyProfileButton;
    private javax.swing.JMenuItem MyServicesButton;
    private javax.swing.JMenuItem SettingsButton;
    private javax.swing.JButton aboutButton;
    private javax.swing.JLabel activeLabel;
    private javax.swing.JLabel addServiceDescription;
    private javax.swing.JPanel addServiceMetaField;
    private javax.swing.JPanel addServicePageBackground;
    private javax.swing.JPanel addServicePanel;
    private javax.swing.JLabel addServiceTitle;
    private javax.swing.JPanel dragAndDropArea;
    private javax.swing.JButton homeButton;
    private javax.swing.JLabel inactiveServiceFact;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JButton menuButton;
    private javax.swing.JLabel metaDescription;
    private javax.swing.JLabel metaTitle;
    private javax.swing.JScrollPane myServicesScrollableTab;
    private javax.swing.JPanel navigationBar;
    private javax.swing.JSeparator navigationBarSeparator;
    private javax.swing.JLabel nprLabel;
    private javax.swing.JPanel pageBackground;
    private javax.swing.JPopupMenu popupMenu;
    private javax.swing.JButton profileIcon;
    private javax.swing.JButton saveButton;
    private java.awt.TextField searchBar;
    private javax.swing.JPanel searchField;
    private javax.swing.JLabel searchIcon;
    private javax.swing.JLabel serviceCategoryLabel;
    private javax.swing.JComboBox<String> serviceCategorySelectionMenu;
    private javax.swing.JLabel serviceDescriptionLabel;
    private javax.swing.JTextField serviceDescriptionVal;
    private javax.swing.JLabel serviceImageLabel;
    private javax.swing.JPanel serviceListing;
    private javax.swing.JPanel serviceListingPanel;
    private javax.swing.JPanel servicePanel;
    private javax.swing.JPanel servicePriceField;
    private javax.swing.JLabel servicePriceLabel;
    private javax.swing.JTextField servicePriceVal;
    private javax.swing.JLabel serviceStatusLabel;
    private javax.swing.JLabel serviceTitleLabel;
    private javax.swing.JTextField serviceTitleVal;
    private javax.swing.JLabel setyuLogo;
    private javax.swing.JPopupMenu statusPopupMenu;
    private javax.swing.JToggleButton statusToggleButton;
    private javax.swing.JLabel uploadImageIcon;
    // End of variables declaration//GEN-END:variables
}