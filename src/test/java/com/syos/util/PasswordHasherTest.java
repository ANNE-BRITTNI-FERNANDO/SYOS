package com.syos.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PasswordHasher utility class.
 * Tests password hashing, verification, and security features.
 */
@DisplayName("PasswordHasher Tests")
class PasswordHasherTest {
    
    @Test
    @DisplayName("Should get singleton instance")
    void testGetInstance() {
        PasswordHasher instance1 = PasswordHasher.getInstance();
        PasswordHasher instance2 = PasswordHasher.getInstance();
        
        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }
    
    // hashPassword tests
    
    @Test
    @DisplayName("Should hash password successfully")
    void testHashPassword() {
        String password = "myPassword123";
        String hash = PasswordHasher.hashPassword(password);
        
        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("$2a$12$")); // BCrypt format with 12 rounds
    }
    
    @Test
    @DisplayName("Should generate different hashes for same password")
    void testHashPassword_DifferentSalts() {
        String password = "samePassword";
        String hash1 = PasswordHasher.hashPassword(password);
        String hash2 = PasswordHasher.hashPassword(password);
        
        assertNotEquals(hash1, hash2); // Different salts
        assertTrue(PasswordHasher.verifyPassword(password, hash1));
        assertTrue(PasswordHasher.verifyPassword(password, hash2));
    }
    
    @Test
    @DisplayName("Should throw exception for null password in hashPassword")
    void testHashPassword_Null() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.hashPassword(null)
        );
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty password in hashPassword")
    void testHashPassword_Empty() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.hashPassword("")
        );
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should hash long passwords")
    void testHashPassword_LongPassword() {
        String longPassword = "a".repeat(100);
        String hash = PasswordHasher.hashPassword(longPassword);
        
        assertNotNull(hash);
        assertTrue(PasswordHasher.verifyPassword(longPassword, hash));
    }
    
    @Test
    @DisplayName("Should hash passwords with special characters")
    void testHashPassword_SpecialCharacters() {
        String password = "P@ssw0rd!#$%^&*()";
        String hash = PasswordHasher.hashPassword(password);
        
        assertNotNull(hash);
        assertTrue(PasswordHasher.verifyPassword(password, hash));
    }
    
    // verifyPassword tests
    
    @Test
    @DisplayName("Should verify correct password")
    void testVerifyPassword_Correct() {
        String password = "correctPassword";
        String hash = PasswordHasher.hashPassword(password);
        
        assertTrue(PasswordHasher.verifyPassword(password, hash));
    }
    
    @Test
    @DisplayName("Should reject incorrect password")
    void testVerifyPassword_Incorrect() {
        String password = "correctPassword";
        String wrongPassword = "wrongPassword";
        String hash = PasswordHasher.hashPassword(password);
        
        assertFalse(PasswordHasher.verifyPassword(wrongPassword, hash));
    }
    
    @Test
    @DisplayName("Should reject password with different case")
    void testVerifyPassword_CaseSensitive() {
        String password = "Password123";
        String hash = PasswordHasher.hashPassword(password);
        
        assertFalse(PasswordHasher.verifyPassword("password123", hash));
        assertFalse(PasswordHasher.verifyPassword("PASSWORD123", hash));
    }
    
    @Test
    @DisplayName("Should throw exception for null plain password in verifyPassword")
    void testVerifyPassword_NullPlain() {
        String hash = PasswordHasher.hashPassword("password");
        
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.verifyPassword(null, hash)
        );
        assertTrue(ex.getMessage().contains("Plain password cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty plain password in verifyPassword")
    void testVerifyPassword_EmptyPlain() {
        String hash = PasswordHasher.hashPassword("password");
        
        assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.verifyPassword("", hash)
        );
    }
    
    @Test
    @DisplayName("Should throw exception for null hash in verifyPassword")
    void testVerifyPassword_NullHash() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.verifyPassword("password", null)
        );
        assertTrue(ex.getMessage().contains("Hashed password cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty hash in verifyPassword")
    void testVerifyPassword_EmptyHash() {
        assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.verifyPassword("password", "")
        );
    }
    
    // needsRehash tests
    
    @Test
    @DisplayName("Should return false for properly hashed password")
    void testNeedsRehash_Valid() {
        String hash = PasswordHasher.hashPassword("password");
        assertFalse(PasswordHasher.needsRehash(hash));
    }
    
    @Test
    @DisplayName("Should return true for null hash")
    void testNeedsRehash_Null() {
        assertTrue(PasswordHasher.needsRehash(null));
    }
    
    @Test
    @DisplayName("Should return true for empty hash")
    void testNeedsRehash_Empty() {
        assertTrue(PasswordHasher.needsRehash(""));
    }
    
    @Test
    @DisplayName("Should return true for invalid hash format")
    void testNeedsRehash_InvalidFormat() {
        assertTrue(PasswordHasher.needsRehash("plaintext"));
        assertTrue(PasswordHasher.needsRehash("$2a$10$invalid")); // Different rounds
    }
    
    @Test
    @DisplayName("Should return true for hash with different log rounds")
    void testNeedsRehash_DifferentRounds() {
        // This would be a hash created with 10 rounds instead of 12
        String oldHash = "$2a$10$abcdefghijklmnopqrstuvwxyz1234567890";
        assertTrue(PasswordHasher.needsRehash(oldHash));
    }
    
    // Instance method tests
    
    @Test
    @DisplayName("Should hash using instance method")
    void testInstanceHash() {
        PasswordHasher hasher = PasswordHasher.getInstance();
        String password = "instancePassword";
        String hash = hasher.hash(password);
        
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$12$"));
    }
    
    @Test
    @DisplayName("Should verify using instance method")
    void testInstanceVerify() {
        PasswordHasher hasher = PasswordHasher.getInstance();
        String password = "instancePassword";
        String hash = hasher.hash(password);
        
        assertTrue(hasher.verify(password, hash));
        assertFalse(hasher.verify("wrongPassword", hash));
    }
    
    // Security tests
    
    @Test
    @DisplayName("Should use BCrypt with 12 rounds")
    void testBCryptRounds() {
        String hash = PasswordHasher.hashPassword("password");
        assertTrue(hash.startsWith("$2a$12$"));
    }
    
    @Test
    @DisplayName("Should handle passwords with unicode characters")
    void testUnicodePasswords() {
        String unicodePassword = "пароль密码🔐";
        String hash = PasswordHasher.hashPassword(unicodePassword);
        
        assertTrue(PasswordHasher.verifyPassword(unicodePassword, hash));
        assertFalse(PasswordHasher.verifyPassword("password", hash));
    }
    
    @Test
    @DisplayName("Should handle very short passwords")
    void testShortPassword() {
        String shortPassword = "ab";
        String hash = PasswordHasher.hashPassword(shortPassword);
        
        assertTrue(PasswordHasher.verifyPassword(shortPassword, hash));
    }
    
    @Test
    @DisplayName("Should handle passwords with whitespace")
    void testPasswordWithWhitespace() {
        String password = "pass word";
        String hash = PasswordHasher.hashPassword(password);
        
        assertTrue(PasswordHasher.verifyPassword("pass word", hash));
        assertFalse(PasswordHasher.verifyPassword("password", hash));
    }
    
    @Test
    @DisplayName("Should verify common password scenarios")
    void testCommonPasswordScenarios() {
        // Admin password
        String adminPassword = "admin123";
        String adminHash = PasswordHasher.hashPassword(adminPassword);
        assertTrue(PasswordHasher.verifyPassword(adminPassword, adminHash));
        
        // User password
        String userPassword = "User@2024!";
        String userHash = PasswordHasher.hashPassword(userPassword);
        assertTrue(PasswordHasher.verifyPassword(userPassword, userHash));
        
        // Complex password
        String complexPassword = "C0mpl3x!P@ssw0rd#2024";
        String complexHash = PasswordHasher.hashPassword(complexPassword);
        assertTrue(PasswordHasher.verifyPassword(complexPassword, complexHash));
    }
}
