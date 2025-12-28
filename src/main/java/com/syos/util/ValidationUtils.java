package com.syos.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utility class for input validation.
 * 
 * <p>This class provides reusable validation methods for common input types,
 * promoting DRY principle and centralized validation logic.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Handles only input validation</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class ValidationUtils {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern ITEM_CODE_PATTERN = 
        Pattern.compile("^[A-Z]{3}\\d{3}$");
    
    /**
     * Private constructor to prevent instantiation.
     */
    private ValidationUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Checks if a string is null or empty.
     * 
     * @param value the string to check
     * @return true if null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * Validates a string is not null or empty.
     * 
     * @param value the string to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if validation fails
     */
    public static void requireNonEmpty(String value, String fieldName) {
        if (isNullOrEmpty(value)) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }
    
    /**
     * Validates an email address format.
     * 
     * @param email the email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validates a phone number format.
     * 
     * @param phone the phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.replace("-", "").replace(" ", "")).matches();
    }
    
    /**
     * Validates an item code format (CategoryCode + Number).
     * 
     * @param itemCode the item code to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidItemCode(String itemCode) {
        if (isNullOrEmpty(itemCode)) {
            return false;
        }
        return ITEM_CODE_PATTERN.matcher(itemCode).matches();
    }
    
    /**
     * Validates a positive integer.
     * 
     * @param value the value to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if not positive
     */
    public static void requirePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }
    
    /**
     * Validates a non-negative integer.
     * 
     * @param value the value to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if negative
     */
    public static void requireNonNegative(Integer value, String fieldName) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
    }
    
    /**
     * Validates a positive BigDecimal.
     * 
     * @param value the value to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if not positive
     */
    public static void requirePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }
    
    /**
     * Validates a non-negative BigDecimal.
     * 
     * @param value the value to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if negative
     */
    public static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
    }
    
    /**
     * Validates an object is not null.
     * 
     * @param value the object to validate
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if null
     */
    public static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
    }
    
    /**
     * Validates a string length is within bounds.
     * 
     * @param value the string to validate
     * @param minLength minimum length
     * @param maxLength maximum length
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if out of bounds
     */
    public static void requireLength(String value, int minLength, int maxLength, 
                                    String fieldName) {
        requireNonEmpty(value, fieldName);
        int length = value.trim().length();
        if (length < minLength || length > maxLength) {
            throw new IllegalArgumentException(
                String.format("%s must be between %d and %d characters", 
                    fieldName, minLength, maxLength));
        }
    }
    
    /**
     * Validates a value is within a numeric range.
     * 
     * @param value the value to validate
     * @param min minimum value
     * @param max maximum value
     * @param fieldName the field name for error messages
     * @throws IllegalArgumentException if out of range
     */
    public static void requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                String.format("%s must be between %d and %d", fieldName, min, max));
        }
    }
}
