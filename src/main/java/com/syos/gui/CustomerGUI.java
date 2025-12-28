package com.syos.gui;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Customer GUI - Online shopping interface.
 * Allows customers to browse products, manage cart, and view profile.
 */
public class CustomerGUI extends JFrame {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTabbedPane tabbedPane;
    private JTable productsTable, cartTable;
    private DefaultTableModel productsTableModel, cartTableModel;
    private JTextField searchField;
    private JLabel totalLabel;
    private JTextArea profileArea;
    
    private List<CartItem> cartItems;
    
    public CustomerGUI(ServerConnection serverConnection, String username) {
        super("SYOS Online Store - " + username);
        this.serverConnection = serverConnection;
        this.username = username;
        this.cartItems = new ArrayList<>();
        
        initializeUI();
        loadProducts();
        loadProfile();
        
        logger.info("Customer GUI launched for user: {}", username);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Products tab
        JPanel productsPanel = createProductsPanel();
        tabbedPane.addTab("Browse Products", productsPanel);
        
        // Cart tab
        JPanel cartPanel = createCartPanel();
        tabbedPane.addTab("My Cart", cartPanel);
        
        // Profile tab
        JPanel profilePanel = createProfilePanel();
        tabbedPane.addTab("My Profile", profilePanel);
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 150, 243));
        headerPanel.setPreferredSize(new Dimension(0, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("SYOS ONLINE STORE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(33, 150, 243));
        
        JLabel userLabel = new JLabel("Welcome, " + username);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.addActionListener(e -> handleLogout());
        
        userPanel.add(userLabel);
        userPanel.add(Box.createHorizontalStrut(15));
        userPanel.add(logoutButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search Products:"));
        searchField = new JTextField(30);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> loadProducts());
        searchPanel.add(searchButton);
        
        // Products table
        String[] columns = {"Item Code", "Product Name", "Category", "Price", "In Stock"};
        productsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productsTable = new JTable(productsTableModel);
        JScrollPane scrollPane = new JScrollPane(productsTable);
        
        // Add to cart button
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addToCartButton = new JButton("Add Selected to Cart");
        addToCartButton.setBackground(new Color(76, 175, 80));
        addToCartButton.setForeground(Color.WHITE);
        addToCartButton.addActionListener(e -> handleAddToCart());
        actionsPanel.add(addToCartButton);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Cart table
        String[] columns = {"Item Code", "Product Name", "Price", "Quantity", "Total"};
        cartTableModel = new DefaultTableModel(columns, 0);
        cartTable = new JTable(cartTableModel);
        JScrollPane scrollPane = new JScrollPane(cartTable);
        
        // Bottom panel - actions and total
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton updateButton = new JButton("Update Quantity");
        updateButton.addActionListener(e -> handleUpdateQuantity());
        actionsPanel.add(updateButton);
        
        JButton removeButton = new JButton("Remove Selected");
        removeButton.setBackground(new Color(244, 67, 54));
        removeButton.setForeground(Color.WHITE);
        removeButton.addActionListener(e -> handleRemoveFromCart());
        actionsPanel.add(removeButton);
        
        JButton clearButton = new JButton("Clear Cart");
        clearButton.addActionListener(e -> handleClearCart());
        actionsPanel.add(clearButton);
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("Total: "));
        totalLabel = new JLabel("Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(new Color(0, 128, 0));
        totalPanel.add(totalLabel);
        
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutButton.setBackground(new Color(76, 175, 80));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.addActionListener(e -> handleCheckout());
        totalPanel.add(checkoutButton);
        
        bottomPanel.add(actionsPanel, BorderLayout.WEST);
        bottomPanel.add(totalPanel, BorderLayout.EAST);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        profileArea = new JTextArea(15, 50);
        profileArea.setEditable(false);
        profileArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(profileArea);
        
        JButton refreshButton = new JButton("Refresh Profile");
        refreshButton.addActionListener(e -> loadProfile());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadProducts() {
        Request request = new Request(RequestType.PRODUCT_MANAGEMENT, "listProducts");
        String search = searchField.getText().trim();
        if (!search.isEmpty()) {
            request.addParameter("search", search);
        }
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            productsTableModel.setRowCount(0);
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> products = (List<Map<String, Object>>) response.getData("products");
            
            if (products != null) {
                for (Map<String, Object> product : products) {
                    Integer stock = (Integer) product.get("stock");
                    productsTableModel.addRow(new Object[]{
                            product.get("itemCode"),
                            product.get("itemName"),
                            product.get("category"),
                            "Rs. " + product.get("sellPrice"),
                            stock > 0 ? "Yes" : "Out of Stock"
                    });
                }
            }
        }
    }
    
    private void loadProfile() {
        Request request = new Request(RequestType.CUSTOMER_MANAGEMENT, "getProfile");
        request.addParameter("username", username);
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            StringBuilder sb = new StringBuilder();
            sb.append("========== CUSTOMER PROFILE ==========\n\n");
            sb.append("Username: ").append(response.getData("username")).append("\n");
            sb.append("Name: ").append(response.getData("name")).append("\n");
            sb.append("Email: ").append(response.getData("email")).append("\n");
            sb.append("Phone: ").append(response.getData("phone")).append("\n");
            sb.append("\n========================================\n");
            
            profileArea.setText(sb.toString());
        }
    }
    
    private void handleAddToCart() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String itemCode = (String) productsTableModel.getValueAt(selectedRow, 0);
        String itemName = (String) productsTableModel.getValueAt(selectedRow, 1);
        String priceStr = (String) productsTableModel.getValueAt(selectedRow, 3);
        BigDecimal price = new BigDecimal(priceStr.replace("Rs. ", ""));
        
        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
        if (qtyStr != null) {
            try {
                int quantity = Integer.parseInt(qtyStr);
                cartItems.add(new CartItem(itemCode, itemName, price, quantity));
                refreshCart();
                JOptionPane.showMessageDialog(this, "Item added to cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleUpdateQuantity() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        String qtyStr = JOptionPane.showInputDialog(this, "Enter new quantity:", 
                cartTableModel.getValueAt(selectedRow, 3));
        if (qtyStr != null) {
            try {
                int newQty = Integer.parseInt(qtyStr);
                cartItems.get(selectedRow).quantity = newQty;
                refreshCart();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleRemoveFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow >= 0) {
            cartItems.remove(selectedRow);
            refreshCart();
        }
    }
    
    private void handleClearCart() {
        cartItems.clear();
        refreshCart();
    }
    
    private void refreshCart() {
        cartTableModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        
        for (CartItem item : cartItems) {
            BigDecimal itemTotal = item.price.multiply(new BigDecimal(item.quantity));
            total = total.add(itemTotal);
            cartTableModel.addRow(new Object[]{
                    item.itemCode,
                    item.itemName,
                    "Rs. " + item.price,
                    item.quantity,
                    "Rs. " + itemTotal
            });
        }
        
        totalLabel.setText("Rs. " + total);
    }
    
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create online bill and process payment
        JOptionPane.showMessageDialog(this, "Online checkout will be implemented here", 
                "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            SwingUtilities.invokeLater(() -> new SyosClientLauncher("localhost", 8889));
        }
    }
    
    private static class CartItem {
        String itemCode;
        String itemName;
        BigDecimal price;
        int quantity;
        
        CartItem(String itemCode, String itemName, BigDecimal price, int quantity) {
            this.itemCode = itemCode;
            this.itemName = itemName;
            this.price = price;
            this.quantity = quantity;
        }
    }
}
