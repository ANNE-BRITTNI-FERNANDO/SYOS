package com.syos.exception;

/**
 * Exception thrown when database operations fail.
 * 
 * <p>This unchecked exception encapsulates database-related errors,
 * following best practices of throwing unchecked exceptions for
 * non-recoverable errors.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Represents only database errors</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class DatabaseException extends RuntimeException {
    
    /**
     * Constructs a new DatabaseException with a message.
     * 
     * @param message the detail message
     */
    public DatabaseException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new DatabaseException with a message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new DatabaseException with a cause.
     * 
     * @param cause the cause of the exception
     */
    public DatabaseException(Throwable cause) {
        super(cause);
    }
}
