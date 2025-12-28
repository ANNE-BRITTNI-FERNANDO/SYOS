package com.syos.gui.panels;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * POS Terminal Panel for processing sales transactions.
 * Used by both Admin and Cashier roles.
 */
public class POSPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTextField itemCodeField;
    private JSpinner quantitySpinner;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel subtotalLabel, discountLabel, totalLabel;
    private JButton addItemButton, checkoutButton, clearCartButton;
    private JTextArea customerInfoArea;
    private JTextField discountInputField;
    private JComboBox<String> discountTypeCombo;
    private BigDecimal appliedDiscountAmount = BigDecimal.ZERO;
    private boolean isUpdatingTable = false; // Prevent infinite loop in table listener
    
    private List<CartItem> cartItems;
    private BigDecimal currentBillId;
    
    public POSPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        this.cartItems = new ArrayList<>();
        this.currentBillId = null;
        
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Left panel - Item search and cart
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        
        // Item search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Item Code:"));
        itemCodeField = new JTextField(15);
        searchPanel.add(itemCodeField);
        searchPanel.add(new JLabel("Qty:"));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        quantitySpinner.setPreferredSize(new Dimension(60, 25));
        searchPanel.add(quantitySpinner);
        addItemButton = new JButton("Add to Cart");
        addItemButton.addActionListener(e -> handleAddItem());
        searchPanel.add(addItemButton);
        
        // Cart table
        String[] columns = {"Item Code", "Item Name", "Price", "Qty", "Discount", "Total"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4; // Qty and Discount columns are editable
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return Integer.class; // Qty as Integer
                return String.class;
            }
        };
        cartTable = new JTable(cartTableModel);
        
        // Add listener to handle quantity and discount changes
        cartTableModel.addTableModelListener(e -> {
            if (isUpdatingTable) return; // Prevent infinite recursion
            
            int col = e.getColumn();
            if (col == 3 || col == 4) { // Qty or Discount column changed
                int row = e.getFirstRow();
                if (row >= 0 && row < cartItems.size()) {
                    isUpdatingTable = true;
                    try {
                        if (col == 3) {
                            // Quantity changed
                            Object qtyObj = cartTableModel.getValueAt(row, 3);
                            int newQty = Integer.parseInt(qtyObj.toString());
                            if (newQty > 0) {
                                CartItem item = cartItems.get(row);
                                item.quantity = newQty;
                                BigDecimal itemTotal = item.price.multiply(new BigDecimal(newQty))
                                        .subtract(item.itemDiscount).setScale(2, RoundingMode.HALF_UP);
                                cartTableModel.setValueAt("Rs. " + itemTotal, row, 5);
                                updateTotals();
                            } else {
                                JOptionPane.showMessageDialog(POSPanel.this, 
                                    "Quantity must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE);
                                cartTableModel.setValueAt(1, row, 3);
                            }
                        } else if (col == 4) {
                            // Discount changed
                            Object discountObj = cartTableModel.getValueAt(row, 4);
                            String discountStr = discountObj.toString().replace("Rs. ", "").trim();
                            if (discountStr.isEmpty()) discountStr = "0";
                            BigDecimal discount = new BigDecimal(discountStr).setScale(2, RoundingMode.HALF_UP);
                            CartItem item = cartItems.get(row);
                            BigDecimal maxDiscount = item.price.multiply(new BigDecimal(item.quantity));
                            if (discount.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(maxDiscount) > 0) {
                                JOptionPane.showMessageDialog(POSPanel.this, 
                                    "Discount must be between 0 and " + maxDiscount, "Error", JOptionPane.ERROR_MESSAGE);
                                item.itemDiscount = BigDecimal.ZERO;
                                cartTableModel.setValueAt("Rs. 0.00", row, 4);
                                BigDecimal itemTotal = item.price.multiply(new BigDecimal(item.quantity))
                                        .setScale(2, RoundingMode.HALF_UP);
                                cartTableModel.setValueAt("Rs. " + itemTotal, row, 5);
                            } else {
                                item.itemDiscount = discount;
                                BigDecimal itemTotal = item.price.multiply(new BigDecimal(item.quantity))
                                        .subtract(discount).setScale(2, RoundingMode.HALF_UP);
                                cartTableModel.setValueAt("Rs. " + discount.setScale(2, RoundingMode.HALF_UP), row, 4);
                                cartTableModel.setValueAt("Rs. " + itemTotal, row, 5);
                            }
                            updateTotals();
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(POSPanel.this, 
                            "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
                        if (col == 3) {
                            cartTableModel.setValueAt(1, row, 3);
                        } else {
                            cartTableModel.setValueAt("Rs. 0.00", row, 4);
                        }
                    } finally {
                        isUpdatingTable = false;
                    }
                }
            }
        });
        
        JScrollPane cartScroll = new JScrollPane(cartTable);
        
        // Cart actions
        JPanel cartActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        clearCartButton = new JButton("Clear Cart");
        clearCartButton.addActionListener(e -> handleClearCart());
        cartActionsPanel.add(clearCartButton);
        
        leftPanel.add(searchPanel, BorderLayout.NORTH);
        leftPanel.add(cartScroll, BorderLayout.CENTER);
        leftPanel.add(cartActionsPanel, BorderLayout.SOUTH);
        
        // Right panel - Customer info and totals
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setPreferredSize(new Dimension(350, 0));
        
        // Customer info
        JPanel customerPanel = new JPanel(new BorderLayout());
        customerPanel.setBorder(BorderFactory.createTitledBorder("Customer Information (Optional)"));
        customerInfoArea = new JTextArea(3, 20);
        customerInfoArea.setText("Walk-in Customer");
        customerPanel.add(new JScrollPane(customerInfoArea), BorderLayout.CENTER);
        
        JButton searchCustomerBtn = new JButton("Search Customer");
        searchCustomerBtn.addActionListener(e -> handleSearchCustomer());
        customerPanel.add(searchCustomerBtn, BorderLayout.SOUTH);
        
        // Totals panel
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        totalsPanel.setBorder(BorderFactory.createTitledBorder("Bill Summary"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Subtotal row
        gbc.gridx = 0; gbc.gridy = 0;
        totalsPanel.add(new JLabel("Subtotal:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        subtotalLabel = new JLabel("Rs. 0.00");
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalsPanel.add(subtotalLabel, gbc);
        
        // Discount input row
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        totalsPanel.add(new JLabel("Apply Discount:"), gbc);
        
        gbc.gridx = 1;
        discountInputField = new JTextField(8);
        totalsPanel.add(discountInputField, gbc);
        
        gbc.gridx = 2;
        discountTypeCombo = new JComboBox<>(new String[]{"Rs.", "%"});
        discountTypeCombo.setPreferredSize(new Dimension(60, 25));
        totalsPanel.add(discountTypeCombo, gbc);
        
        // Apply discount button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton applyDiscountBtn = new JButton("Apply Discount");
        applyDiscountBtn.addActionListener(e -> handleApplyDiscount());
        totalsPanel.add(applyDiscountBtn, gbc);
        
        // Discount display row
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        totalsPanel.add(new JLabel("Discount:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        discountLabel = new JLabel("Rs. 0.00");
        discountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalsPanel.add(discountLabel, gbc);
        
        // Total row
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        totalsPanel.add(new JLabel("Total:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        totalLabel = new JLabel("Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(new Color(0, 128, 0));
        totalsPanel.add(totalLabel, gbc);
        
        // Checkout button
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        checkoutButton = new JButton("Checkout");
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutButton.setBackground(new Color(76, 175, 80));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.addActionListener(e -> handleCheckout());
        totalsPanel.add(checkoutButton, gbc);
        
        rightPanel.add(customerPanel, BorderLayout.NORTH);
        rightPanel.add(totalsPanel, BorderLayout.CENTER);
        
        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
        // Enter key handlers
        itemCodeField.addActionListener(e -> handleAddItem());
    }
    
    private void createNewBill() {
        Request request = new Request(RequestType.CREATE_BILL, "create");
        request.addParameter("billType", "STORE");
        request.addParameter("processedByUsername", username);
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            Integer billIdInt = (Integer) response.getData("billId");
            currentBillId = new BigDecimal(billIdInt);
            logger.info("New bill created: {}", currentBillId);
        } else {
            logger.error("Failed to create bill: {}", response.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to create bill", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleAddItem() {
        String itemCode = itemCodeField.getText().trim();
        int quantity = (Integer) quantitySpinner.getValue();
        
        if (itemCode.isEmpty()) return;
        
        // First, verify item exists BEFORE creating a bill
        Request request = new Request(RequestType.GET_ITEM, "getByCode");
        request.addParameter("itemCode", itemCode);
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() != ResponseStatus.SUCCESS) {
            JOptionPane.showMessageDialog(this, "Item not found: " + itemCode, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String itemName = (String) response.getData("itemName");
        BigDecimal price = (BigDecimal) response.getData("price");
        
        // Verify we got the data
        if (itemName == null || price == null) {
            logger.error("Item data is null - itemName: {}, price: {}", itemName, price);
            JOptionPane.showMessageDialog(this, "Error retrieving item details for: " + itemCode, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Now create bill if this is the first item (only after confirming item exists)
        if (currentBillId == null) {
            createNewBill();
            if (currentBillId == null) {
                JOptionPane.showMessageDialog(this, "Failed to create bill", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        // Add to bill
        Request addRequest = new Request(RequestType.ADD_ITEM_TO_BILL, "add");
        addRequest.addParameter("billId", currentBillId.intValue());
        addRequest.addParameter("itemCode", itemCode);
        addRequest.addParameter("quantity", quantity);
        
        Response addResponse = serverConnection.sendRequest(addRequest);
        
        if (addResponse.getStatus() == ResponseStatus.SUCCESS) {
            // Add to cart display
            BigDecimal total = price.multiply(new BigDecimal(quantity)).setScale(2, RoundingMode.HALF_UP);
            cartTableModel.addRow(new Object[]{itemCode, itemName, "Rs. " + price, quantity, "Rs. 0.00", "Rs. " + total});
            cartItems.add(new CartItem(itemCode, itemName, price, quantity));
            
            updateTotals();
            itemCodeField.setText("");
            quantitySpinner.setValue(1);
        } else {
            JOptionPane.showMessageDialog(this, addResponse.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleClearCart() {
        cartTableModel.setRowCount(0);
        cartItems.clear();
        currentBillId = null;
        appliedDiscountAmount = BigDecimal.ZERO;
        discountInputField.setText("");
        updateTotals();
    }
    
    private void handleSearchCustomer() {
        String phone = JOptionPane.showInputDialog(this, "Enter customer phone number:");
        if (phone != null && !phone.trim().isEmpty()) {
            Request request = new Request(RequestType.CUSTOMER_MANAGEMENT, "searchByPhone");
            request.addParameter("phone", phone.trim());
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                String name = (String) response.getData("name");
                String email = (String) response.getData("email");
                customerInfoArea.setText("Customer: " + name + "\nPhone: " + phone + "\nEmail: " + email);
            } else {
                JOptionPane.showMessageDialog(this, "Customer not found", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        BigDecimal totalAmount = calculateTotal();
        
        // Payment method selection
        String[] paymentMethods = {"CASH", "CARD", "MOBILE"};
        String paymentMethod = (String) JOptionPane.showInputDialog(this,
                "Select Payment Method:",
                "Payment Method",
                JOptionPane.QUESTION_MESSAGE,
                null,
                paymentMethods,
                paymentMethods[0]);
        
        if (paymentMethod == null) {
            return; // User cancelled
        }
        
        // Show amount tendered dialog
        String amountStr = JOptionPane.showInputDialog(this, 
                "Payment Method: " + paymentMethod + "\nTotal Amount: Rs. " + totalAmount.setScale(2, RoundingMode.HALF_UP) + "\n\nEnter amount tendered:",
                "Payment", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return; // User cancelled
        }
        
        try {
            BigDecimal amountTendered = new BigDecimal(amountStr.trim()).setScale(2, RoundingMode.HALF_UP);
            
            if (amountTendered.compareTo(totalAmount) < 0) {
                JOptionPane.showMessageDialog(this, 
                        "Insufficient amount! Need Rs. " + totalAmount.setScale(2, RoundingMode.HALF_UP),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            BigDecimal change = amountTendered.subtract(totalAmount).setScale(2, RoundingMode.HALF_UP);
            
            Request request = new Request(RequestType.PROCESS_PAYMENT, "process");
            request.addParameter("billId", currentBillId.intValue());
            request.addParameter("amountTendered", amountTendered);
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(this, 
                        "Payment processed successfully!\n" +
                        "Bill ID: " + currentBillId + "\n" +
                        "Amount Tendered: Rs. " + amountTendered.setScale(2, RoundingMode.HALF_UP) + "\n" +
                        "Change: Rs. " + change.setScale(2, RoundingMode.HALF_UP),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                handleClearCart();
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed: " + response.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTotals() {
        BigDecimal subtotal = cartItems.stream()
                .map(item -> item.price.multiply(new BigDecimal(item.quantity)).subtract(item.itemDiscount))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Apply bill-level discount
        BigDecimal total = subtotal.subtract(appliedDiscountAmount).setScale(2, RoundingMode.HALF_UP);
        
        subtotalLabel.setText("Rs. " + subtotal);
        discountLabel.setText("Rs. " + appliedDiscountAmount.setScale(2, RoundingMode.HALF_UP));
        totalLabel.setText("Rs. " + total);
    }
    
    private void handleApplyDiscount() {
        try {
            String discountStr = discountInputField.getText().trim();
            if (discountStr.isEmpty()) {
                appliedDiscountAmount = BigDecimal.ZERO;
                updateTotals();
                return;
            }
            
            BigDecimal discountValue = new BigDecimal(discountStr);
            BigDecimal subtotal = cartItems.stream()
                    .map(item -> item.price.multiply(new BigDecimal(item.quantity)).subtract(item.itemDiscount))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);
            
            if (discountTypeCombo.getSelectedItem().equals("%")) {
                // Percentage discount
                if (discountValue.compareTo(BigDecimal.ZERO) < 0 || discountValue.compareTo(new BigDecimal("100")) > 0) {
                    JOptionPane.showMessageDialog(this, "Percentage must be between 0 and 100", 
                            "Invalid Discount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                appliedDiscountAmount = subtotal.multiply(discountValue).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            } else {
                // Fixed amount discount
                if (discountValue.compareTo(BigDecimal.ZERO) < 0 || discountValue.compareTo(subtotal) > 0) {
                    JOptionPane.showMessageDialog(this, "Discount amount cannot be negative or exceed subtotal", 
                            "Invalid Discount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                appliedDiscountAmount = discountValue.setScale(2, RoundingMode.HALF_UP);
            }
            
            updateTotals();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private BigDecimal calculateTotal() {
        BigDecimal subtotal = cartItems.stream()
                .map(item -> item.price.multiply(new BigDecimal(item.quantity)).subtract(item.itemDiscount))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Apply bill-level discount
        return subtotal.subtract(appliedDiscountAmount).setScale(2, RoundingMode.HALF_UP);
    }
    
    private static class CartItem {
        String itemCode;
        String itemName;
        BigDecimal price;
        int quantity;
        BigDecimal itemDiscount; // Discount for this specific item
        
        CartItem(String itemCode, String itemName, BigDecimal price, int quantity) {
            this.itemCode = itemCode;
            this.itemName = itemName;
            this.price = price;
            this.quantity = quantity;
            this.itemDiscount = BigDecimal.ZERO;
        }
    }
}
