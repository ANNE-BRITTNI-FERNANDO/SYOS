package com.syos.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Singleton wrapper for application-wide logging.
 * 
 * <p>This class provides a centralized logging facility using SLF4J.
 * It implements the Singleton pattern to ensure consistent logging
 * configuration across the application.</p>
 * 
 * <p><strong>Design Pattern:</strong> Singleton (Thread-safe)</p>
 * <p><strong>SOLID Principle:</strong> SRP - Manages only application logging</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class ApplicationLogger {
    private static volatile ApplicationLogger instance;
    private final Logger logger;
    
    private static final String APPLICATION_LOGGER_NAME = "SYOS_APPLICATION";
    
    /**
     * Private constructor initializes the logger.
     */
    private ApplicationLogger() {
        this.logger = LoggerFactory.getLogger(APPLICATION_LOGGER_NAME);
    }
    
    /**
     * Gets the singleton instance using double-checked locking.
     * 
     * @return the singleton instance
     */
    public static ApplicationLogger getInstance() {
        if (instance == null) {
            synchronized (ApplicationLogger.class) {
                if (instance == null) {
                    instance = new ApplicationLogger();
                }
            }
        }
        return instance;
    }
    
    /**
     * Logs an info message.
     * 
     * @param message the message to log
     */
    public void info(String message) {
        logger.info(message);
    }
    
    /**
     * Logs an info message with arguments.
     * 
     * @param format the message format
     * @param arguments the arguments
     */
    public void info(String format, Object... arguments) {
        logger.info(format, arguments);
    }
    
    /**
     * Logs a debug message.
     * 
     * @param message the message to log
     */
    public void debug(String message) {
        logger.debug(message);
    }
    
    /**
     * Logs a debug message with arguments.
     * 
     * @param format the message format
     * @param arguments the arguments
     */
    public void debug(String format, Object... arguments) {
        logger.debug(format, arguments);
    }
    
    /**
     * Logs a warning message.
     * 
     * @param message the message to log
     */
    public void warn(String message) {
        logger.warn(message);
    }
    
    /**
     * Logs a warning message with arguments.
     * 
     * @param format the message format
     * @param arguments the arguments
     */
    public void warn(String format, Object... arguments) {
        logger.warn(format, arguments);
    }
    
    /**
     * Logs an error message.
     * 
     * @param message the message to log
     */
    public void error(String message) {
        logger.error(message);
    }
    
    /**
     * Logs an error message with arguments.
     * 
     * @param format the message format
     * @param arguments the arguments
     */
    public void error(String format, Object... arguments) {
        logger.error(format, arguments);
    }
    
    /**
     * Logs an error message with exception.
     * 
     * @param message the message to log
     * @param throwable the exception
     */
    public void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
    
    /**
     * Gets the underlying SLF4J logger.
     * 
     * @return the logger instance
     */
    public Logger getLogger() {
        return logger;
    }
}
