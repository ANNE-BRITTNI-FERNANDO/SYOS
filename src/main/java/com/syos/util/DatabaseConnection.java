package com.syos.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Singleton class for managing database connections.
 * 
 * <p>This class implements the Singleton pattern to ensure only one database
 * connection manager exists throughout the application lifecycle. It follows
 * thread-safe lazy initialization using double-checked locking.</p>
 * 
 * <p><strong>Design Pattern:</strong> Singleton (Thread-safe)</p>
 * <p><strong>SOLID Principle:</strong> SRP - Manages only database connectivity</p>
 * <p><strong>SOLID Principle:</strong> DIP - High-level code depends on this abstraction</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static volatile DatabaseConnection instance;
    
    private final String url;
    private final String username;
    private final String password;
    private final String driver;
    
    /**
     * Private constructor to prevent external instantiation.
     * Loads database configuration from application.properties.
     */
    private DatabaseConnection() {
        Properties props = ConfigurationManager.getInstance().getProperties();
        this.url = props.getProperty("db.url");
        this.username = props.getProperty("db.user");  // Changed from db.username to db.user
        this.password = props.getProperty("db.password", "");  // Default to empty string
        this.driver = props.getProperty("db.driver");
        
        loadDriver();
        logger.info("DatabaseConnection initialized with URL: {}", url);
    }
    
    /**
     * Gets the singleton instance of DatabaseConnection.
     * Uses double-checked locking for thread safety and performance.
     * 
     * @return the singleton instance
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    /**
     * Loads the JDBC driver class.
     */
    private void loadDriver() {
        try {
            Class.forName(driver);
            logger.debug("JDBC Driver loaded successfully: {}", driver);
        } catch (ClassNotFoundException e) {
            logger.error("Failed to load JDBC driver: {}", driver, e);
            throw new RuntimeException("Database driver not found: " + driver, e);
        }
    }
    
    /**
     * Creates and returns a new database connection.
     * 
     * @return a new Connection object
     * @throws SQLException if connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            logger.debug("Database connection established");
            return conn;
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw e;
        }
    }
    
    /**
     * Safely closes a database connection.
     * 
     * @param connection the connection to close
     */
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    logger.debug("Database connection closed");
                }
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
    
    /**
     * Tests the database connection.
     * 
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && conn.isValid(5);
            logger.info("Database connection test: {}", isValid ? "SUCCESS" : "FAILED");
            return isValid;
        } catch (SQLException e) {
            logger.error("Database connection test failed", e);
            return false;
        }
    }
    
    public String getUrl() {
        return url;
    }
    
    public String getUsername() {
        return username;
    }
}
