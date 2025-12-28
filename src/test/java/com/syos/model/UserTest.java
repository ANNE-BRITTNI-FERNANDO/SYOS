package com.syos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for User model class.
 * Tests constructors, getters, setters, and authentication-related fields.
 */
@DisplayName("User Model Tests")
class UserTest {
    
    private User user;
    
    @BeforeEach
    void setUp() {
        user = new User();
    }
    
    @Test
    @DisplayName("Should create User with default constructor")
    void testDefaultConstructor() {
        assertNotNull(user);
        assertTrue(user.isActive());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should create User with parametrized constructor")
    void testParametrizedConstructor() {
        User newUser = new User("admin", "hashed_pwd", "Admin User", 
                "admin@syos.com", 1);
        
        assertEquals("admin", newUser.getUsername());
        assertEquals("hashed_pwd", newUser.getPassword());
        assertEquals("Admin User", newUser.getFullName());
        assertEquals("admin@syos.com", newUser.getEmail());
        assertEquals(1, newUser.getRoleId());
        assertTrue(newUser.isActive());
    }
    
    @Test
    @DisplayName("Should set and get userId")
    void testUserId() {
        user.setUserId(100);
        assertEquals(100, user.getUserId());
    }
    
    @Test
    @DisplayName("Should set and get username")
    void testUsername() {
        user.setUsername("testuser");
        assertEquals("testuser", user.getUsername());
    }
    
    @Test
    @DisplayName("Should set and get password")
    void testPassword() {
        user.setPassword("hashed_password_123");
        assertEquals("hashed_password_123", user.getPassword());
    }
    
    @Test
    @DisplayName("Should set and get passwordHash")
    void testPasswordHash() {
        user.setPasswordHash("bcrypt_hash_value");
        assertEquals("bcrypt_hash_value", user.getPasswordHash());
        assertEquals("bcrypt_hash_value", user.getPassword());
    }
    
    @Test
    @DisplayName("Should set and get fullName")
    void testFullName() {
        user.setFullName("John Doe Smith");
        assertEquals("John Doe Smith", user.getFullName());
    }
    
    @Test
    @DisplayName("Should set and get email")
    void testEmail() {
        user.setEmail("user@test.com");
        assertEquals("user@test.com", user.getEmail());
    }
    
    @Test
    @DisplayName("Should set and get phoneNumber")
    void testPhoneNumber() {
        user.setPhoneNumber("0771234567");
        assertEquals("0771234567", user.getPhoneNumber());
    }
    
    @Test
    @DisplayName("Should set and get roleId")
    void testRoleId() {
        user.setRoleId(2);
        assertEquals(2, user.getRoleId());
    }
    
    @Test
    @DisplayName("Should set roleId when setRole is called")
    void testSetRole() {
        Role role = new Role();
        role.setRoleId(3);
        
        user.setRole(role);
        assertEquals(3, user.getRoleId());
    }
    
    @Test
    @DisplayName("Should handle null role in setRole")
    void testSetRoleNull() {
        user.setRoleId(5);
        user.setRole(null);
        // RoleId should remain unchanged when null role is set
        assertEquals(5, user.getRoleId());
    }
    
    @Test
    @DisplayName("Should return null from getRole")
    void testGetRole() {
        // getRole returns null (transient field)
        assertNull(user.getRole());
    }
    
    @Test
    @DisplayName("Should set and get isActive")
    void testIsActive() {
        assertTrue(user.isActive());
        
        user.setActive(false);
        assertFalse(user.isActive());
        
        user.setActive(true);
        assertTrue(user.isActive());
    }
    
    @Test
    @DisplayName("Should set and get createdAt")
    void testCreatedAt() {
        LocalDateTime newDate = LocalDateTime.now().minusDays(5);
        user.setCreatedAt(newDate);
        assertEquals(newDate, user.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should set and get updatedAt")
    void testUpdatedAt() {
        LocalDateTime newDate = LocalDateTime.now();
        user.setUpdatedAt(newDate);
        assertEquals(newDate, user.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should set and get lastLogin")
    void testLastLogin() {
        LocalDateTime loginTime = LocalDateTime.now();
        user.setLastLogin(loginTime);
        assertEquals(loginTime, user.getLastLogin());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        user.setUserId(null);
        user.setUsername(null);
        user.setPassword(null);
        user.setFullName(null);
        user.setEmail(null);
        user.setPhoneNumber(null);
        user.setRoleId(null);
        user.setLastLogin(null);
        
        assertNull(user.getUserId());
        assertNull(user.getUsername());
        assertNull(user.getPassword());
        assertNull(user.getFullName());
        assertNull(user.getEmail());
        assertNull(user.getPhoneNumber());
        assertNull(user.getRoleId());
        assertNull(user.getLastLogin());
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        user.setUsername("testuser");
        user.setFullName("Test User");
        
        String toString = user.toString();
        assertNotNull(toString);
    }
}
