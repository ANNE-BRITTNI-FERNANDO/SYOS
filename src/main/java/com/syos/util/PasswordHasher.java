package com.syos.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification.
 * 
 * <p>This class uses BCrypt for secure password hashing, following
 * security best practices. Supports both static methods and singleton pattern.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Handles only password security</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class PasswordHasher {
    
    private static final int LOG_ROUNDS = 12;
    private static final PasswordHasher INSTANCE = new PasswordHasher();
    
    /**
     * Private constructor for singleton pattern.
     */
    private PasswordHasher() {
        // Allow instantiation for singleton
    }
    
    /**
     * Gets the singleton instance of PasswordHasher.
     * 
     * @return the singleton instance
     */
    public static PasswordHasher getInstance() {
        return INSTANCE;
    }
    
    /**
     * Hashes a plain text password using BCrypt.
     * 
     * @param plainPassword the plain text password
     * @return the hashed password
     * @throws IllegalArgumentException if password is null or empty
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(LOG_ROUNDS));
    }
    
    /**
     * Verifies a plain text password against a hashed password.
     * 
     * @param plainPassword the plain text password to verify
     * @param hashedPassword the hashed password to check against
     * @return true if the password matches, false otherwise
     * @throws IllegalArgumentException if either parameter is null or empty
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Plain password cannot be null or empty");
        }
        if (hashedPassword == null || hashedPassword.isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be null or empty");
        }
        
        try {
            System.out.println("DEBUG: Verifying password");
            System.out.println("DEBUG: Plain password: '" + plainPassword + "'");
            System.out.println("DEBUG: Hashed password: '" + hashedPassword + "'");
            
            // Check if it's a BCrypt hash (starts with $2a$, $2b$, or $2y$)
            if (hashedPassword.startsWith("$2")) {
                boolean result = BCrypt.checkpw(plainPassword, hashedPassword);
                System.out.println("DEBUG: BCrypt.checkpw result: " + result);
                return result;
            } else {
                // Fallback: plain text comparison (for development/testing only)
                System.out.println("DEBUG: Plain text comparison");
                boolean result = plainPassword.equals(hashedPassword);
                System.out.println("DEBUG: Plain text match: " + result);
                return result;
            }
        } catch (Exception e) {
            System.out.println("DEBUG: BCrypt verification exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Checks if a password hash needs to be rehashed due to outdated settings.
     * 
     * @param hashedPassword the hashed password to check
     * @return true if rehashing is recommended, false otherwise
     */
    public static boolean needsRehash(String hashedPassword) {
        if (hashedPassword == null || hashedPassword.isEmpty()) {
            return true;
        }
        
        try {
            return !hashedPassword.startsWith("$2a$" + LOG_ROUNDS + "$");
        } catch (Exception e) {
            return true;
        }
    }
    
    /**
     * Hashes a password using BCrypt (instance method).
     * 
     * @param password the plain text password
     * @return the hashed password
     * @throws IllegalArgumentException if password is null or empty
     */
    public String hash(String password) {
        return hashPassword(password);
    }
    
    /**
     * Verifies a password against a hash (instance method).
     * 
     * @param password the plain text password to verify
     * @param hash the hashed password to check against
     * @return true if the password matches, false otherwise
     * @throws IllegalArgumentException if either parameter is null or empty
     */
    public boolean verify(String password, String hash) {
        return verifyPassword(password, hash);
    }
}
