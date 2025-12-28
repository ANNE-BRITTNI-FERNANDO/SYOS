package com.syos.model;

import com.syos.model.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Customer model class.
 * Tests constructors, getters, setters, and customer types.
 */
@DisplayName("Customer Model Tests")
class CustomerTest {
    
    private Customer customer;
    
    @BeforeEach
    void setUp() {
        customer = new Customer();
    }
    
    @Test
    @DisplayName("Should create Customer with default constructor")
    void testDefaultConstructor() {
        assertNotNull(customer);
        assertEquals(CustomerType.WALK_IN, customer.getCustomerType());
        assertNotNull(customer.getRegistrationDate());
        assertNotNull(customer.getUpdatedAt());
        assertTrue(customer.isActive());
    }
    
    @Test
    @DisplayName("Should create Customer with name and type")
    void testParametrizedConstructor() {
        Customer onlineCustomer = new Customer("John Doe", CustomerType.ONLINE);
        
        assertEquals("John Doe", onlineCustomer.getName());
        assertEquals(CustomerType.ONLINE, onlineCustomer.getCustomerType());
        assertTrue(onlineCustomer.isActive());
    }
    
    @Test
    @DisplayName("Should create Customer with full constructor")
    void testFullConstructor() {
        Customer fullCustomer = new Customer(1, "Jane Smith", "jane@test.com", 
                "0771234567", "123 Main St", CustomerType.ONLINE, 
                "janesmith", "hashed_password");
        
        assertEquals(1, fullCustomer.getId());
        assertEquals("Jane Smith", fullCustomer.getName());
        assertEquals("jane@test.com", fullCustomer.getEmail());
        assertEquals("0771234567", fullCustomer.getPhone());
        assertEquals("123 Main St", fullCustomer.getAddress());
        assertEquals(CustomerType.ONLINE, fullCustomer.getCustomerType());
        assertEquals("janesmith", fullCustomer.getUsername());
        assertEquals("hashed_password", fullCustomer.getPassword());
    }
    
    @Test
    @DisplayName("Should set and get id using setId")
    void testSetId() {
        customer.setId(100);
        assertEquals(100, customer.getId());
    }
    
    @Test
    @DisplayName("Should set and get id using setCustomerId")
    void testSetCustomerId() {
        customer.setCustomerId(200);
        assertEquals(200, customer.getCustomerId());
        assertEquals(200, customer.getId());
    }
    
    @Test
    @DisplayName("Should set and get name using setName")
    void testSetName() {
        customer.setName("Alice Brown");
        assertEquals("Alice Brown", customer.getName());
    }
    
    @Test
    @DisplayName("Should set and get name using setFullName")
    void testSetFullName() {
        customer.setFullName("Bob Johnson");
        assertEquals("Bob Johnson", customer.getFullName());
        assertEquals("Bob Johnson", customer.getName());
    }
    
    @Test
    @DisplayName("Should set and get name using setCustomerName")
    void testSetCustomerName() {
        customer.setCustomerName("Charlie White");
        assertEquals("Charlie White", customer.getCustomerName());
        assertEquals("Charlie White", customer.getName());
    }
    
    @Test
    @DisplayName("Should set and get email")
    void testEmail() {
        customer.setEmail("test@example.com");
        assertEquals("test@example.com", customer.getEmail());
    }
    
    @Test
    @DisplayName("Should set and get phone using setPhone")
    void testSetPhone() {
        customer.setPhone("0779876543");
        assertEquals("0779876543", customer.getPhone());
    }
    
    @Test
    @DisplayName("Should set and get phone using setPhoneNumber")
    void testSetPhoneNumber() {
        customer.setPhoneNumber("0771112222");
        assertEquals("0771112222", customer.getPhoneNumber());
        assertEquals("0771112222", customer.getPhone());
    }
    
    @Test
    @DisplayName("Should set and get address")
    void testAddress() {
        customer.setAddress("456 Oak Avenue");
        assertEquals("456 Oak Avenue", customer.getAddress());
    }
    
    @Test
    @DisplayName("Should set and get customerType")
    void testCustomerType() {
        customer.setCustomerType(CustomerType.ONLINE);
        assertEquals(CustomerType.ONLINE, customer.getCustomerType());
        
        customer.setCustomerType(CustomerType.WALK_IN);
        assertEquals(CustomerType.WALK_IN, customer.getCustomerType());
    }
    
    @Test
    @DisplayName("Should set and get username")
    void testUsername() {
        customer.setUsername("testuser123");
        assertEquals("testuser123", customer.getUsername());
    }
    
    @Test
    @DisplayName("Should set and get password")
    void testPassword() {
        customer.setPassword("hashed_password_value");
        assertEquals("hashed_password_value", customer.getPassword());
    }
    
    @Test
    @DisplayName("Should set and get isActive")
    void testIsActive() {
        assertTrue(customer.isActive());
        
        customer.setActive(false);
        assertFalse(customer.isActive());
        
        customer.setActive(true);
        assertTrue(customer.isActive());
    }
    
    @Test
    @DisplayName("Should set and get registrationDate")
    void testRegistrationDate() {
        LocalDateTime newDate = LocalDateTime.now().minusDays(10);
        customer.setRegistrationDate(newDate);
        assertEquals(newDate, customer.getRegistrationDate());
    }
    
    @Test
    @DisplayName("Should set and get updatedAt")
    void testUpdatedAt() {
        LocalDateTime newDate = LocalDateTime.now();
        customer.setUpdatedAt(newDate);
        assertEquals(newDate, customer.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        customer.setId(null);
        customer.setName(null);
        customer.setEmail(null);
        customer.setPhone(null);
        customer.setAddress(null);
        customer.setUsername(null);
        customer.setPassword(null);
        
        assertNull(customer.getId());
        assertNull(customer.getName());
        assertNull(customer.getEmail());
        assertNull(customer.getPhone());
        assertNull(customer.getAddress());
        assertNull(customer.getUsername());
        assertNull(customer.getPassword());
    }
    
    @Test
    @DisplayName("Should differentiate ONLINE and WALK_IN customers")
    void testCustomerTypeDifferentiation() {
        Customer walkInCustomer = new Customer("Walk In Customer", CustomerType.WALK_IN);
        Customer onlineCustomer = new Customer("Online Customer", CustomerType.ONLINE);
        
        assertEquals(CustomerType.WALK_IN, walkInCustomer.getCustomerType());
        assertEquals(CustomerType.ONLINE, onlineCustomer.getCustomerType());
        assertNotEquals(walkInCustomer.getCustomerType(), onlineCustomer.getCustomerType());
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        customer.setName("Test Customer");
        customer.setEmail("test@email.com");
        
        String toString = customer.toString();
        assertNotNull(toString);
    }
}
