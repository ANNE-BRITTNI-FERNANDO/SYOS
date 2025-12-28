package com.syos.gui;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import com.syos.util.ApplicationLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

/**
 * Swing GUI for SYOS POS Terminal.
 * Pure Java Swing implementation (no GUI builders).
 * 
 * Clean Architecture: Interface Adapters / Frameworks layer
 * - User interface for POS operations
 * - Adapts user actions to server requests
 * 
 * Features:
 * - Login/logout
 * - Item search and selection
 * - Shopping cart management
 * - Bill creation and payment
 * - Real-time updates
 */
public class POSTerminalGUI extends JFrame {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    // Connection
    private final ServerConnection serverConnection;
    private String currentUser;
    private String sessionToken;
    
    // UI Components - Login Panel
    private JPanel loginPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    
    // UI Components - Main Panel
    private JPanel mainPanel;
    private JTextField itemCodeField;
    private JSpinner quantitySpinner;
    private JButton addItemButton;
    private JButton searchButton;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JButton checkoutButton;
    private JButton clearCartButton;
    private JButton logoutButton;
    
    // Shopping cart data
    private List<CartItem> cartItems;
    private BigDecimal currentBillId;
    
    public POSTerminalGUI(String serverHost, int serverPort) {
        this.serverConnection = new ServerConnection(serverHost, serverPort);
        this.cartItems = new ArrayList<>();
        
        initializeUI();
        setupEventHandlers();
    }
    
