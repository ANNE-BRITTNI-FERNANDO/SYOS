package com.syos.util;

import com.syos.exception.ValidationException;
import java.util.regex.Pattern;

/**
 * Utility class for validation operations.
 * 
 * <p>This class provides static methods for validating common data types
 * and formats, throwing ValidationException when validation fails.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Handles only validation logic</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Validator {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[0-9]{10,15}$"
    );
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private Validator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Validates that an object is not null.
     * 
     * @param obj the object to validate
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the object is null
     */
    public static void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ValidationException(fieldName + " cannot be null");
        }
    }
    
    /**
     * Validates that a string is not null or empty.
     * 
     * @param str the string to validate
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the string is null or empty
     */
    public static void validateNotEmpty(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be null or empty");
        }
    }
    
    /**
     * Validates email format.
     * 
     * @param email the email to validate
     * @throws ValidationException if the email format is invalid
     */
    public static void validateEmail(String email) {
        validateNotEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }
    
    /**
     * Validates phone number format.
     * 
     * @param phone the phone number to validate
     * @throws ValidationException if the phone format is invalid
     */
    public static void validatePhoneNumber(String phone) {
        validateNotEmpty(phone, "Phone number");
        String cleanPhone = phone.replaceAll("[\\s-()]", "");
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            throw new ValidationException("Invalid phone number format: " + phone);
        }
    }
    
    /**
     * Validates that a number is positive.
     * 
     * @param num the number to validate
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the number is null or not positive
     */
    public static void validatePositive(Number num, String fieldName) {
        validateNotNull(num, fieldName);
        if (num.doubleValue() <= 0) {
            throw new ValidationException(fieldName + " must be positive");
        }
    }
    
    /**
     * Validates that a string meets minimum length requirement.
     * 
     * @param str the string to validate
     * @param minLength the minimum length required
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the string is too short
     */
    public static void validateMinLength(String str, int minLength, String fieldName) {
        validateNotEmpty(str, fieldName);
        if (str.length() < minLength) {
            throw new ValidationException(
                fieldName + " must be at least " + minLength + " characters long"
            );
        }
    }
    
    /**
     * Checks if a string is valid (not null or empty).
     * 
     * @param str the string to check
     * @return true if the string is valid, false otherwise
     */
    public static boolean isValidString(String str) {
        return str != null && !str.trim().isEmpty();
    }
    
    /**
     * Checks if an email is valid.
     * 
     * @param email the email to check
     * @return true if the email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Checks if a phone number is valid.
     * 
     * @param phone the phone number to check
     * @return true if the phone number is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s-()]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }
}
