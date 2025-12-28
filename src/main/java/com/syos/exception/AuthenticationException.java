package com.syos.exception;

/**
 * Exception thrown when authentication fails.
 * 
 * <p>This exception is thrown when user login credentials are invalid
 * or when authorization checks fail.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Represents only authentication errors</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class AuthenticationException extends RuntimeException {
    
    public AuthenticationException(String message) {
        super(message);
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
