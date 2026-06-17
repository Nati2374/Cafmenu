package com.mycompany.cafmenu;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReceiptWindow {
    private JDialog dialog;
    private OrderManager orderManager;
    private Runnable parentRefreshCallback;

    public ReceiptWindow(Window parentWindow, OrderManager orderManager, Runnable parentRefreshCallback) {
        this.orderManager = orderManager;
        this.parentRefreshCallback = parentRefreshCallback;

        dialog = new JDialog(parentWindow, "Current Order Tray / Checkout Receipt", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(450, 650); 
        dialog.setLocationRelativeTo(parentWindow);
        dialog.setLayout(new BorderLayout());

        // --- HEADER SECTION ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        
        JLabel titleLabel = new JLabel("ORDER RECEIPT SUMMARY");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // --- FETCH LIVE DATE & TIME FROM DEVICE ---
        LocalDateTime currentDeviceTime = LocalDateTime.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTimestamp = currentDeviceTime.format(timeFormatter);

        // --- MAIN CONTENT PANEL WITH CUSTOM BACKGROUND IMAGE ---
        JPanel mainContentBody = new JPanel(new BorderLayout()) {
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
        mainContentBody.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- TEXT RECEIPT GENERATION ENGINE ---
        JTextArea receiptText = new JTextArea();
        receiptText.setFont(new Font("Monospaced", Font.PLAIN, 14)); 
        receiptText.setEditable(false);
        receiptText.setOpaque(false); 

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("            CAFETERIA RECEIPT            \n");
        sb.append("=========================================\n");
        sb.append(" Issued: ").append(formattedTimestamp).append("\n"); 
        sb.append("=========================================\n\n");
        sb.append(String.format("%-23s %-8s %-9s\n", "Item Name", "Size", "Price"));
        sb.append("-----------------------------------------\n");

        double subtotal = 0.0;
        // ⚡ FIXED: target correct OrderManager object method naming convention loops
        if (orderManager.getCurrentTrayItems() != null) {
            for (MenuItem item : orderManager.getCurrentTrayItems()) {
                sb.append(String.format("%-23s %-8s %-9.2f\n", 
                    item.getName(), 
                    item.getSize(), 
                    item.getPrice()));
                subtotal += item.getPrice();
            }
        }

        double vatRate = 0.15; 
        double taxAmount = subtotal * vatRate;
        double grandTotal = subtotal + taxAmount;

        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-31s %-9.2f\n", "Subtotal (Birr):", subtotal));
        sb.append(String.format("%-31s %-9.2f\n", "VAT (15%):", taxAmount));
        sb.append("=========================================\n");
        sb.append(String.format("%-31s %-9.2f\n", "Grand Total (Birr):", grandTotal));
        sb.append("=========================================\n\n");
        sb.append("        Thank you for your visit!        \n");

        receiptText.setText(sb.toString());

        JPanel frostedSheetPanel = new JPanel(new BorderLayout());
        frostedSheetPanel.setBackground(new Color(255, 255, 255, 245));
        frostedSheetPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frostedSheetPanel.add(receiptText, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(frostedSheetPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        mainContentBody.add(scrollPane, BorderLayout.CENTER);

        // --- FOOTER ACTION BUTTONS PANEL ---
        JPanel footerPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        footerPanel.setPreferredSize(new Dimension(420, 57));

        JButton clearBtn = new JButton("Clear Tray");
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clearBtn.setBackground(new Color(192, 57, 43)); 
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setOpaque(true);
        clearBtn.setBorderPainted(false);
        clearBtn.setContentAreaFilled(true); 
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton checkoutBtn = new JButton("Confirm & Print Sale");
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        checkoutBtn.setBackground(new Color(46, 204, 113)); 
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setOpaque(true);
        checkoutBtn.setBorderPainted(false);
        checkoutBtn.setContentAreaFilled(true); 
        checkoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        footerPanel.add(clearBtn);
        footerPanel.add(checkoutBtn);
        mainContentBody.add(footerPanel, BorderLayout.SOUTH);
        
        dialog.add(mainContentBody, BorderLayout.CENTER);

        // --- WIRE UP EVENT HANDLERS ---
        clearBtn.addActionListener(e -> {
            // ⚡ FIXED: updated clear call mapping definition tracking
            orderManager.clearTray();
            if (parentRefreshCallback != null) parentRefreshCallback.run();
            dialog.dispose();
            JOptionPane.showMessageDialog(dialog.getParent(), "Tray cleared successfully.");
        });

        checkoutBtn.addActionListener(e -> {
            // ⚡ FIXED: checked method collection lookup paths
            if (orderManager.getCurrentTrayItems() == null || orderManager.getCurrentTrayItems().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Your tray is completely empty!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO sales (item_name, category, price, quantity) VALUES (?, ?, ?, ?)")) {
                
                for (MenuItem item : orderManager.getCurrentTrayItems()) {
                    pstmt.setString(1, item.getName());
                    
                    String nameLower = item.getName().toLowerCase();
                    String inferredCategory = "Food"; 
                    
                    if (nameLower.contains("coffee") || nameLower.contains("juice") || nameLower.contains("macchiato") || nameLower.contains("tea") || nameLower.contains("soda")) {
                        inferredCategory = "Drinks";
                    } else if (nameLower.contains("cake") || nameLower.contains("pastry") || nameLower.contains("donut") || nameLower.contains("dessert")) {
                        inferredCategory = "Dessert";
                    }
                    
                    pstmt.setString(2, inferredCategory);
                    pstmt.setDouble(3, item.getPrice());
                    pstmt.setInt(4, 1); 
                    
                    pstmt.executeUpdate(); 
                }

                JOptionPane.showMessageDialog(dialog, "Order Successfully Processed!\nTransaction saved to Database Records.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // ⚡ FIXED: reset inventory list variables accurately
                orderManager.clearTray();
                if (parentRefreshCallback != null) parentRefreshCallback.run();
                dialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Database Transaction Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        dialog.setVisible(true);
    }
}