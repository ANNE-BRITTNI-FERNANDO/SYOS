package com.syos.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton class for managing application configuration.
 * 
 * <p>This class loads and provides access to application properties from
 * the application.properties file. Implements thread-safe Singleton pattern.</p>
 * 
 * <p><strong>Design Pattern:</strong> Singleton (Thread-safe)</p>
 * <p><strong>SOLID Principle:</strong> SRP - Manages only configuration loading</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class ConfigurationManager {
    private static volatile ConfigurationManager instance;
    private final Properties properties;
    
    private static final String PROPERTIES_FILE = "application.properties";
    
    /**
     * Private constructor loads properties from file.
     */
    private ConfigurationManager() {
        properties = new Properties();
        loadProperties();
    }
    
    /**
     * Gets the singleton instance using double-checked locking.
     * 
     * @return the singleton instance
     */
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * Loads properties from the application.properties file.
     */
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("Unable to find " + PROPERTIES_FILE);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration file", e);
        }
    }
    
    /**
     * Gets a property value by key.
     * 
     * @param key the property key
     * @return the property value or null if not found
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    /**
     * Gets a property value with a default fallback.
     * 
     * @param key the property key
     * @param defaultValue the default value if key not found
     * @return the property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Gets all properties.
     * 
     * @return the properties object
     */
    public Properties getProperties() {
        return (Properties) properties.clone();
    }
    
    /**
     * Gets an integer property value.
     * 
     * @param key the property key
     * @param defaultValue the default value if key not found or invalid
     * @return the integer value
     */
    public int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
    
    /**
     * Gets a boolean property value.
     * 
     * @param key the property key
     * @param defaultValue the default value if key not found
     * @return the boolean value
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
}
