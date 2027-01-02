/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.ServiceData;
import view.ServiceDiscoveryCard;
import model.CategoryData;
import view.ProductPage;

import javax.swing.JPanel;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import java.awt.BorderLayout;

import java.awt.FlowLayout;
import view.ServiceListingPage;



/**
 *
 * @author asus
 */
public class CustomerDiscoveryPageController {
    
    private final CustomerDiscoveryController discoveryController;
    private final int customerId;

    public CustomerDiscoveryPageController(int customerId) {
        this.customerId = customerId;
        discoveryController = new CustomerDiscoveryController();
    }
    
    public void loadServices(
            JPanel bestDealsCardsPanel,
            JPanel topRatedCardsPanel) {

        List<ServiceData> bestDealsServices =
                discoveryController.getBestDealsServices();

        List<ServiceData> topRatedServices =
                discoveryController.getTopRatedServices();

        bestDealsCardsPanel.removeAll();
        topRatedCardsPanel.removeAll();

        bestDealsCardsPanel.setLayout(
                new FlowLayout(FlowLayout.LEFT, 25, 5)
        );

        topRatedCardsPanel.setLayout(
                new FlowLayout(FlowLayout.LEFT, 25, 5)
        );

        // Best Deals
        for (ServiceData service : bestDealsServices) {
            bestDealsCardsPanel.add(
                    new ServiceDiscoveryCard(
                            service,
                            evt -> openProductPage(service.getServiceId())
                    )
            );
        }

        // Top Rated
        for (ServiceData service : topRatedServices) {
            topRatedCardsPanel.add(
                    new ServiceDiscoveryCard(
                            service,
                            evt -> openProductPage(service.getServiceId())
                    )
            );
        }

        bestDealsCardsPanel.revalidate();
        bestDealsCardsPanel.repaint();

        topRatedCardsPanel.revalidate();
        topRatedCardsPanel.repaint();
    }
    
    
    public void loadCategorySections(
        JPanel categorySectionsPanel,
        JPanel mainPanel) {

            List<CategoryData> categories =
                    discoveryController.getCategoriesWithActiveServices();
                
            categorySectionsPanel.removeAll();
                
            int totalHeight = 0;
                
            for (CategoryData category : categories) {
            
                List<ServiceData> services =
                        discoveryController.getActiveServicesByCategory(
                                category.getCategoryId()
                        );
                    
                List<CategoryData> subcategories =
                        discoveryController.getSubcategoriesWithActiveServices(
                                category.getCategoryId()
                        );
                    
                if (services.isEmpty() && subcategories.isEmpty()) {
                    continue;
                }
            
                JPanel categorySection = new JPanel(
                        new java.awt.BorderLayout(0, 10)
                );
            
                categorySection.setBackground(
                        new java.awt.Color(248, 250, 252)
                );
            
                categorySection.setBorder(
                        javax.swing.BorderFactory.createEmptyBorder(
                                0, 60, 0, 20
                        )
                );
            
                JLabel categoryTitle = new JLabel(
                        category.getCategoryName()
                );
            
                categoryTitle.setFont(
                        new java.awt.Font(
                                "Segoe UI", java.awt.Font.BOLD, 22
                        )
                );
                
                JPanel categoryHeader = new JPanel(new BorderLayout());

                categoryHeader.setBackground(new java.awt.Color(248, 250, 252));
                categoryHeader.setPreferredSize(new java.awt.Dimension(1280, 45));
                categoryHeader.setMaximumSize(
                        new java.awt.Dimension(Integer.MAX_VALUE, 45)
                );

                categoryHeader.add(categoryTitle, BorderLayout.WEST);

                JButton viewAllButton = new JButton("View All");

                viewAllButton.setBackground(new java.awt.Color(40, 120, 208));
                viewAllButton.setForeground(java.awt.Color.WHITE);
                viewAllButton.setFont(
                        new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13)
                );
                viewAllButton.setCursor(
                        new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
                );
                viewAllButton.setFocusable(false);

                viewAllButton.addActionListener(evt -> {
                
                    new ServiceListingPage(
                            category.getCategoryName(),
                            category.getCategoryId(),
                            customerId
                    ).setVisible(true);
            
                    java.awt.Window window =
                            javax.swing.SwingUtilities.getWindowAncestor(
                                    categorySectionsPanel
                            );
                    
                    if (window != null) {
                        window.dispose();
                    }
                });

                categoryHeader.add(viewAllButton, BorderLayout.EAST);
            
                JPanel contentPanel = new JPanel();
            
                contentPanel.setLayout(
                        new javax.swing.BoxLayout(
                                contentPanel,
                                javax.swing.BoxLayout.Y_AXIS
                        )
                );
            
                contentPanel.setBackground(
                        new java.awt.Color(248, 250, 252)
                );
                
                contentPanel.add(categoryHeader);
            
                // Display services directly assigned to the parent category.
                if (!services.isEmpty()) {
                
                    JPanel cardsPanel = createServiceCardsPanel(services);
                
                    contentPanel.add(createCategoryScrollPane(cardsPanel));
                }
            
                // Display each subcategory and its services.
                for (CategoryData subcategory : subcategories) {
                
                    List<ServiceData> subcategoryServices =
                            discoveryController.getActiveServicesByCategory(
                                    subcategory.getCategoryId()
                            );
                        
                    if (subcategoryServices.isEmpty()) {
                        continue;
                    }
                
                    JLabel subcategoryTitle = new JLabel(
                            subcategory.getCategoryName()
                    );
                
                    subcategoryTitle.setFont(
                            new java.awt.Font(
                                    "Segoe UI", java.awt.Font.BOLD, 18
                            )
                    );
                
                    subcategoryTitle.setBorder(
                            javax.swing.BorderFactory.createEmptyBorder(
                                    10, 0, 5, 0
                            )
                    );
                
                    contentPanel.add(subcategoryTitle);
                
                    JPanel subcategoryCards =
                            createServiceCardsPanel(subcategoryServices);
                
                    contentPanel.add(
                            createCategoryScrollPane(subcategoryCards)
                    );
                }
            
                categorySection.add(
                        contentPanel,
                        java.awt.BorderLayout.CENTER
                );
            
                int sectionHeight = 100
                        + (services.isEmpty() ? 0 : 290)
                        + (subcategories.size() * 340);
            
                categorySection.setPreferredSize(
                        new java.awt.Dimension(1360, sectionHeight)
                );
            
                categorySection.setMaximumSize(
                        new java.awt.Dimension(
                                Integer.MAX_VALUE, sectionHeight
                        )
                );
            
                categorySectionsPanel.add(categorySection);
            
                totalHeight += sectionHeight;
            }
        
