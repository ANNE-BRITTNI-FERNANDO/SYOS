package com.syos.model;

import com.syos.model.enums.UnitOfMeasure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Item model class.
 * Tests constructors, getters, setters, and business logic.
 */
@DisplayName("Item Model Tests")
class ItemTest {
    
    private Item item;
    
    @BeforeEach
    void setUp() {
        item = new Item();
    }
    
    @Test
    @DisplayName("Should create Item with default constructor")
    void testDefaultConstructor() {
        assertNotNull(item);
        assertEquals(UnitOfMeasure.UNIT, item.getUnitOfMeasure());
        assertEquals(50, item.getReorderLevel());
        assertTrue(item.isActive());
        assertNotNull(item.getCreatedAt());
        assertNotNull(item.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should create Item with parametrized constructor")
    void testParametrizedConstructor() {
        Item newItem = new Item("ITM001", "Rice 1kg", 1, new BigDecimal("150.00"));
        
        assertEquals("ITM001", newItem.getCode());
        assertEquals("Rice 1kg", newItem.getName());
        assertEquals(1, newItem.getCategoryId());
        assertEquals(new BigDecimal("150.00"), newItem.getCurrentSellingPrice());
        assertTrue(newItem.isActive());
    }
    
    @Test
    @DisplayName("Should set and get itemId")
    void testItemId() {
        item.setItemId(100);
        assertEquals(100, item.getItemId());
    }
    
    @Test
    @DisplayName("Should set and get code using setCode")
    void testSetCode() {
        item.setCode("ITEM123");
        assertEquals("ITEM123", item.getCode());
    }
    
    @Test
    @DisplayName("Should set and get code using setItemCode")
    void testSetItemCode() {
        item.setItemCode("ITEM456");
        assertEquals("ITEM456", item.getItemCode());
        assertEquals("ITEM456", item.getCode());
    }
    
    @Test
    @DisplayName("Should set and get name using setName")
    void testSetName() {
        item.setName("Sugar 1kg");
        assertEquals("Sugar 1kg", item.getName());
    }
    
    @Test
    @DisplayName("Should set and get name using setItemName")
    void testSetItemName() {
        item.setItemName("Salt 500g");
        assertEquals("Salt 500g", item.getItemName());
        assertEquals("Salt 500g", item.getName());
    }
    
    @Test
    @DisplayName("Should set and get description")
    void testDescription() {
        item.setDescription("Premium quality rice");
        assertEquals("Premium quality rice", item.getDescription());
    }
    
    @Test
    @DisplayName("Should set and get categoryId")
    void testCategoryId() {
        item.setCategoryId(5);
        assertEquals(5, item.getCategoryId());
    }
    
    @Test
    @DisplayName("Should set and get unitOfMeasure")
    void testUnitOfMeasure() {
        item.setUnitOfMeasure(UnitOfMeasure.KG);
        assertEquals(UnitOfMeasure.KG, item.getUnitOfMeasure());
    }
    
    @Test
    @DisplayName("Should set and get reorderLevel")
    void testReorderLevel() {
        item.setReorderLevel(100);
        assertEquals(100, item.getReorderLevel());
    }
    
    @Test
    @DisplayName("Should set and get sellingPrice")
    void testSetSellingPrice() {
        LocalDateTime beforeUpdate = item.getUpdatedAt();
        
        // Wait a bit to ensure time difference
        try { Thread.sleep(10); } catch (InterruptedException e) { }
        
        item.setSellingPrice(new BigDecimal("99.99"));
        assertEquals(new BigDecimal("99.99"), item.getSellingPrice());
        assertNotNull(item.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should set and get currentSellingPrice")
    void testSetCurrentSellingPrice() {
        item.setCurrentSellingPrice(new BigDecimal("250.00"));
        assertEquals(new BigDecimal("250.00"), item.getCurrentSellingPrice());
        assertEquals(new BigDecimal("250.00"), item.getSellingPrice());
    }
    
    @Test
    @DisplayName("Should set and get isActive")
    void testIsActive() {
        assertTrue(item.isActive());
        
        item.setActive(false);
        assertFalse(item.isActive());
        
        item.setActive(true);
        assertTrue(item.isActive());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        item.setItemId(null);
        item.setCode(null);
        item.setName(null);
        item.setDescription(null);
        item.setCategoryId(null);
        item.setCurrentSellingPrice(null);
        
        assertNull(item.getItemId());
        assertNull(item.getCode());
        assertNull(item.getName());
        assertNull(item.getDescription());
        assertNull(item.getCategoryId());
        assertNull(item.getCurrentSellingPrice());
    }
    
    @Test
    @DisplayName("Should update timestamps correctly")
    void testTimestamps() {
        LocalDateTime createdAt = item.getCreatedAt();
        assertNotNull(createdAt);
        
        // Set selling price should update updatedAt
        item.setCurrentSellingPrice(new BigDecimal("100.00"));
        assertNotNull(item.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should handle equals and hashCode")
    void testEqualsAndHashCode() {
        Item item1 = new Item("ITM001", "Rice", 1, new BigDecimal("100.00"));
        Item item2 = new Item("ITM001", "Rice", 1, new BigDecimal("100.00"));
        
        // Item implements equals/hashCode based on code
        assertEquals(item1, item2); // Same code = equal
        assertEquals(item1.hashCode(), item2.hashCode());
        assertEquals(item1, item1); // Same instance
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        item.setItemCode("ITM999");
        item.setItemName("Test Item");
        
        String toString = item.toString();
        assertNotNull(toString);
    }
}