    /**
     * Initialize the UI components.
     */
    private void initializeUI() {
        setTitle("SYOS POS Terminal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Create panels
        createLoginPanel();
        createMainPanel();
        
        // Show login panel first
        setContentPane(loginPanel);
        
        // Window close handler
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });
    }
    
    /**
     * Create the login panel.
     */
    private void createLoginPanel() {
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(240, 240, 240));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel titleLabel = new JLabel("SYOS POS Terminal");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(titleLabel, gbc);
        
        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(new JLabel("Username:"), gbc);
        
        usernameField = new JTextField(20);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        loginPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(new JLabel("Password:"), gbc);
        
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        loginPanel.add(passwordField, gbc);
        
        // Login button
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(loginButton, gbc);
        
        // Status label
        JLabel statusLabel = new JLabel("Please login to continue");
        statusLabel.setForeground(Color.GRAY);
        gbc.gridy = 4;
        loginPanel.add(statusLabel, gbc);
    }
    
    /**
     * Create the main POS panel.
     */
    private void createMainPanel() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel - Item entry
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Cart table
        JPanel centerPanel = createCenterPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel - Totals and actions
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create the top panel with item entry fields.
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Add Item"));
        
        panel.add(new JLabel("Item Code:"));
        
        itemCodeField = new JTextField(15);
        panel.add(itemCodeField);
        
        searchButton = new JButton("Search");
        panel.add(searchButton);
        
        panel.add(Box.createHorizontalStrut(20));
        
        panel.add(new JLabel("Quantity:"));
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 1000, 1);
        quantitySpinner = new JSpinner(spinnerModel);
        quantitySpinner.setPreferredSize(new Dimension(80, 25));
        panel.add(quantitySpinner);
        
        addItemButton = new JButton("Add to Cart");
        addItemButton.setBackground(new Color(34, 139, 34));
        addItemButton.setForeground(Color.WHITE);
        addItemButton.setFocusPainted(false);
        panel.add(addItemButton);
        
        logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(220, 53, 69));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        panel.add(logoutButton);
        
        return panel;
    }
    
    /**
     * Create the center panel with cart table.
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        
        // Table model
        String[] columnNames = {"Item Code", "Name", "Quantity", "Price", "Subtotal"};
        cartTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(25);
        cartTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Column widths
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Remove button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton removeButton = new JButton("Remove Selected");
        removeButton.addActionListener(e -> handleRemoveItem());
        buttonPanel.add(removeButton);
        
        clearCartButton = new JButton("Clear Cart");
        clearCartButton.setBackground(new Color(255, 193, 7));
        clearCartButton.setFocusPainted(false);
        buttonPanel.add(clearCartButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Create the bottom panel with totals and checkout.
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Totals panel
        JPanel totalsPanel = new JPanel(new GridLayout(3, 2, 10, 5));
        totalsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        Font labelFont = new Font("Arial", Font.BOLD, 14);
        Font valueFont = new Font("Arial", Font.PLAIN, 14);
        
        JLabel subtotalTitleLabel = new JLabel("Subtotal:");
        subtotalTitleLabel.setFont(labelFont);
        subtotalLabel = new JLabel("Rs. 0.00");
        subtotalLabel.setFont(valueFont);
        subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalsPanel.add(subtotalTitleLabel);
        totalsPanel.add(subtotalLabel);
        
        JLabel taxTitleLabel = new JLabel("Tax:");
        taxTitleLabel.setFont(labelFont);
        taxLabel = new JLabel("Rs. 0.00");
        taxLabel.setFont(valueFont);
        taxLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalsPanel.add(taxTitleLabel);
        totalsPanel.add(taxLabel);
        
        JLabel totalTitleLabel = new JLabel("Total:");
        totalTitleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel = new JLabel("Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalsPanel.add(totalTitleLabel);
        totalsPanel.add(totalLabel);
        
        panel.add(totalsPanel, BorderLayout.EAST);
        
        // Checkout button
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        checkoutButton = new JButton("Checkout");
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        checkoutButton.setPreferredSize(new Dimension(200, 50));
        checkoutButton.setBackground(new Color(0, 120, 215));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setFocusPainted(false);
        actionPanel.add(checkoutButton);
        
        panel.add(actionPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    /**
     * Setup event handlers for UI components.
     */
    private void setupEventHandlers() {
        // Login button
        loginButton.addActionListener(e -> handleLogin());
        
        // Login on Enter key
        passwordField.addActionListener(e -> handleLogin());
        
        // Add item button
        addItemButton.addActionListener(e -> handleAddItem());
        
        // Add item on Enter key
        itemCodeField.addActionListener(e -> handleAddItem());
        
        // Search button
        searchButton.addActionListener(e -> handleSearchItem());
        
        // Clear cart button
        clearCartButton.addActionListener(e -> handleClearCart());
        
        // Checkout button
        checkoutButton.addActionListener(e -> handleCheckout());
        
        // Logout button
        logoutButton.addActionListener(e -> handleLogout());
    }
    
    /**
     * Handle login action.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter username and password",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Connect to server
        if (!serverConnection.connect()) {
            JOptionPane.showMessageDialog(this,
                    "Failed to connect to server.\nPlease ensure the server is running.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Send login request
        Request loginRequest = new Request(RequestType.LOGIN, "authenticate");
        loginRequest.addParameter("username", username);
        loginRequest.addParameter("password", password);
        
        Response response = serverConnection.sendRequest(loginRequest);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            sessionToken = (String) response.getData("sessionToken");
            currentUser = username;
            serverConnection.setSessionToken(sessionToken);
            
            logger.info("User {} logged in successfully", username);
            
            // Switch to main panel
            setContentPane(mainPanel);
            validate();
            repaint();
            itemCodeField.requestFocus();
            
            // Initialize new bill
            createNewBill();
            
        } else {
            JOptionPane.showMessageDialog(this,
                    response.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Create a new bill for the current session.
     */
    private void createNewBill() {
        Request request = new Request(RequestType.CREATE_BILL, "create");
        request.addParameter("billType", "STORE");  // POS terminal creates STORE bills
        request.addParameter("processedByUsername", currentUser);
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            Integer billIdInt = (Integer) response.getData("billId");
            currentBillId = new BigDecimal(billIdInt);
            logger.info("New bill created: {}", currentBillId);
        } else {
            logger.error("Failed to create bill: {}", response.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Failed to create bill: " + response.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Handle add item to cart action.
     */
    private void handleAddItem() {
        String itemCode = itemCodeField.getText().trim();
        int quantity = (Integer) quantitySpinner.getValue();
        
        if (itemCode.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an item code",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get item details from server
        Request request = new Request(RequestType.GET_ITEM, "getByCode");
        request.addParameter("itemCode", itemCode);
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            Map<String, Object> itemData = (Map<String, Object>) response.getData("item");
            
            String name = (String) itemData.get("name");
            BigDecimal price = (BigDecimal) itemData.get("sellingPrice");
            
            // Check if item already in cart
            boolean found = false;
            for (CartItem item : cartItems) {
                if (item.itemCode.equals(itemCode)) {
                    item.quantity += quantity;
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                cartItems.add(new CartItem(itemCode, name, quantity, price));
            }
            
            updateCartTable();
            updateTotals();
            
            // Clear fields
            itemCodeField.setText("");
            quantitySpinner.setValue(1);
            itemCodeField.requestFocus();
            
        } else {
            JOptionPane.showMessageDialog(this,
                    response.getMessage(),
                    "Item Not Found",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Handle search item action.
     */
    private void handleSearchItem() {
        String searchTerm = JOptionPane.showInputDialog(this,
                "Enter item name to search:",
                "Search Item",
                JOptionPane.QUESTION_MESSAGE);
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return;
        }
        
        // Send search request
        Request request = new Request(RequestType.SEARCH_ITEMS, "searchByName");
        request.addParameter("name", searchTerm.trim());
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            List<Map<String, Object>> items = (List<Map<String, Object>>) response.getData("items");
            
            if (items.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No items found",
                        "Search Results",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Show selection dialog
                showItemSelectionDialog(items);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    response.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Show dialog for selecting items from search results.
     */
    private void showItemSelectionDialog(List<Map<String, Object>> items) {
        String[] columnNames = {"Code", "Name", "Price", "Stock"};
        Object[][] data = new Object[items.size()][4];
        
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> item = items.get(i);
            data[i][0] = item.get("itemCode");
            data[i][1] = item.get("name");
            data[i][2] = String.format("Rs. %.2f", item.get("sellingPrice"));
            data[i][3] = item.get("stockQuantity");
        }
        
        JTable table = new JTable(data, columnNames);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        
        int result = JOptionPane.showConfirmDialog(this,
                scrollPane,
                "Search Results - Select an item",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String itemCode = (String) data[selectedRow][0];
                itemCodeField.setText(itemCode);
                itemCodeField.requestFocus();
            }
        }
    }
    
    /**
     * Handle remove item from cart.
     */
    private void handleRemoveItem() {
        int selectedRow = cartTable.getSelectedRow();
        
        if (selectedRow >= 0) {
            cartItems.remove(selectedRow);
            updateCartTable();
            updateTotals();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select an item to remove",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
    
    /**
     * Handle clear cart action.
     */
    private void handleClearCart() {
        if (cartItems.isEmpty()) {
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear the cart?",
                "Clear Cart",
                JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            cartItems.clear();
            updateCartTable();
            updateTotals();
        }
    }
    
    /**
     * Handle checkout action.
     */
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Cart is empty",
                    "Checkout Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Calculate totals
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        
        // For now, no tax
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal total = subtotal.add(tax);
        
        // Show payment dialog
        String[] paymentMethods = {"CASH", "CARD", "MOBILE"};
        String method = (String) JOptionPane.showInputDialog(this,
                String.format("Total Amount: Rs. %.2f\nSelect payment method:", total),
                "Payment",
                JOptionPane.QUESTION_MESSAGE,
                null,
                paymentMethods,
                paymentMethods[0]);
        
        if (method == null) {
            return; // User cancelled
        }
        
        // Add items to bill
        for (CartItem item : cartItems) {
            Request addItemRequest = new Request(RequestType.ADD_ITEM_TO_BILL, "addItem");
            addItemRequest.addParameter("billId", currentBillId);
            addItemRequest.addParameter("itemCode", item.itemCode);
            addItemRequest.addParameter("quantity", item.quantity);
            addItemRequest.addParameter("price", item.price);
            
            Response response = serverConnection.sendRequest(addItemRequest);
            
            if (response.getStatus() != ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(this,
                        "Error adding item: " + response.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        // Finalize bill
        Request finalizeRequest = new Request(RequestType.FINALIZE_BILL, "finalize");
        finalizeRequest.addParameter("billId", currentBillId);
        
        Response finalizeResponse = serverConnection.sendRequest(finalizeRequest);
        
        if (finalizeResponse.getStatus() != ResponseStatus.SUCCESS) {
            JOptionPane.showMessageDialog(this,
                    "Error finalizing bill: " + finalizeResponse.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Process payment
        Request paymentRequest = new Request(RequestType.PROCESS_PAYMENT, "process");
        paymentRequest.addParameter("billId", currentBillId);
        paymentRequest.addParameter("amount", total);
        paymentRequest.addParameter("paymentMethod", method);
        
        Response paymentResponse = serverConnection.sendRequest(paymentRequest);
        
        if (paymentResponse.getStatus() == ResponseStatus.SUCCESS) {
            String serialNo = (String) finalizeResponse.getData("serialNo");
            
            JOptionPane.showMessageDialog(this,
                    String.format("Payment successful!\nBill No: %s\nTotal: Rs. %.2f",
                            serialNo, total),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Clear cart and create new bill
            cartItems.clear();
            updateCartTable();
            updateTotals();
            createNewBill();
            
        } else {
            JOptionPane.showMessageDialog(this,
                    "Payment failed: " + paymentResponse.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Handle logout action.
     */
    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            // Send logout request
            Request logoutRequest = new Request(RequestType.LOGOUT, "logout");
            serverConnection.sendRequest(logoutRequest);
            
            // Disconnect
            serverConnection.disconnect();
            
            // Clear data
            currentUser = null;
            sessionToken = null;
            cartItems.clear();
            currentBillId = null;
            
            // Reset fields
            usernameField.setText("");
            passwordField.setText("");
            updateCartTable();
            updateTotals();
            
            // Switch to login panel
            setContentPane(loginPanel);
            validate();
            repaint();
            usernameField.requestFocus();
        }
    }
    
    /**
     * Handle window closing.
     */
    private void handleWindowClose() {
        if (serverConnection.isConnected()) {
            serverConnection.disconnect();
        }
    }
    
    /**
     * Update the cart table with current items.
     */
    private void updateCartTable() {
        cartTableModel.setRowCount(0);
        
        for (CartItem item : cartItems) {
            Object[] row = {
                item.itemCode,
                item.name,
                item.quantity,
                String.format("Rs. %.2f", item.price),
                String.format("Rs. %.2f", item.getSubtotal())
            };
            cartTableModel.addRow(row);
        }
    }
    
    /**
     * Update the totals labels.
     */
    private void updateTotals() {
        BigDecimal subtotal = BigDecimal.ZERO;
        
        for (CartItem item : cartItems) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        
        BigDecimal tax = BigDecimal.ZERO; // No tax for now
        BigDecimal total = subtotal.add(tax);
        
        subtotalLabel.setText(String.format("Rs. %.2f", subtotal));
        taxLabel.setText(String.format("Rs. %.2f", tax));
        totalLabel.setText(String.format("Rs. %.2f", total));
    }
    
    /**
     * Inner class to represent cart items.
     */
    private static class CartItem {
        String itemCode;
        String name;
        int quantity;
        BigDecimal price;
        
        CartItem(String itemCode, String name, int quantity, BigDecimal price) {
            this.itemCode = itemCode;
            this.name = name;
            this.quantity = quantity;
            this.price = price;
        }
        
        BigDecimal getSubtotal() {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    /**
     * Main method to launch the GUI.
     */
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.error("Failed to set look and feel", e);
        }
        
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            String serverHost = "localhost";
            int serverPort = 8888;
            
            // Check command line arguments
            if (args.length >= 1) {
                serverHost = args[0];
            }
            if (args.length >= 2) {
                try {
                    serverPort = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    logger.error("Invalid port number, using default: 8888");
                }
            }
            
            POSTerminalGUI gui = new POSTerminalGUI(serverHost, serverPort);
            gui.setVisible(true);
            
            logger.info("POS Terminal GUI started");
        });
    }
}
