package com.syos.gui;

import com.syos.client.ServerConnection;
import com.syos.model.User;
import com.syos.network.Request;
import com.syos.network.RequestType;
import com.syos.network.Response;
import com.syos.network.ResponseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * Main launcher for SYOS Client Application.
 * Routes users to appropriate interface based on their role after authentication.
 */
public class SyosClientLauncher extends JFrame {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private static final int DEFAULT_PORT = 8889;
    private static final String DEFAULT_HOST = "localhost";
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;
    
    private ServerConnection serverConnection;
    
    public SyosClientLauncher(String host, int port) {
        super("SYOS - Login");
        
        try {
            serverConnection = new ServerConnection(host, port);
            if (!serverConnection.connect()) {
                throw new RuntimeException("Failed to establish connection to server");
            }
            initializeUI();
        } catch (Exception e) {
            logger.error("Failed to connect to server", e);
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to server at " + host + ":" + port + "\n" + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(245, 245, 245));
        JLabel titleLabel = new JLabel("SYOS Grocery System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(51, 51, 51));
        headerPanel.add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Please login to continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(102, 102, 102));
        
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setBackground(new Color(245, 245, 245));
        headerContainer.add(headerPanel, BorderLayout.CENTER);
        headerContainer.add(subtitleLabel, BorderLayout.SOUTH);
        
        // Login form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);
        
        // Status label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(Color.RED);
        formPanel.add(statusLabel, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(120, 35));
        loginButton.setBackground(new Color(76, 175, 80));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        
        registerButton = new JButton("Register");
        registerButton.setFont(new Font("Arial", Font.PLAIN, 14));
        registerButton.setPreferredSize(new Dimension(120, 35));
        registerButton.setBackground(new Color(33, 150, 243));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        gbc.gridy = 3;
        gbc.insets = new Insets(15, 5, 5, 5);
        formPanel.add(buttonPanel, gbc);
        
        // Add panels to main
        mainPanel.add(headerContainer, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Event handlers
        setupEventHandlers();
        
        setVisible(true);
        logger.info("SYOS Client Launcher started");
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
        
        // Enter key to login
        passwordField.addActionListener(e -> handleLogin());
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            return;
        }
        
        statusLabel.setText("Authenticating...");
        statusLabel.setForeground(Color.BLUE);
        loginButton.setEnabled(false);
        
        // Perform login in background thread
        SwingWorker<Response, Void> worker = new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() {
                Request request = new Request(RequestType.LOGIN, "authenticate");
                request.addParameter("username", username);
                request.addParameter("password", password);
                return serverConnection.sendRequest(request);
            }
            
            @Override
            protected void done() {
                try {
                    Response response = get();
                    
                    if (response.getStatus() == ResponseStatus.SUCCESS) {
                        // Extract user information
                        String username = (String) response.getData("username");
                        Integer roleId = (Integer) response.getData("roleId");
                        String roleName = (String) response.getData("roleName");
                        
                        logger.info("Login successful - User: {}, Role: {}", username, roleName);
                        
                        // Launch appropriate interface based on role
                        launchRoleBasedInterface(username, roleId, roleName);
                        
                    } else {
                        statusLabel.setText(response.getMessage());
                        statusLabel.setForeground(Color.RED);
                        loginButton.setEnabled(true);
                    }
                } catch (Exception e) {
                    logger.error("Login error", e);
                    statusLabel.setText("Login failed: " + e.getMessage());
                    statusLabel.setForeground(Color.RED);
                    loginButton.setEnabled(true);
                }
            }
        };
        
        worker.execute();
    }
    
    private void launchRoleBasedInterface(String username, Integer roleId, String roleName) {
        // Close login window
        this.dispose();
        
        // Launch appropriate GUI based on role
        SwingUtilities.invokeLater(() -> {
            switch (roleName.toUpperCase()) {
                case "ADMIN":
                    new AdminDashboardGUI(serverConnection, username);
                    break;
                    
                case "CASHIER":
                    new CashierGUI(serverConnection, username);
                    break;
                    
                case "CUSTOMER":
                    new CustomerGUI(serverConnection, username);
                    break;
                    
                default:
                    logger.error("Unknown role: {}", roleName);
                    JOptionPane.showMessageDialog(null,
                            "Unknown user role: " + roleName,
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
            }
        });
    }
    
    private void handleRegister() {
        // Launch customer registration dialog
        CustomerRegistrationDialog dialog = new CustomerRegistrationDialog(this, serverConnection);
        dialog.setVisible(true);
    }
    
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.error("Failed to set look and feel", e);
        }
        
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;
        
        if (args.length >= 1) {
            host = args[0];
        }
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                logger.warn("Invalid port number, using default: {}", DEFAULT_PORT);
            }
        }
        
        final String finalHost = host;
        final int finalPort = port;
        
        SwingUtilities.invokeLater(() -> new SyosClientLauncher(finalHost, finalPort));
    }
}