            categorySectionsPanel.setPreferredSize(
                    new java.awt.Dimension(1360, totalHeight)
            );
        
            mainPanel.setPreferredSize(
                    new java.awt.Dimension(
                            1440, 930 + totalHeight + 50
                    )
            );
        
            categorySectionsPanel.revalidate();
            categorySectionsPanel.repaint();
        
            mainPanel.revalidate();
            mainPanel.repaint();
        }
        
        private JPanel createServiceCardsPanel(List<ServiceData> services) {

            JPanel cardsPanel = new JPanel(
                new java.awt.FlowLayout(
                    java.awt.FlowLayout.LEFT, 25, 5
                )
            );

            cardsPanel.setBackground(
                    new java.awt.Color(248, 250, 252)
            );

            for (ServiceData service : services) {
                cardsPanel.add(
                    new ServiceDiscoveryCard(
                            service,
                            evt -> openProductPage(service.getServiceId())
                    )
                );
            }

            return cardsPanel;
        }
        
        private JScrollPane createCategoryScrollPane(JPanel cardsPanel) {

            JScrollPane scrollPane = new JScrollPane(cardsPanel);

            scrollPane.setPreferredSize(
                new java.awt.Dimension(1280, 290)
            );

            scrollPane.setBorder(
                javax.swing.BorderFactory.createEmptyBorder()
            );

            scrollPane.setVerticalScrollBarPolicy(
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_NEVER
            );

            scrollPane.setHorizontalScrollBarPolicy(
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            return scrollPane;
        }
        
        private void openProductPage(int serviceId) {

        ProductPage productPage = new ProductPage();

        ProductController productController =
        new ProductController(productPage, customerId);

        productController.loadProduct(serviceId);

        productPage.setLocationRelativeTo(null);
        productPage.setVisible(true);
    }
}
