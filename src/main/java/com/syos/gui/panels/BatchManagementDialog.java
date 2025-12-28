package com.syos.gui.panels;

import com.syos.client.ServerConnection;
import com.syos.model.Batch;
import com.syos.model.InventoryLocation;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Dialog for adding new batches.
 */
public class BatchManagementDialog extends JDialog {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private JTextField itemCodeField;
    private JLabel itemNameLabel;
    private JTextField batchCodeField;
    private JComboBox<String> locationCombo;
    private JTextField expiryDateField;
    private JTextField priceField;
    private JTextField quantityField;
    private boolean success = false;
    private String currentItemCode = "";
    
    public BatchManagementDialog(Frame owner, ServerConnection serverConnection) {
        super(owner, "Add New Batch", true);
        this.serverConnection = serverConnection;
        
        initializeUI();
        loadLocations();
        
        setSize(500, 400);
        setLocationRelativeTo(owner);
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Item Code with auto-fetch
        formPanel.add(new JLabel("Item Code:"));
        itemCodeField = new JTextField();
        itemCodeField.addActionListener(e -> fetchItemDetails());
        itemCodeField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                fetchItemDetails();
            }
        });
        formPanel.add(itemCodeField);
        
        // Item Name (read-only display)
        formPanel.add(new JLabel("Item Name:"));
        itemNameLabel = new JLabel("Enter item code above");
        itemNameLabel.setForeground(Color.GRAY);
        formPanel.add(itemNameLabel);
        
        // Batch Code (auto-generated)
        formPanel.add(new JLabel("Batch Code:"));
        batchCodeField = new JTextField();
        batchCodeField.setEditable(false);
        batchCodeField.setBackground(new Color(240, 240, 240));
        formPanel.add(batchCodeField);
        
        formPanel.add(new JLabel("Location:"));
        locationCombo = new JComboBox<>();
        formPanel.add(locationCombo);
        
        formPanel.add(new JLabel("Expiry Date (dd/MM/yyyy):"));
        // Default to 6 months from now in dd/MM/yyyy format
        LocalDate defaultExpiry = LocalDate.now().plusMonths(6);
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        expiryDateField = new JTextField(defaultExpiry.format(formatter));
        formPanel.add(expiryDateField);
        
        formPanel.add(new JLabel("Cost/Buying Price (Rs.):"));
        priceField = new JTextField();
        formPanel.add(priceField);
        
        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveButton = new JButton("Save Batch");
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveBatch());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
    }
    
    private void fetchItemDetails() {
        String itemCode = itemCodeField.getText().trim();
        
        if (itemCode.isEmpty()) {
            itemNameLabel.setText("Enter item code above");
            itemNameLabel.setForeground(Color.GRAY);
            batchCodeField.setText("");
            currentItemCode = "";
            return;
        }
        
        if (itemCode.equals(currentItemCode)) {
            return; // Already loaded
        }
        
        try {
            Request request = new Request(RequestType.PRODUCT_MANAGEMENT, "findByCode");
            request.addParameter("itemCode", itemCode);
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                String itemName = (String) response.getData("itemName");
                if (itemName != null && !itemName.isEmpty()) {
                    itemNameLabel.setText(itemName);
                    itemNameLabel.setForeground(Color.BLACK);
                    currentItemCode = itemCode;
                    generateBatchCode();
                } else {
                    itemNameLabel.setText("Item not found");
                    itemNameLabel.setForeground(Color.RED);
                    batchCodeField.setText("");
                    currentItemCode = "";
                }
            } else {
                itemNameLabel.setText("Item not found");
                itemNameLabel.setForeground(Color.RED);
                batchCodeField.setText("");
                currentItemCode = "";
            }
        } catch (Exception ex) {
            logger.error("Error fetching item details", ex);
            itemNameLabel.setText("Error loading item");
            itemNameLabel.setForeground(Color.RED);
            batchCodeField.setText("");
            currentItemCode = "";
        }
    }
    
    private void generateBatchCode() {
        if (currentItemCode.isEmpty()) {
            batchCodeField.setText("");
            return;
        }
        
        // Format: ITEMCODE-YYYYMMDD-XXX (e.g., BEV001-20251227-001)
        String dateStr = LocalDate.now().toString().replace("-", "");
        
        try {
            // Get next sequence number for this item
            Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "getNextBatchSequence");
            request.addParameter("itemCode", currentItemCode);
            Response response = serverConnection.sendRequest(request);
            
            int sequence = 1;
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                Integer seq = (Integer) response.getData("sequence");
                if (seq != null) {
                    sequence = seq;
                }
            }
            
            String batchCode = String.format("%s-%s-%03d", currentItemCode, dateStr, sequence);
            batchCodeField.setText(batchCode);
        } catch (Exception ex) {
            logger.error("Error generating batch code", ex);
            // Fallback to simple format
            String batchCode = String.format("%s-%s-001", currentItemCode, dateStr);
            batchCodeField.setText(batchCode);
        }
    }
    
    private void loadLocations() {
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listLocations");
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            @SuppressWarnings("unchecked")
            List<InventoryLocation> locations = (List<InventoryLocation>) response.getData("locations");
            
            if (locations != null) {
                for (InventoryLocation loc : locations) {
                    locationCombo.addItem(loc.getLocationId() + " - " + loc.getLocationName());
                }
            }
        }
    }
    
    private void saveBatch() {
        try {
            // Validate input
            String itemCode = itemCodeField.getText().trim();
            if (itemCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter item code", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (currentItemCode.isEmpty() || !currentItemCode.equals(itemCode)) {
                JOptionPane.showMessageDialog(this, "Item not found. Please enter a valid item code.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String batchCode = batchCodeField.getText().trim();
            if (batchCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Batch code not generated", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String locStr = (String) locationCombo.getSelectedItem();
            if (locStr == null) {
                JOptionPane.showMessageDialog(this, "Please select a location", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int locationId = Integer.parseInt(locStr.split(" - ")[0]);
            
            // Parse date in dd/MM/yyyy format
            LocalDate expiryDate;
            try {
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                expiryDate = LocalDate.parse(expiryDateField.getText().trim(), formatter);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Please use dd/MM/yyyy", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            
            // Send request (format date as dd/MM/yyyy for server)
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "createBatch");
            request.addParameter("itemCode", itemCode);
            request.addParameter("batchNumber", batchCode);
            request.addParameter("locationId", locationId);
            request.addParameter("expiryDate", expiryDate.format(formatter));
            request.addParameter("buyingPrice", price.toString());
            request.addParameter("quantity", quantity);
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(this, "Batch created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                success = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            logger.error("Error creating batch", ex);
        }
    }
    
    public boolean isSuccess() {
        return success;
    }
}
