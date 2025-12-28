package com.syos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Category model class.
 * Tests constructors, getters, setters, and equals/hashCode.
 */
@DisplayName("Category Model Tests")
class CategoryTest {
    
    private Category category;
    
    @BeforeEach
    void setUp() {
        category = new Category();
    }
    
    @Test
    @DisplayName("Should create Category with default constructor")
    void testDefaultConstructor() {
        assertNotNull(category);
        assertNotNull(category.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should create Category with code and name")
    void testTwoParameterConstructor() {
        Category newCategory = new Category("GRN", "Grains");
        
        assertEquals("GRN", newCategory.getCode());
        assertEquals("Grains", newCategory.getName());
        assertNotNull(newCategory.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should create Category with full constructor")
    void testFullConstructor() {
        Category fullCategory = new Category(1, "BEV", "Beverages", "All drink items");
        
        assertEquals(1, fullCategory.getId());
        assertEquals("BEV", fullCategory.getCode());
        assertEquals("Beverages", fullCategory.getName());
        assertEquals("All drink items", fullCategory.getDescription());
    }
    
    @Test
    @DisplayName("Should set and get id")
    void testSetId() {
        category.setId(10);
        assertEquals(10, category.getId());
    }
    
    @Test
    @DisplayName("Should set and get id using setCategoryId")
    void testSetCategoryId() {
        category.setCategoryId(20);
        assertEquals(20, category.getCategoryId());
        assertEquals(20, category.getId());
    }
    
    @Test
    @DisplayName("Should set and get code")
    void testCode() {
        category.setCode("SNK");
        assertEquals("SNK", category.getCode());
    }
    
    @Test
    @DisplayName("Should set and get name")
    void testName() {
        category.setName("Snacks");
        assertEquals("Snacks", category.getName());
    }
    
    @Test
    @DisplayName("Should set and get description")
    void testDescription() {
        category.setDescription("Packaged snack items");
        assertEquals("Packaged snack items", category.getDescription());
    }
    
    @Test
    @DisplayName("Should set and get createdAt")
    void testCreatedAt() {
        LocalDateTime created = LocalDateTime.of(2024, 1, 1, 10, 0);
        category.setCreatedAt(created);
        assertEquals(created, category.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        category.setId(null);
        category.setCode(null);
        category.setName(null);
        category.setDescription(null);
        
        assertNull(category.getId());
        assertNull(category.getCode());
        assertNull(category.getName());
        assertNull(category.getDescription());
    }
    
    @Test
    @DisplayName("Should handle equals with same id and code")
    void testEqualsWithSameIdAndCode() {
        Category cat1 = new Category(1, "GRN", "Grains", "Grain products");
        Category cat2 = new Category(1, "GRN", "Grains", "Grain products");
        
        assertEquals(cat1, cat2);
        assertEquals(cat1.hashCode(), cat2.hashCode());
    }
    
    @Test
    @DisplayName("Should handle equals with different id")
    void testEqualsWithDifferentId() {
        Category cat1 = new Category(1, "GRN", "Grains", "Grain products");
        Category cat2 = new Category(2, "GRN", "Grains", "Grain products");
        
        assertNotEquals(cat1, cat2);
    }
    
    @Test
    @DisplayName("Should handle equals with different code")
    void testEqualsWithDifferentCode() {
        Category cat1 = new Category(1, "GRN", "Grains", "Grain products");
        Category cat2 = new Category(1, "BEV", "Beverages", "Drinks");
        
        assertNotEquals(cat1, cat2);
    }
    
    @Test
    @DisplayName("Should handle equals with same instance")
    void testEqualsWithSameInstance() {
        assertEquals(category, category);
    }
    
    @Test
    @DisplayName("Should handle equals with null")
    void testEqualsWithNull() {
        assertNotEquals(category, null);
    }
    
    @Test
    @DisplayName("Should handle equals with different class")
    void testEqualsWithDifferentClass() {
        assertNotEquals(category, "Not a Category");
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        category.setCode("TST");
        category.setName("Test Category");
        
        String toString = category.toString();
        assertNotNull(toString);
    }
}
