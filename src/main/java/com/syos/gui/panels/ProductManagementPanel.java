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
 * Product Management Panel for admin.
 * Manage products and categories.
 */
public class ProductManagementPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTable productsTable;
    private DefaultTableModel productsTableModel;
    private JTextField searchField;
    
    public ProductManagementPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
        loadProducts();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchField.addActionListener(e -> loadProducts());
        topPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> loadProducts());
        topPanel.add(searchButton);
        
        JButton addProductButton = new JButton("Add Product");
        addProductButton.setBackground(new Color(76, 175, 80));
        addProductButton.setForeground(Color.WHITE);
        addProductButton.addActionListener(e -> showAddProductDialog());
        topPanel.add(addProductButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadProducts());
        topPanel.add(refreshButton);
        
        // Products table
        String[] columns = {"Item Code", "Name", "Category", "Unit", "Selling Price (Rs.)", "Stock"};
        productsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productsTable = new JTable(productsTableModel);
        JScrollPane scrollPane = new JScrollPane(productsTable);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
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
            List<com.syos.model.Item> products = (List<com.syos.model.Item>) response.getData("products");
            
            if (products != null) {
                for (com.syos.model.Item item : products) {
                    productsTableModel.addRow(new Object[]{
                            item.getItemCode(),
                            item.getItemName(),
                            item.getCategoryId() != null ? item.getCategoryId().toString() : "",
                            item.getUnitOfMeasure() != null ? item.getUnitOfMeasure().toString() : "",
                            item.getCurrentSellingPrice(),
                            0 // Stock will be from stock table
                    });
                }
            }
        }
    }
    
    private void showAddProductDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add/Update Product", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(450, 450);
        
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JComboBox<String> categoryCombo = new JComboBox<>();
        JTextField unitField = new JTextField("UNIT");
        JTextField sellPriceField = new JTextField();
        JTextField reorderField = new JTextField("10");
        
        // Load categories
        try {
            Request catRequest = new Request(RequestType.PRODUCT_MANAGEMENT, "listCategories");
            Response catResponse = serverConnection.sendRequest(catRequest);
            if (catResponse.getStatus() == ResponseStatus.SUCCESS) {
                @SuppressWarnings("unchecked")
                java.util.List<java.util.Map<String, Object>> categories = 
                    (java.util.List<java.util.Map<String, Object>>) catResponse.getData("categories");
                if (categories != null) {
                    for (java.util.Map<String, Object> cat : categories) {
                        Integer id = (Integer) cat.get("categoryId");
                        String name = (String) cat.get("categoryName");
                        categoryCombo.addItem(id + " - " + name);
                    }
                }
            }
        } catch (Exception ex) {
            categoryCombo.addItem("1 - Beverages");
            categoryCombo.addItem("2 - Dairy");
            categoryCombo.addItem("3 - Bakery");
            categoryCombo.addItem("4 - Snacks");
            categoryCombo.addItem("5 - Cleaning");
        }
        
        formPanel.add(new JLabel("Item Code:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Item Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(descField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryCombo);
        formPanel.add(new JLabel("Unit:"));
        formPanel.add(unitField);
        formPanel.add(new JLabel("Selling Price (Rs.):"));
        formPanel.add(sellPriceField);
        formPanel.add(new JLabel("Reorder Level:"));
        formPanel.add(reorderField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                String catStr = (String) categoryCombo.getSelectedItem();
                int categoryId = 1;
                if (catStr != null && catStr.contains(" - ")) {
                    categoryId = Integer.parseInt(catStr.split(" - ")[0]);
                }
                
                Request request = new Request(RequestType.PRODUCT_MANAGEMENT, "addProduct");
                request.addParameter("itemCode", codeField.getText().trim());
                request.addParameter("itemName", nameField.getText().trim());
                request.addParameter("description", descField.getText().trim());
                request.addParameter("categoryId", categoryId);
                request.addParameter("sellingPrice", new java.math.BigDecimal(sellPriceField.getText().trim()));
                request.addParameter("reorderLevel", Integer.parseInt(reorderField.getText().trim()));
                
                Response response = serverConnection.sendRequest(request);
                
                if (response.getStatus() == ResponseStatus.SUCCESS) {
                    JOptionPane.showMessageDialog(dialog, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(dialog, response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
