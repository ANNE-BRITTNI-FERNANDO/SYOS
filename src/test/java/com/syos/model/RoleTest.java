package com.syos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Role model class.
 * Tests constructors, getters, setters, and permissions management.
 */
@DisplayName("Role Model Tests")
class RoleTest {
    
    private Role role;
    
    @BeforeEach
    void setUp() {
        role = new Role();
    }
    
    @Test
    @DisplayName("Should create Role with default constructor")
    void testDefaultConstructor() {
        assertNotNull(role);
        assertNotNull(role.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should create Role with name and permissions")
    void testTwoParameterConstructor() {
        Role newRole = new Role("ADMIN", "CREATE,READ,UPDATE,DELETE");
        
        assertEquals("ADMIN", newRole.getName());
        assertEquals("CREATE,READ,UPDATE,DELETE", newRole.getPermissions());
        assertNotNull(newRole.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should create Role with full constructor")
    void testFullConstructor() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 1, 10, 0);
        Role fullRole = new Role(1, "CASHIER", "CREATE,READ", created);
        
        assertEquals(1, fullRole.getId());
        assertEquals("CASHIER", fullRole.getName());
        assertEquals("CREATE,READ", fullRole.getPermissions());
        assertEquals(created, fullRole.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should set and get id")
    void testSetId() {
        role.setId(5);
        assertEquals(5, role.getId());
    }
    
    @Test
    @DisplayName("Should set and get id using setRoleId")
    void testSetRoleId() {
        role.setRoleId(10);
        assertEquals(10, role.getRoleId());
        assertEquals(10, role.getId());
    }
    
    @Test
    @DisplayName("Should set and get name using setName")
    void testSetName() {
        role.setName("MANAGER");
        assertEquals("MANAGER", role.getName());
    }
    
    @Test
    @DisplayName("Should set and get name using setRoleName")
    void testSetRoleName() {
        role.setRoleName("SUPERVISOR");
        assertEquals("SUPERVISOR", role.getRoleName());
        assertEquals("SUPERVISOR", role.getName());
    }
    
    @Test
    @DisplayName("Should set and get permissions")
    void testPermissions() {
        role.setPermissions("READ,UPDATE");
        assertEquals("READ,UPDATE", role.getPermissions());
    }
    
    @Test
    @DisplayName("Should set and get createdAt")
    void testCreatedAt() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 15, 9, 30);
        role.setCreatedAt(created);
        assertEquals(created, role.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should handle comma-separated permissions")
    void testMultiplePermissions() {
        role.setPermissions("CREATE,READ,UPDATE,DELETE,MANAGE_USERS,GENERATE_REPORTS");
        assertTrue(role.getPermissions().contains("CREATE"));
        assertTrue(role.getPermissions().contains("READ"));
        assertTrue(role.getPermissions().contains("UPDATE"));
        assertTrue(role.getPermissions().contains("DELETE"));
        assertTrue(role.getPermissions().contains("MANAGE_USERS"));
        assertTrue(role.getPermissions().contains("GENERATE_REPORTS"));
    }
    
    @Test
    @DisplayName("Should handle single permission")
    void testSinglePermission() {
        role.setPermissions("READ");
        assertEquals("READ", role.getPermissions());
    }
    
    @Test
    @DisplayName("Should handle empty permissions")
    void testEmptyPermissions() {
        role.setPermissions("");
        assertEquals("", role.getPermissions());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        role.setId(null);
        role.setName(null);
        role.setPermissions(null);
        role.setCreatedAt(null);
        
        assertNull(role.getId());
        assertNull(role.getName());
        assertNull(role.getPermissions());
        assertNull(role.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should support common role types")
    void testCommonRoleTypes() {
        Role admin = new Role("ADMIN", "ALL");
        Role cashier = new Role("CASHIER", "CREATE_BILL,PROCESS_PAYMENT");
        Role manager = new Role("MANAGER", "CREATE,READ,UPDATE,GENERATE_REPORTS");
        
        assertEquals("ADMIN", admin.getName());
        assertEquals("CASHIER", cashier.getName());
        assertEquals("MANAGER", manager.getName());
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        role.setName("TEST_ROLE");
        role.setPermissions("READ,WRITE");
        
        String toString = role.toString();
        assertNotNull(toString);
    }
}
