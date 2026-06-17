package com.mycompany.cafmenu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================================================
// CORE UI CONTAINER: MASTER REGISTRATION SYSTEM ROUTER FRAME
// - Handles Window bounds, OS Native 'Look & Feel' scaling, and parent layout.
// - Acts as the primary anchor for all dynamic views and child panels.
// ============================================================================
public class Cafmenu {
    private JFrame loginFrame;
    private OrderManager orderManager;
    private File selectedImageFile = null; 

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set system look and feel.");
        }
        SwingUtilities.invokeLater(() -> new Cafmenu().showLoginWindow());
    }

    public void showLoginWindow() {
        loginFrame = new JFrame("System Authorization Login");
        loginFrame.setSize(450, 320);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);

        // ----------------------------------------------------------------------------
        // VIEW PANEL: LOGIN UI BACKGROUND SCREEN LAYOUT CONTAINER
        // - Configures layout bounds, bounds alignment, and color themes.
        // - Houses grouped input text fields, labels, and event controllers.
        // ----------------------------------------------------------------------------
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(44, 62, 80));

        JLabel titleLabel = new JLabel("CAFETERIA SYSTEM LOGIN", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(243, 156, 18));
        titleLabel.setBounds(20, 20, 410, 30);
        panel.add(titleLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(50, 80, 100, 25);
        panel.add(userLabel);

        JTextField userText = new JTextField();
        userText.setBounds(150, 80, 220, 25);
        panel.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(50, 120, 100, 25);
        panel.add(passLabel);

        JPasswordField passText = new JPasswordField();
        passText.setBounds(150, 120, 220, 25);
        panel.add(passText);

        // ⚡ CRITICAL CONTROL: ACTION CONTROLLER BUTTON
        // - Needs setOpaque(true) & setContentAreaFilled(true) for stable Windows OS styling.
        // - Triggers business workflow calculations or queries backend database workers.
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(46, 204, 113)); 
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(true); 
        loginButton.setBounds(150, 180, 220, 40);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(loginButton);

        // DB LINK -------------------------------------------------------------------
        // SQL TRANSACTION ENGINE: AUTHORIZATION USER VERIFICATION LOCK
        // - Direct execution point to connection pools via DatabaseConfig.java.
        // - Formulates or modifies relational records synchronously.
        // ---------------------------------------------------------------------------
        loginButton.addActionListener(e -> {
            String username = userText.getText().trim();
            String password = new String(passText.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginFrame, "Please fill in all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT role FROM users WHERE username = ? AND password = ?")) {
                
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String role = rs.getString("role");
                        loginFrame.dispose();

                        if (role.equalsIgnoreCase("admin")) {
                            showAdminDashboard();
                        } else if (role.equalsIgnoreCase("sales")) {
                            this.orderManager = new OrderManager();
                            createAndShowMainGUI();
                        }
                    } else {
                        JOptionPane.showMessageDialog(loginFrame, "Invalid Username or Password!", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(loginFrame, "Database Connection Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        loginFrame.add(panel);
        loginFrame.setVisible(true);
    }

    private void showAdminDashboard() {
        JFrame adminFrame = new JFrame("Admin Control Dashboard");
        adminFrame.setSize(650, 600);
        adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminFrame.setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // ----------------------------------------------------------------------------
        // VIEW PANEL: TAB 1 PANEL CONTAINER - ADD INVENTORY ENTRIES
        // - Configures layout bounds, bounds alignment, and color themes.
        // - Houses grouped input text fields, labels, and event controllers.
        // ----------------------------------------------------------------------------
        JPanel addPanel = new JPanel(null);
        addPanel.setBackground(new Color(34, 49, 63));

        JLabel header = new JLabel("ADD NEW MENU ITEM TO DATABASE", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(new Color(230, 126, 34));
        header.setBounds(10, 15, 610, 25);
        addPanel.add(header);

        JLabel lblName = new JLabel("Item Name:");
        lblName.setForeground(Color.WHITE);
        lblName.setBounds(50, 70, 120, 25);
        addPanel.add(lblName);

        JTextField txtName = new JTextField();
        txtName.setBounds(180, 70, 380, 25);
        addPanel.add(txtName);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setForeground(Color.WHITE);
        lblCategory.setBounds(50, 115, 120, 25);
        addPanel.add(lblCategory);

        JComboBox<String> comboCategory = new JComboBox<>(new String[]{"Food", "Drinks", "Dessert"});
        comboCategory.setBounds(180, 115, 380, 25);
        addPanel.add(comboCategory);

        JLabel lblPrice = new JLabel("Price (Birr):");
        lblPrice.setForeground(Color.WHITE);
        lblPrice.setBounds(50, 160, 120, 25);
        addPanel.add(lblPrice);

        JTextField txtPrice = new JTextField();
        txtPrice.setBounds(180, 160, 380, 25);
        addPanel.add(txtPrice);

        JLabel lblSize = new JLabel("Portion Size:");
        lblSize.setForeground(Color.WHITE);
        lblSize.setBounds(50, 205, 120, 25);
        addPanel.add(lblSize);

        JTextField txtSize = new JTextField();
        txtSize.setText("Regular");
        txtSize.setBounds(180, 205, 380, 25);
        addPanel.add(txtSize);

        JLabel lblDesc = new JLabel("Description:");
        lblDesc.setForeground(Color.WHITE);
        lblDesc.setBounds(50, 250, 120, 25);
        addPanel.add(lblDesc);

        JTextField txtDesc = new JTextField();
        txtDesc.setBounds(180, 250, 380, 25);
        addPanel.add(txtDesc);

        JLabel lblPic = new JLabel("Item Picture:");
        lblPic.setForeground(Color.WHITE);
        lblPic.setBounds(50, 295, 120, 25);
        addPanel.add(lblPic);

        // ⚡ CRITICAL CONTROL: ACTION CONTROLLER BUTTON
        JButton browseBtn = new JButton("📷 Browse System Image...");
        browseBtn.setBounds(180, 295, 190, 25);
        addPanel.add(browseBtn);

        JLabel lblFileName = new JLabel("No image selected");
        lblFileName.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFileName.setForeground(Color.LIGHT_GRAY);
        lblFileName.setBounds(380, 295, 180, 25);
        addPanel.add(lblFileName);

        // ⚡ CRITICAL CONTROL: ACTION CONTROLLER BUTTON
        JButton saveBtn = new JButton("Save Item to Database");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setBackground(new Color(230, 126, 34)); 
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setOpaque(true);
        saveBtn.setBorderPainted(false);
        saveBtn.setContentAreaFilled(true); 
        saveBtn.setBounds(180, 360, 380, 45);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addPanel.add(saveBtn);

        browseBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "png", "jpg", "jpeg"));
            int result = fileChooser.showOpenDialog(adminFrame);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedImageFile = fileChooser.getSelectedFile();
                lblFileName.setText(selectedImageFile.getName());
            }
        });

        // ----------------------------------------------------------------------------
        // VIEW PANEL: TAB 2 PANEL CONTAINER - DISCARD ITEMS MANAGEMENT VIEW
        // - Configures layout bounds, bounds alignment, and color themes.
        // - Houses grouped input text fields, labels, and event controllers.
        // ----------------------------------------------------------------------------
        JPanel removePanel = new JPanel(new BorderLayout(15, 15));
        removePanel.setBackground(new Color(44, 62, 80));
        removePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel removeHeader = new JLabel("CURRENT INVENTORY ITEMS", JLabel.LEFT);
        removeHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        removeHeader.setForeground(Color.WHITE);
        removePanel.add(removeHeader, BorderLayout.NORTH);

        String[] invColumns = {"Item ID", "Name", "Category", "Price (Birr)", "Size"};
        DefaultTableModel invModel = new DefaultTableModel(invColumns, 0);
        JTable invTable = new JTable(invModel);
        
        // TABLE SPACE PADDING SCALE CONFIGURATION
        invTable.setRowHeight(28);
        invTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        removePanel.add(new JScrollPane(invTable), BorderLayout.CENTER);

        // ⚡ CRITICAL CONTROL: ACTION CONTROLLER BUTTON
        JButton deleteBtn = new JButton("❌ Remove Selected Item");
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteBtn.setBackground(new Color(192, 57, 43)); 
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setOpaque(true);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setContentAreaFilled(true); 
        deleteBtn.setPreferredSize(new Dimension(600, 50));
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removePanel.add(deleteBtn, BorderLayout.SOUTH);

        // 📈 SYSTEM CONSOLE LOGIC: DYNAMIC LIVE SYNC WORKER
        // - Discards expired row data fragments from table memory caches.
        // - Pulls latest modified table arrays directly from SQL storage instances.
        Runnable reloadInventoryData = () -> {
            invModel.setRowCount(0);
            try (Connection conn = DatabaseConfig.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, category, price, size FROM menu_items")) {
                while(rs.next()) {
                    invModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("category"), rs.getDouble("price"), rs.getString("size")
                    });
                }
            } catch (Exception ex) {
                System.err.println("Inventory reading error: " + ex.getMessage());
            }
        };

        // ----------------------------------------------------------------------------
        // VIEW PANEL: TAB 3 PANEL CONTAINER - SYSTEM LEDGER DAILY LOG PANEL VIEW
        // - Configures layout bounds, bounds alignment, and color themes.
        // - Houses grouped input text fields, labels, and event controllers.
        // ----------------------------------------------------------------------------
        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setBackground(new Color(34, 49, 63));
        activityPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String liveDate = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now());
        JLabel activityHeader = new JLabel("LIVE SYSTEM CONSOLE ACTIVITY LOGS (" + liveDate + ")");
        activityHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        activityHeader.setForeground(new Color(46, 204, 113));
        activityPanel.add(activityHeader, BorderLayout.NORTH);

        String[] activityColumns = {"Sale ID", "Item Name", "Category", "Item Price", "Qty"};
        DefaultTableModel activityModel = new DefaultTableModel(activityColumns, 0);
        JTable activityTable = new JTable(activityModel);
        
        // TABLE SPACE PADDING SCALE CONFIGURATION
        activityTable.setRowHeight(28);
        activityTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        activityPanel.add(new JScrollPane(activityTable), BorderLayout.CENTER);

        JLabel lblRevenueSummary = new JLabel("Total Combined Register Revenue: 0.00 Birr", JLabel.RIGHT);
        lblRevenueSummary.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRevenueSummary.setForeground(Color.WHITE);
        activityPanel.add(lblRevenueSummary, BorderLayout.SOUTH);

        // 📈 SYSTEM CONSOLE LOGIC: DYNAMIC LIVE SYNC WORKER
        Runnable reloadLiveActivityLog = () -> {
            activityModel.setRowCount(0);
            double revenueCounter = 0;
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT sale_id, item_name, category, price, quantity FROM sales WHERE sale_date = ?")) {
                pstmt.setString(1, liveDate);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("sale_id");
                        String name = rs.getString("item_name");
                        String cat = rs.getString("category");
                        double price = rs.getDouble("price");
                        int qty = rs.getInt("quantity");

                        revenueCounter += (price * qty);
                        activityModel.addRow(new Object[]{id, name, cat, price, qty});
                    }
                }
                lblRevenueSummary.setText(String.format("Total Combined Register Revenue: %.2f Birr", revenueCounter));
            } catch (Exception ex) {
                System.err.println("Live activity pull failure: " + ex.getMessage());
            }
        };

        // DB LINK -------------------------------------------------------------------
        // SQL TRANSACTION ENGINE: INVENTORY DATA STREAM TRANSACTIONS INTERACTION
        // ---------------------------------------------------------------------------
        saveBtn.addActionListener(e -> {
            String name = txtName.getText().trim();
            String cat = comboCategory.getSelectedItem().toString();
            String priceStr = txtPrice.getText().trim();
            String size = txtSize.getText().trim();
            String desc = txtDesc.getText().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(adminFrame, "Please fill out Name and Price fields!");
                return;
            }

            String customImageName = name.toLowerCase().replace(" ", "") + ".png";

            if (selectedImageFile != null) {
                try {
                    File targetDirectory = new File("images");
                    if (!targetDirectory.exists()) {
                        targetDirectory.mkdir();
                    }
                    File targetFile = new File(targetDirectory, customImageName);
                    Files.copy(selectedImageFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception ex) {
                    System.err.println("Failed file transport allocation: " + ex.getMessage());
                }
            }

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO menu_items (name, category, price, description, size, image_name) VALUES (?, ?, ?, ?, ?, ?)")) {
                
                pstmt.setString(1, name);
                pstmt.setString(2, cat);
                pstmt.setDouble(3, Double.parseDouble(priceStr));
                pstmt.setString(4, desc);
                pstmt.setString(5, size);
                pstmt.setString(6, customImageName);

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(adminFrame, name + " added successfully with picture alignment!");
                
                txtName.setText("");
                txtPrice.setText("");
                txtDesc.setText("");
                lblFileName.setText("No image selected");
                selectedImageFile = null; 
                reloadInventoryData.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(adminFrame, "Database Write Error: " + ex.getMessage());
            }
        });

        // DB LINK -------------------------------------------------------------------
        // SQL TRANSACTION ENGINE: LIVE RECORD DROP SYSTEM COMMAND WORKER
        // ---------------------------------------------------------------------------
        deleteBtn.addActionListener(e -> {
            int selectedRow = invTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(adminFrame, "Please highlight an item from the list below to delete it.", "Select Item", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int itemId = (int) invModel.getValueAt(selectedRow, 0);
            String itemName = (String) invModel.getValueAt(selectedRow, 1);

            int confirmation = JOptionPane.showConfirmDialog(adminFrame, 
                "Are you absolutely sure you want to remove '" + itemName + "' from the system menu?", 
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

            if (confirmation == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConfig.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("DELETE FROM menu_items WHERE id = ?")) {
                    pstmt.setInt(1, itemId);
                    pstmt.executeUpdate();
                    
                    JOptionPane.showMessageDialog(adminFrame, "Item dropped from active registries successfully.");
                    reloadInventoryData.run(); 
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(adminFrame, "Error removing item: " + ex.getMessage());
                }
            }
        });

        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            if (index == 1) reloadInventoryData.run();
            if (index == 2) reloadLiveActivityLog.run();
        });

        tabbedPane.addTab(" Add Menu Items", addPanel);
        tabbedPane.addTab(" X Remove Menu Items", removePanel);
        tabbedPane.addTab(" Today's Activity Log", activityPanel);

        adminFrame.add(tabbedPane);
        adminFrame.setVisible(true);
    }

    public void createAndShowMainGUI() {
        JFrame mainFrame = new JFrame("Cafeteria Menu Management System - Sales Terminal");
        mainFrame.setSize(750, 550); 
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setLocationRelativeTo(null);

        // ----------------------------------------------------------------------------
        // VIEW PANEL: COMPONENT DISPLAY WRAPPER WITH CANVAS DRAW LOGIC
        // ----------------------------------------------------------------------------
        JPanel mainBackgroundContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon bgIcon = new ImageIcon("images/background.png");
                if (bgIcon.getIconWidth() > 0) {
                    g.drawImage(bgIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(34, 34, 34));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainFrame.add(mainBackgroundContainer, BorderLayout.CENTER);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false); 
        titlePanel.setPreferredSize(new Dimension(750, 110));
        titlePanel.setLayout(new GridBagLayout());
        
        JPanel textContainer = new JPanel();
        textContainer.setLayout(new BoxLayout(textContainer, BoxLayout.Y_AXIS));
        textContainer.setOpaque(false); 

        JLabel titleLabel = new JLabel("WELCOME");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36)); 
        titleLabel.setForeground(new Color(243, 156, 18)); 
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("SALES TERMINAL DASHBOARD");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16)); 
        subLabel.setForeground(Color.WHITE); 
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        textContainer.add(titleLabel);
        textContainer.add(Box.createVerticalStrut(10));
        textContainer.add(subLabel);
        titlePanel.add(textContainer);
        mainBackgroundContainer.add(titlePanel, BorderLayout.NORTH);

        JPanel mainWrapper = new JPanel(new GridBagLayout());
        mainWrapper.setOpaque(false); 

        JPanel buttonContainer = new JPanel(new GridLayout(4, 1, 0, 15)); 
        buttonContainer.setOpaque(false); 
        buttonContainer.setPreferredSize(new Dimension(420, 320)); 

        JButton foodBtn = createCategoryButton("FOOD MENU", new Color(230, 126, 34));     
        JButton drinksBtn = createCategoryButton("DRINKS MENU", new Color(52, 152, 219));  
        JButton dessertBtn = createCategoryButton("DESSERT MENU", new Color(155, 89, 182)); 
        JButton soldTodayBtn = createCategoryButton("    Sold today    ", new Color(46, 204, 113)); 

        foodBtn.addActionListener(e -> new CategoryMenuWindow("Food", mainFrame, orderManager));
        drinksBtn.addActionListener(e -> new CategoryMenuWindow("Drinks", mainFrame, orderManager));
        dessertBtn.addActionListener(e -> new CategoryMenuWindow("Dessert", mainFrame, orderManager));
        soldTodayBtn.addActionListener(e -> showSoldTodayWindow(mainFrame));

        buttonContainer.add(foodBtn);
        buttonContainer.add(drinksBtn);
        buttonContainer.add(dessertBtn);
        buttonContainer.add(soldTodayBtn);

        mainWrapper.add(buttonContainer);
        mainBackgroundContainer.add(mainWrapper, BorderLayout.CENTER);

        mainFrame.setVisible(true);
    }

    private void showSoldTodayWindow(JFrame parent) {
        JFrame salesLogFrame = new JFrame("Sales Ledger Logs - Sold Today");
        salesLogFrame.setSize(600, 400);
        salesLogFrame.setLocationRelativeTo(parent);

        String computerTodayDate = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(LocalDateTime.now());

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel dateLabel = new JLabel("OPERATIONAL DATE (SYSTEM CLOCK): " + computerTodayDate);
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dateLabel.setForeground(new Color(243, 156, 18));
        panel.add(dateLabel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Item Name", "Category", "Price (Birr)", "Qty"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        
        // TABLE SPACE PADDING SCALE CONFIGURATION
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        double totalRevenue = 0;

        // DB LINK -------------------------------------------------------------------
        // SQL TRANSACTION ENGINE: REVENUE ARCHIVE QUERY FETCH
        // ---------------------------------------------------------------------------
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT sale_id, item_name, category, price, quantity FROM sales WHERE sale_date = ?")) {
            
            pstmt.setString(1, computerTodayDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("sale_id");
                    String itemName = rs.getString("item_name");
                    String category = rs.getString("category");
                    double price = rs.getDouble("price");
                    int qty = rs.getInt("quantity");

                    totalRevenue += (price * qty);
                    tableModel.addRow(new Object[]{id, itemName, category, price, qty});
                }
            }
        } catch (Exception ex) {
            System.err.println("Database Sales Pull Failure: " + ex.getMessage());
        }

        JLabel summaryLabel = new JLabel("Total Revenue Gathered Today: " + String.format("%.2f", totalRevenue) + " Birr", JLabel.RIGHT);
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summaryLabel.setForeground(Color.WHITE);
        panel.add(summaryLabel, BorderLayout.SOUTH);

        salesLogFrame.add(panel);
        salesLogFrame.setVisible(true);
    }

    private JButton createCategoryButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        
        // ⚡ CRITICAL CONTROL: ACTION CONTROLLER BUTTON THEME STABILITY REPAIR
        btn.setOpaque(true);
        btn.setContentAreaFilled(true); 
        btn.setBorderPainted(false);     
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}