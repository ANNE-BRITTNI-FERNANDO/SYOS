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
 * User Management Panel for admin.
 * Allows creating and managing employees, customers, and admins.
 */
public class UserManagementPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JComboBox<String> roleFilterComboBox;
    private JButton addUserButton, refreshButton, deleteUserButton;
    
    public UserManagementPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
        loadUsers();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top panel - filters and actions
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Filter by Role:"));
        
        roleFilterComboBox = new JComboBox<>(new String[]{"All", "ADMIN", "CASHIER", "CUSTOMER"});
        roleFilterComboBox.addActionListener(e -> loadUsers());
        topPanel.add(roleFilterComboBox);
        
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadUsers());
        topPanel.add(refreshButton);
        
        addUserButton = new JButton("Add New User");
        addUserButton.setBackground(new Color(76, 175, 80));
        addUserButton.setForeground(Color.WHITE);
        addUserButton.addActionListener(e -> showAddUserDialog());
        topPanel.add(addUserButton);
        
        deleteUserButton = new JButton("Delete Selected");
        deleteUserButton.setBackground(new Color(244, 67, 54));
        deleteUserButton.setForeground(Color.WHITE);
        deleteUserButton.addActionListener(e -> handleDeleteUser());
        topPanel.add(deleteUserButton);
        
        // Center - users table
        String[] columns = {"User ID", "Username", "Role", "Full Name", "Email", "Phone", "Status"};
        usersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(usersTable);
        
        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel infoLabel = new JLabel("Manage system users: Admins, Cashiers (Employees), and Customers");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        infoPanel.add(infoLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private void loadUsers() {
        String roleFilter = (String) roleFilterComboBox.getSelectedItem();
        
        Request request = new Request(RequestType.USER_MANAGEMENT, "listUsers");
        request.addParameter("activeOnly", true); // Only show active (non-deleted) users
        if (!"All".equals(roleFilter)) {
            request.addParameter("roleFilter", roleFilter);
        }
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            usersTableModel.setRowCount(0);
            
            @SuppressWarnings("unchecked")
            List<com.syos.model.User> users = (List<com.syos.model.User>) response.getData("users");
            
            if (users != null) {
                for (com.syos.model.User user : users) {
                    // Map role ID to role name
                    String roleName = switch (user.getRoleId()) {
                        case 1 -> "ADMIN";
                        case 2 -> "CASHIER";
                        case 3 -> "CUSTOMER";
                        default -> "UNKNOWN";
                    };
                    
                    usersTableModel.addRow(new Object[]{
                            user.getUserId(),
                            user.getUsername(),
                            roleName,
                            user.getFullName(),
                            user.getEmail(),
                            user.getPhoneNumber() != null ? user.getPhoneNumber() : "",
                            user.isActive() ? "Active" : "Inactive"
                    });
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load users: " + response.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddUserDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New User", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        // Role selection
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("User Role:"), gbc);
        
        gbc.gridx = 1;
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"ADMIN", "CASHIER", "CUSTOMER"});
        panel.add(roleComboBox, gbc);
        
        // Username
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        panel.add(usernameField, gbc);
        
        // Password
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);
        
        // Full Name
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Full Name:"), gbc);
        
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        panel.add(nameField, gbc);
        
        // Email
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        JTextField emailField = new JTextField(20);
        panel.add(emailField, gbc);
        
        // Phone (optional for store customers)
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Phone (optional):"), gbc);
        
        gbc.gridx = 1;
        JTextField phoneField = new JTextField(20);
        panel.add(phoneField, gbc);
        
        // Buttons
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            String role = (String) roleComboBox.getSelectedItem();
            String uname = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            
            if (uname.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all required fields", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Request request = new Request(RequestType.USER_MANAGEMENT, "createUser");
            request.addParameter("username", uname);
            request.addParameter("password", password);
            request.addParameter("role", role);
            request.addParameter("name", name);
            request.addParameter("email", email);
            request.addParameter("phone", phone.isEmpty() ? null : phone);
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(dialog, "User created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create user: " + response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void handleDeleteUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Integer userId = (Integer) usersTableModel.getValueAt(selectedRow, 0);
        String username = (String) usersTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user: " + username + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Request request = new Request(RequestType.USER_MANAGEMENT, "deleteUser");
            request.addParameter("userId", userId);
            
            Response response = serverConnection.sendRequest(request);
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                JOptionPane.showMessageDialog(this, "User deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user: " + response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
