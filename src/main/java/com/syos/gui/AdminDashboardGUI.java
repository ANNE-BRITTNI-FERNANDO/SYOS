package com.syos.gui;

import com.syos.client.ServerConnection;
import com.syos.gui.panels.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * Admin Dashboard with full system access.
 * Provides tabbed interface for POS, User Management, Product Management,
 * Inventory Management, and Reports.
 */
public class AdminDashboardGUI extends JFrame {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTabbedPane tabbedPane;
    private POSPanel posPanel;
    private UserManagementPanel userManagementPanel;
    private ProductManagementPanel productManagementPanel;
    private InventoryManagementPanel inventoryManagementPanel;
    private ReportsPanel reportsPanel;
    
    public AdminDashboardGUI(ServerConnection serverConnection, String username) {
        super("SYOS Admin Dashboard - " + username);
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
        
        logger.info("Admin Dashboard launched for user: {}", username);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 850);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed pane for different sections
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Create panels for each tab
        posPanel = new POSPanel(serverConnection, username);
        userManagementPanel = new UserManagementPanel(serverConnection, username);
        productManagementPanel = new ProductManagementPanel(serverConnection, username);
        inventoryManagementPanel = new InventoryManagementPanel(serverConnection, username);
        reportsPanel = new ReportsPanel(serverConnection, username);
        
        // Add tabs
        tabbedPane.addTab("POS Terminal", new ImageIcon(), posPanel, "Point of Sale Terminal");
        tabbedPane.addTab("User Management", new ImageIcon(), userManagementPanel, "Manage Users, Employees, and Customers");
        tabbedPane.addTab("Product Management", new ImageIcon(), productManagementPanel, "Manage Products and Categories");
        tabbedPane.addTab("Inventory Management", new ImageIcon(), inventoryManagementPanel, "Manage Stock and Inventory");
        tabbedPane.addTab("Reports", new ImageIcon(), reportsPanel, "View System Reports");
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Title
        JLabel titleLabel = new JLabel("SYOS ADMIN DASHBOARD");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        // User info
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(63, 81, 181));
        
        JLabel userLabel = new JLabel("Admin: " + username);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.addActionListener(e -> handleLogout());
        
        userPanel.add(userLabel);
        userPanel.add(Box.createHorizontalStrut(20));
        userPanel.add(logoutButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            logger.info("Admin {} logging out", username);
            this.dispose();
            // Relaunch login screen
            SwingUtilities.invokeLater(() -> new SyosClientLauncher("localhost", 8889));
        }
    }
}
