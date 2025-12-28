package com.syos.gui.panels;

import com.syos.client.ServerConnection;
import com.syos.model.Batch;
import com.syos.model.InventoryLocation;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Comprehensive Batch and Inventory Management Panel.
 * Replace InventoryManagementPanel with this file.
 */
public class ComprehensiveInventoryPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTabbedPane tabbedPane;
    private JTable batchesTable;
    private DefaultTableModel batchesTableModel;
    private JTable locationsTable;
    private DefaultTableModel locationsTableModel;
    private JComboBox<String> locationFilterCombo;
    
    public ComprehensiveInventoryPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
        loadBatches();
        loadLocations();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Batch Management", createBatchesPanel());
        tabbedPane.addTab("Locations", createLocationsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createBatchesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        topPanel.add(new JLabel("Filter:"));
        locationFilterCombo = new JComboBox<>();
        locationFilterCombo.addItem("All Locations");
        locationFilterCombo.addActionListener(e -> filterBatchesByLocation());
        topPanel.add(locationFilterCombo);
        
        JButton addBatchButton = new JButton("Add Batch");
        addBatchButton.setBackground(new Color(76, 175, 80));
        addBatchButton.setForeground(Color.WHITE);
        addBatchButton.addActionListener(e -> showAddBatchDialog());
        topPanel.add(addBatchButton);
        
        JButton transferButton = new JButton("Transfer Stock");
        transferButton.setBackground(new Color(33, 150, 243));
        transferButton.setForeground(Color.WHITE);
        transferButton.addActionListener(e -> showTransferDialog());
        topPanel.add(transferButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBatches());
        topPanel.add(refreshButton);
        
        JButton expiringButton = new JButton("Expiring Soon");
        expiringButton.setBackground(new Color(255, 152, 0));
        expiringButton.setForeground(Color.WHITE);
        expiringButton.addActionListener(e -> showExpiringBatches());
        topPanel.add(expiringButton);
        
        String[] columns = {"Batch ID", "Item Code", "Batch #", "Location", "Received", "Expiry", 
                           "Price", "Initial Qty", "Stock"};
        batchesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        batchesTable = new JTable(batchesTableModel);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(batchesTable), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createLocationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton addLocationButton = new JButton("Add Location");
        addLocationButton.setBackground(new Color(76, 175, 80));
        addLocationButton.setForeground(Color.WHITE);
        addLocationButton.addActionListener(e -> showAddLocationDialog());
        topPanel.add(addLocationButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadLocations());
        topPanel.add(refreshButton);
        
        String[] columns = {"ID", "Name", "Type", "Description", "Active"};
        locationsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        locationsTable = new JTable(locationsTableModel);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(locationsTable), BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadBatches() {
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listBatches");
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            batchesTableModel.setRowCount(0);
            
            @SuppressWarnings("unchecked")
            List<Batch> batches = (List<Batch>) response.getData("batches");
            
            if (batches != null) {
                for (Batch batch : batches) {
                    batchesTableModel.addRow(new Object[]{
                            batch.getBatchId(),
                            batch.getItemCode(),
                            batch.getBatchNumber(),
                            batch.getLocationId(),
                            batch.getReceivedDate(),
                            batch.getExpiryDate(),
                            "Rs. " + batch.getBuyingPrice(),
                            batch.getInitialQuantity(),
                            batch.getCurrentStock()
                    });
                }
            }
        }
    }
    
    private void loadLocations() {
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listLocations");
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            locationsTableModel.setRowCount(0);
            locationFilterCombo.removeAllItems();
            locationFilterCombo.addItem("All Locations");
            
            @SuppressWarnings("unchecked")
            List<InventoryLocation> locations = (List<InventoryLocation>) response.getData("locations");
            
            if (locations != null) {
                for (InventoryLocation loc : locations) {
                    locationsTableModel.addRow(new Object[]{
                            loc.getLocationId(),
                            loc.getLocationName(),
                            loc.getLocationType(),
                            loc.getDescription(),
                            loc.isActive() ? "Yes" : "No"
                    });
                    locationFilterCombo.addItem(loc.getLocationId() + " - " + loc.getLocationName());
                }
            }
        }
    }
    
    private void filterBatchesByLocation() {
        String selected = (String) locationFilterCombo.getSelectedItem();
        if (selected == null || selected.equals("All Locations")) {
            loadBatches();
            return;
        }
        
        int locationId = Integer.parseInt(selected.split(" - ")[0]);
        
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listBatchesByLocation");
        request.addParameter("locationId", locationId);
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            batchesTableModel.setRowCount(0);
            
            @SuppressWarnings("unchecked")
            List<Batch> batches = (List<Batch>) response.getData("batches");
            
            if (batches != null) {
                for (Batch batch : batches) {
                    batchesTableModel.addRow(new Object[]{
                            batch.getBatchId(), batch.getItemCode(), batch.getBatchNumber(),
                            batch.getLocationId(), batch.getReceivedDate(), batch.getExpiryDate(),
                            "Rs. " + batch.getBuyingPrice(), batch.getInitialQuantity(), batch.getCurrentStock()
                    });
                }
            }
        }
    }
    
    private void showAddBatchDialog() {
        BatchManagementDialog dialog = new BatchManagementDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), serverConnection);
        dialog.setVisible(true);
        if (dialog.isSuccess()) loadBatches();
    }
    
    private void showTransferDialog() {
        int selectedRow = batchesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a batch", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int batchId = (Integer) batchesTableModel.getValueAt(selectedRow, 0);
        int currentStock = (Integer) batchesTableModel.getValueAt(selectedRow, 8);
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        JComboBox<String> destCombo = new JComboBox<>();
        
        // Load locations
        Request locRequest = new Request(RequestType.INVENTORY_MANAGEMENT, "listLocations");
        Response locResponse = serverConnection.sendRequest(locRequest);
        if (locResponse.getStatus() == ResponseStatus.SUCCESS) {
            @SuppressWarnings("unchecked")
            List<InventoryLocation> locations = (List<InventoryLocation>) locResponse.getData("locations");
            for (InventoryLocation loc : locations) {
                destCombo.addItem(loc.getLocationId() + " - " + loc.getLocationName());
            }
        }
        
        JTextField qtyField = new JTextField();
        
        panel.add(new JLabel("To Location:"));
        panel.add(destCombo);
        panel.add(new JLabel("Quantity (Max: " + currentStock + "):"));
        panel.add(qtyField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Transfer Stock", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String destStr = (String) destCombo.getSelectedItem();
                int destLocationId = Integer.parseInt(destStr.split(" - ")[0]);
                int quantity = Integer.parseInt(qtyField.getText().trim());
                
                if (quantity <= 0 || quantity > currentStock) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "transferStock");
                request.addParameter("fromBatchId", batchId);
                request.addParameter("toLocationId", destLocationId);
                request.addParameter("quantity", quantity);
                
                Response response = serverConnection.sendRequest(request);
                
                if (response.getStatus() == ResponseStatus.SUCCESS) {
                    JOptionPane.showMessageDialog(this, "Stock transferred!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadBatches();
                } else {
                    JOptionPane.showMessageDialog(this, "Error: " + response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showExpiringBatches() {
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listExpiringBatches");
        request.addParameter("withinDays", 30);
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            @SuppressWarnings("unchecked")
            List<Batch> batches = (List<Batch>) response.getData("batches");
            
            if (batches == null || batches.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No batches expiring in 30 days", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder msg = new StringBuilder("Batches expiring within 30 days:\n\n");
                for (Batch b : batches) {
                    msg.append(String.format("Item: %s, Batch: %s, Expiry: %s, Stock: %d\n",
                            b.getItemCode(), b.getBatchNumber(), b.getExpiryDate(), b.getCurrentStock()));
                }
                JOptionPane.showMessageDialog(this, msg.toString(), "Expiring Batches", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    private void showAddLocationDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField nameField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"WAREHOUSE", "STORE", "ONLINE"});
        JTextField descField = new JTextField();
        
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Type:"));
        panel.add(typeCombo);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add Location", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter name", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "createLocation");
            request.addParameter("name", name);
            request.addParameter("type", typeCombo.getSelectedItem());
            request.addParameter("description", descField.getText().trim());
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(this, "Location created!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadLocations();
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
