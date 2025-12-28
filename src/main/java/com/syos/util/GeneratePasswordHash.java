package com.syos.util;

/**
 * Utility to generate password hash for database seeding.
 * Run this once to generate the hash for "admin123" and update your database.
 */
public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = "admin123";
        String hash = PasswordHasher.hashPassword(password);
        
        System.out.println("=========================================");
        System.out.println("Password: " + password);
        System.out.println("Generated Hash: " + hash);
        System.out.println("=========================================");
        System.out.println("SQL to update database:");
        System.out.println("UPDATE User SET password_hash = '" + hash + "' WHERE username = 'admin';");
        System.out.println("=========================================");
        
        // Verify it works
        boolean verified = PasswordHasher.verifyPassword(password, hash);
        System.out.println("Verification test: " + (verified ? "SUCCESS" : "FAILED"));
    }
}
