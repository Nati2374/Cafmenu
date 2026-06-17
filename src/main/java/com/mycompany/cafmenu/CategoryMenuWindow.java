package com.mycompany.cafmenu;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// ============================================================================
// CORE UI CONTAINER: HORIZONTAL MENU SELECTION VIEW CONTAINER
// ============================================================================
public class CategoryMenuWindow {
    private final String category;
    private final OrderManager orderManager;
    private final JFrame parentFrame;
    private JButton trayBtn;

    public CategoryMenuWindow(String category, JFrame parentFrame, OrderManager orderManager) {
        this.category = category;
        this.parentFrame = parentFrame;
        this.orderManager = orderManager;
        renderCategoryFrame();
    }

    private void renderCategoryFrame() {
        JFrame frame = new JFrame(category.toUpperCase() + " MENU");
        frame.setSize(1000, 750);
        frame.setLocationRelativeTo(parentFrame);
        frame.setLayout(new BorderLayout());

        // --- TOP HEADER ACTION BAR ---
        JPanel topHeaderPanel = new JPanel(new BorderLayout(15, 0));
        topHeaderPanel.setBackground(new Color(44, 62, 80));
        topHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel leftHeaderCluster = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftHeaderCluster.setOpaque(false);

        JButton backBtn = new JButton("Back to Menu");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setBackground(new Color(52, 73, 94)); 
        backBtn.setForeground(Color.WHITE);
        backBtn.setPreferredSize(new Dimension(130, 38));
        backBtn.setOpaque(true);
        backBtn.setContentAreaFilled(true);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        backBtn.addActionListener(e -> {
            frame.dispose();
            parentFrame.setVisible(true); 
        });
        leftHeaderCluster.add(backBtn);

        JLabel menuTitleLabel = new JLabel(category.toUpperCase() + " MENU");
        menuTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        menuTitleLabel.setForeground(Color.WHITE);
        leftHeaderCluster.add(menuTitleLabel);
        
        topHeaderPanel.add(leftHeaderCluster, BorderLayout.WEST);

        // ⚡ ICON-BASED TRAY ACTION BUTTON
        int currentCount = orderManager.getCurrentTrayItems().size();
        trayBtn = new JButton("Tray (" + currentCount + ")");
        trayBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        trayBtn.setBackground(new Color(46, 204, 113));
        trayBtn.setForeground(Color.WHITE);
        trayBtn.setPreferredSize(new Dimension(150, 38));

        File cartIconFile = new File("images/mdi--cart.png");
        if (!cartIconFile.exists()) {
            cartIconFile = new File("src/main/resources/images/mdi--cart.png");
        }

        if (cartIconFile.exists()) {
            ImageIcon cartIcon = new ImageIcon(cartIconFile.getAbsolutePath());
            Image scaledCart = cartIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            trayBtn.setIcon(new ImageIcon(scaledCart));
        }
        
        trayBtn.setOpaque(true);
        trayBtn.setContentAreaFilled(true);
        trayBtn.setBorderPainted(false);
        trayBtn.setFocusPainted(false);
        trayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // ⚡ FIXED: Now passing the required 3 arguments, including the refresh callback macro
        trayBtn.addActionListener(e -> {
            new ReceiptWindow(frame, orderManager, () -> {
                int updatedCount = orderManager.getCurrentTrayItems().size();
                trayBtn.setText("Tray (" + updatedCount + ")");
            });
        });
        topHeaderPanel.add(trayBtn, BorderLayout.EAST);
        frame.add(topHeaderPanel, BorderLayout.NORTH);

        // --- MAIN TWO-COLUMN LIST GRID LAYOUT CONTAINER ---
        JPanel mainGridBody = new JPanel(new GridLayout(0, 2, 20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                File bgFile = new File("images/background.png");
                if (!bgFile.exists()) {
                    bgFile = new File("src/main/resources/images/background.png");
                }
                if (bgFile.exists()) {
                    ImageIcon bgIcon = new ImageIcon(bgFile.getAbsolutePath());
                    g.drawImage(bgIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(236, 240, 241));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainGridBody.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT id, name, category, price, description, size, image_name FROM menu_items WHERE category = ?")) {
            
            pstmt.setString(1, category);
            int sequentialNumber = 1;

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MenuItem item = new MenuItem(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("category"), rs.getDouble("price"),
                        rs.getString("description"), rs.getString("size"),
                        rs.getString("image_name")
                    );

                    JPanel rowCard = new JPanel(new BorderLayout(15, 0));
                    rowCard.setBackground(new Color(255, 255, 255, 240));
                    rowCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                    JPanel imgContainer = new JPanel(new BorderLayout());
                    imgContainer.setPreferredSize(new Dimension(100, 90));
                    imgContainer.setBackground(new Color(240, 240, 240));

                    JLabel imgLabel = new JLabel("", JLabel.CENTER);
                    
                    String dbImageName = item.getImageName();
                    File finalImageFile = null;

                    if (dbImageName != null && !dbImageName.trim().isEmpty()) {
                        String[] variations = {
                            "images/" + dbImageName,
                            "src/main/resources/images/" + dbImageName,
                            "target/classes/images/" + dbImageName
                        };

                        for (String path : variations) {
                            File fCheck = new File(path);
                            if (fCheck.exists()) {
                                finalImageFile = fCheck;
                                break;
                            }
                            
                            int dotIndex = path.lastIndexOf(".");
                            if (dotIndex != -1) {
                                String baseNameWithoutExt = path.substring(0, dotIndex);
                                String[] fallbackExtensions = { ".jpeg", ".jpg", ".png" };
                                
                                for (String ext : fallbackExtensions) {
                                    File fAlt = new File(baseNameWithoutExt + ext);
                                    if (fAlt.exists()) {
                                        finalImageFile = fAlt;
                                        break;
                                    }
                                }
                            }
                            if (finalImageFile != null) break;
                        }
                    }

                    if (finalImageFile != null && finalImageFile.exists()) {
                        ImageIcon icon = new ImageIcon(finalImageFile.getAbsolutePath());
                        Image scaled = icon.getImage().getScaledInstance(100, 90, Image.SCALE_SMOOTH);
                        imgLabel.setIcon(new ImageIcon(scaled));
                        imgLabel.setText(""); 
                    } else {
                        imgLabel.setIcon(null);
                        imgLabel.setText("[ ]"); 
                        imgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                        imgLabel.setForeground(Color.LIGHT_GRAY);
                    }
                    
                    imgContainer.add(imgLabel, BorderLayout.CENTER);
                    rowCard.add(imgContainer, BorderLayout.WEST);

                    JPanel centerMetaFields = new JPanel(new GridLayout(3, 1, 0, 2));
                    centerMetaFields.setOpaque(false);

                    JLabel titleText = new JLabel(sequentialNumber + ". " + item.getName() + " (" + item.getSize() + ")");
                    titleText.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    titleText.setForeground(new Color(44, 62, 80));

                    JLabel descText = new JLabel(item.getDescription() == null || item.getDescription().isEmpty() ? 
                        "Freshly prepared item ready to serve" : item.getDescription());
                    descText.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                    descText.setForeground(Color.GRAY);

                    JLabel priceText = new JLabel(String.format("%.2f Birr", item.getPrice()));
                    priceText.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    priceText.setForeground(new Color(44, 62, 80));

                    centerMetaFields.add(titleText);
                    centerMetaFields.add(descText);
                    centerMetaFields.add(priceText);
                    rowCard.add(centerMetaFields, BorderLayout.CENTER);

                    JPanel actionRightColumn = new JPanel(new GridBagLayout());
                    actionRightColumn.setOpaque(false);

                    JButton addBtn = new JButton("Add");
                    addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    addBtn.setBackground(new Color(46, 204, 113)); 
                    addBtn.setForeground(Color.WHITE);
                    addBtn.setPreferredSize(new Dimension(90, 32));
                    addBtn.setOpaque(true);
                    addBtn.setContentAreaFilled(true);
                    addBtn.setBorderPainted(false);
                    addBtn.setFocusPainted(false);
                    addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                    addBtn.addActionListener(e -> {
                        orderManager.addItemToTray(item);
                        int updatedCount = orderManager.getCurrentTrayItems().size();
                        trayBtn.setText("Tray (" + updatedCount + ")");
                    });

                    actionRightColumn.add(addBtn);
                    rowCard.add(actionRightColumn, BorderLayout.EAST);

                    mainGridBody.add(rowCard);
                    sequentialNumber++;
                }
            }
        } catch (Exception ex) {
            System.err.println("Catalog intake pipeline failure: " + ex.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(mainGridBody);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        frame.add(scrollPane, BorderLayout.CENTER);

        frame.setVisible(true);
    }
}