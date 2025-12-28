package com.syos.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ValidationUtils utility class.
 * Tests all validation methods including null/empty, email, phone, and numeric validations.
 */
@DisplayName("ValidationUtils Tests")
class ValidationUtilsTest {
    
    @Test
    @DisplayName("Should not allow instantiation")
    void testCannotInstantiate() throws Exception {
        Constructor<ValidationUtils> constructor = ValidationUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof UnsupportedOperationException,
                    "Expected UnsupportedOperationException but got " + e.getCause().getClass());
            assertEquals("Utility class cannot be instantiated", e.getCause().getMessage());
        }
    }
    
    // isNullOrEmpty tests
    
    @Test
    @DisplayName("Should return true for null string")
    void testIsNullOrEmpty_Null() {
        assertTrue(ValidationUtils.isNullOrEmpty(null));
    }
    
    @Test
    @DisplayName("Should return true for empty string")
    void testIsNullOrEmpty_Empty() {
        assertTrue(ValidationUtils.isNullOrEmpty(""));
    }
    
    @Test
    @DisplayName("Should return true for whitespace string")
    void testIsNullOrEmpty_Whitespace() {
        assertTrue(ValidationUtils.isNullOrEmpty("   "));
        assertTrue(ValidationUtils.isNullOrEmpty("\t\n"));
    }
    
    @Test
    @DisplayName("Should return false for non-empty string")
    void testIsNullOrEmpty_NonEmpty() {
        assertFalse(ValidationUtils.isNullOrEmpty("test"));
        assertFalse(ValidationUtils.isNullOrEmpty(" test "));
    }
    
    // requireNonEmpty tests
    
    @Test
    @DisplayName("Should throw exception for null value in requireNonEmpty")
    void testRequireNonEmpty_Null() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonEmpty(null, "TestField")
        );
        assertTrue(ex.getMessage().contains("TestField"));
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty value in requireNonEmpty")
    void testRequireNonEmpty_Empty() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonEmpty("", "TestField")
        );
        assertTrue(ex.getMessage().contains("TestField"));
    }
    
    @Test
    @DisplayName("Should not throw exception for valid value in requireNonEmpty")
    void testRequireNonEmpty_Valid() {
        assertDoesNotThrow(() -> ValidationUtils.requireNonEmpty("valid", "TestField"));
    }
    
    // isValidEmail tests
    
    @Test
    @DisplayName("Should return false for null email")
    void testIsValidEmail_Null() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }
    
    @Test
    @DisplayName("Should return false for empty email")
    void testIsValidEmail_Empty() {
        assertFalse(ValidationUtils.isValidEmail(""));
    }
    
    @Test
    @DisplayName("Should return true for valid emails")
    void testIsValidEmail_Valid() {
        assertTrue(ValidationUtils.isValidEmail("test@example.com"));
        assertTrue(ValidationUtils.isValidEmail("user.name@domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("first+last@company.org"));
    }
    
    @Test
    @DisplayName("Should return false for invalid emails")
    void testIsValidEmail_Invalid() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail("user name@example.com"));
    }
    
    // isValidPhone tests
    
    @Test
    @DisplayName("Should return false for null phone")
    void testIsValidPhone_Null() {
        assertFalse(ValidationUtils.isValidPhone(null));
    }
    
    @Test
    @DisplayName("Should return false for empty phone")
    void testIsValidPhone_Empty() {
        assertFalse(ValidationUtils.isValidPhone(""));
    }
    
    @Test
    @DisplayName("Should return true for valid phone numbers")
    void testIsValidPhone_Valid() {
        assertTrue(ValidationUtils.isValidPhone("1234567890"));
        assertTrue(ValidationUtils.isValidPhone("+94771234567"));
        assertTrue(ValidationUtils.isValidPhone("077-123-4567"));
        assertTrue(ValidationUtils.isValidPhone("077 123 4567"));
    }
    
    @Test
    @DisplayName("Should return false for invalid phone numbers")
    void testIsValidPhone_Invalid() {
        assertFalse(ValidationUtils.isValidPhone("123")); // Too short
        assertFalse(ValidationUtils.isValidPhone("12345678901234567890")); // Too long
        assertFalse(ValidationUtils.isValidPhone("abcdefghij"));
    }
    
    // isValidItemCode tests
    
    @Test
    @DisplayName("Should return false for null item code")
    void testIsValidItemCode_Null() {
        assertFalse(ValidationUtils.isValidItemCode(null));
    }
    
    @Test
    @DisplayName("Should return true for valid item codes")
    void testIsValidItemCode_Valid() {
        assertTrue(ValidationUtils.isValidItemCode("GRN001"));
        assertTrue(ValidationUtils.isValidItemCode("BEV999"));
        assertTrue(ValidationUtils.isValidItemCode("SNK123"));
    }
    
    @Test
    @DisplayName("Should return false for invalid item codes")
    void testIsValidItemCode_Invalid() {
        assertFalse(ValidationUtils.isValidItemCode("grn001")); // Lowercase
        assertFalse(ValidationUtils.isValidItemCode("GR001")); // Too short
        assertFalse(ValidationUtils.isValidItemCode("GRNA01")); // Letter in number
        assertFalse(ValidationUtils.isValidItemCode("123456")); // All numbers
    }
    
    // requirePositive Integer tests
    
    @Test
    @DisplayName("Should throw exception for null integer in requirePositive")
    void testRequirePositiveInt_Null() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive((Integer)null, "Quantity")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for zero integer in requirePositive")
    void testRequirePositiveInt_Zero() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive(0, "Quantity")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for negative integer in requirePositive")
    void testRequirePositiveInt_Negative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive(-5, "Quantity")
        );
    }
    
    @Test
    @DisplayName("Should not throw exception for positive integer in requirePositive")
    void testRequirePositiveInt_Valid() {
        assertDoesNotThrow(() -> ValidationUtils.requirePositive(10, "Quantity"));
    }
    
    // requireNonNegative Integer tests
    
    @Test
    @DisplayName("Should throw exception for null integer in requireNonNegative")
    void testRequireNonNegativeInt_Null() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonNegative((Integer)null, "Stock")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for negative integer in requireNonNegative")
    void testRequireNonNegativeInt_Negative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonNegative(-1, "Stock")
        );
    }
    
    @Test
    @DisplayName("Should not throw exception for zero integer in requireNonNegative")
    void testRequireNonNegativeInt_Zero() {
        assertDoesNotThrow(() -> ValidationUtils.requireNonNegative(0, "Stock"));
    }
    
    @Test
    @DisplayName("Should not throw exception for positive integer in requireNonNegative")
    void testRequireNonNegativeInt_Positive() {
        assertDoesNotThrow(() -> ValidationUtils.requireNonNegative(100, "Stock"));
    }
    
    // requirePositive BigDecimal tests
    
    @Test
    @DisplayName("Should throw exception for null BigDecimal in requirePositive")
    void testRequirePositiveBigDecimal_Null() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive((BigDecimal)null, "Price")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for zero BigDecimal in requirePositive")
    void testRequirePositiveBigDecimal_Zero() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive(BigDecimal.ZERO, "Price")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for negative BigDecimal in requirePositive")
    void testRequirePositiveBigDecimal_Negative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requirePositive(new BigDecimal("-10.00"), "Price")
        );
    }
    
    @Test
    @DisplayName("Should not throw exception for positive BigDecimal in requirePositive")
    void testRequirePositiveBigDecimal_Valid() {
        assertDoesNotThrow(() -> ValidationUtils.requirePositive(new BigDecimal("99.99"), "Price"));
    }
    
    // requireNonNegative BigDecimal tests
    
    @Test
    @DisplayName("Should throw exception for null BigDecimal in requireNonNegative")
    void testRequireNonNegativeBigDecimal_Null() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonNegative((BigDecimal)null, "Discount")
        );
    }
    
    @Test
    @DisplayName("Should throw exception for negative BigDecimal in requireNonNegative")
    void testRequireNonNegativeBigDecimal_Negative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireNonNegative(new BigDecimal("-5.00"), "Discount")
        );
    }
    
    @Test
    @DisplayName("Should not throw exception for zero BigDecimal in requireNonNegative")
    void testRequireNonNegativeBigDecimal_Zero() {
        assertDoesNotThrow(() -> ValidationUtils.requireNonNegative(BigDecimal.ZERO, "Discount"));
    }
    
    @Test
    @DisplayName("Should not throw exception for positive BigDecimal in requireNonNegative")
    void testRequireNonNegativeBigDecimal_Positive() {
        assertDoesNotThrow(() -> ValidationUtils.requireNonNegative(new BigDecimal("25.50"), "Discount"));
    }
}
