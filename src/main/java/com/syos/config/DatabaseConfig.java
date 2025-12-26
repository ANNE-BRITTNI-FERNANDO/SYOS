package com.syos.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Database configuration and connection management using connection pooling.
 * Implements Singleton pattern to ensure only one instance exists.
 */
public class DatabaseConfig {
    private static final String CONFIG_FILE = "/database.properties";
    private static final int POOL_SIZE = 10;
    private static DatabaseConfig instance;
    private final BlockingQueue<Connection> connectionPool;
    private final String url;
    private final String user;
    private final String password;

    // Private constructor to prevent instantiation
    private DatabaseConfig() {
        Properties props = loadDatabaseProperties();
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        this.connectionPool = new ArrayBlockingQueue<>(POOL_SIZE);
        initializeConnectionPool();
    }

    /**
     * Returns the singleton instance of DatabaseConfig.
     *
     * @return DatabaseConfig instance
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Loads database properties from configuration file.
     *
     * @return Properties object containing database configuration
     * @throws RuntimeException if configuration file cannot be loaded
     */
    private Properties loadDatabaseProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                // If properties file doesn't exist, use default values
                props.setProperty("db.url", "jdbc:mysql://localhost:3306/syos_db?useSSL=false&serverTimezone=UTC");
                props.setProperty("db.user", "syos_user");
                props.setProperty("db.password", "syos_password");
            } else {
                props.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration: " + e.getMessage(), e);
        }
        return props;
    }

    /**
     * Initializes the connection pool with connections.
     */
    private void initializeConnectionPool() {
        try {
            for (int i = 0; i < POOL_SIZE; i++) {
                connectionPool.add(createNewConnection());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize connection pool: " + e.getMessage(), e);
        }
    }

    /**
     * Creates a new database connection.
     *
     * @return a new Connection object
     * @throws SQLException if a database access error occurs
     */
    private Connection createNewConnection() throws SQLException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException("Failed to create database connection: " + e.getMessage(), e);
        }
    }

    /**
     * Gets a connection from the pool.
     *
     * @return a Connection object from the pool
     * @throws SQLException if a database access error occurs or the timeout is exceeded
     */
    public Connection getConnection() throws SQLException {
        try {
            return connectionPool.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for a database connection", e);
        }
    }

    /**
     * Returns a connection to the pool.
     *
     * @param connection the Connection to return to the pool
     */
    public void releaseConnection(Connection connection) {
        if (connection != null) {
            connectionPool.offer(connection);
        }
    }

    /**
     * Closes all connections in the pool.
     */
    public void shutdown() {
        connectionPool.forEach(conn -> {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        });
        connectionPool.clear();
    }

    // Prevent cloning of the singleton instance
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Singleton instance cannot be cloned");
    }
}
