package com.syos.gui.panels;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Inventory Management Panel for admin.
 * Track stock levels and manage inventory.
 */
public class InventoryManagementPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTable inventoryTable;
    private DefaultTableModel inventoryTableModel;
    
    public InventoryManagementPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
        loadInventory();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadInventory());
        topPanel.add(refreshButton);
        
        JButton addBatchButton = new JButton("Add Batch");
        addBatchButton.setBackground(new Color(76, 175, 80));
        addBatchButton.setForeground(Color.WHITE);
        addBatchButton.addActionListener(e -> showAddBatchDialog());
        topPanel.add(addBatchButton);
        
        JButton adjustStockButton = new JButton("Adjust Stock");
        adjustStockButton.setBackground(new Color(33, 150, 243));
        adjustStockButton.setForeground(Color.WHITE);
        adjustStockButton.addActionListener(e -> showAdjustStockDialog());
        topPanel.add(adjustStockButton);
        
        // Inventory table with location columns
        String[] columns = {"Item Code", "Item Name", "Total Stock", "Store Stock", "Warehouse Stock", "Online Stock", "Reorder Level", "Status"};
        inventoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(inventoryTableModel);
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadInventory() {
        Request request = new Request(RequestType.INVENTORY_MANAGEMENT, "listInventoryWithLocations");
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            inventoryTableModel.setRowCount(0);
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> inventoryData = (List<Map<String, Object>>) response.getData("inventory");
            
            if (inventoryData != null) {
                for (Map<String, Object> itemData : inventoryData) {
                    String itemCode = (String) itemData.get("itemCode");
                    String itemName = (String) itemData.get("itemName");
                    Integer totalStock = (Integer) itemData.getOrDefault("totalStock", 0);
                    Integer storeStock = (Integer) itemData.getOrDefault("storeStock", 0);
                    Integer warehouseStock = (Integer) itemData.getOrDefault("warehouseStock", 0);
                    Integer onlineStock = (Integer) itemData.getOrDefault("onlineStock", 0);
                    Integer reorderLevel = (Integer) itemData.getOrDefault("reorderLevel", 10);
                    String status = totalStock <= reorderLevel ? "LOW STOCK" : "OK";
                    
                    inventoryTableModel.addRow(new Object[]{
                            itemCode,
                            itemName,
                            totalStock,
                            storeStock,
                            warehouseStock,
                            onlineStock,
                            reorderLevel,
                            status
                    });
                }
            }
        } else {
            logger.error("Failed to load inventory: {}", response.getMessage());
        }
    }
    
    private void showAddBatchDialog() {
        BatchManagementDialog dialog = new BatchManagementDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            serverConnection
        );
        dialog.setVisible(true);
        
        // Refresh inventory after adding batch
        if (dialog.isSuccess()) {
            loadInventory();
        }
    }
    
    private void showAdjustStockDialog() {
        JOptionPane.showMessageDialog(this, "Stock adjustment features will be implemented here", 
                "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
