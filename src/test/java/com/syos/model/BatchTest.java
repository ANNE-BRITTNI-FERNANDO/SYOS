package com.syos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Batch model class.
 * Tests constructors, getters, setters, and FIFO/expiry management.
 */
@DisplayName("Batch Model Tests")
class BatchTest {
    
    private Batch batch;
    
    @BeforeEach
    void setUp() {
        batch = new Batch();
    }
    
    @Test
    @DisplayName("Should create Batch with default constructor")
    void testDefaultConstructor() {
        assertNotNull(batch);
        assertNotNull(batch.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should create Batch with parametrized constructor")
    void testParametrizedConstructor() {
        LocalDate receivedDate = LocalDate.now();
        BigDecimal buyingPrice = new BigDecimal("100.00");
        
        Batch newBatch = new Batch("ITM001", "BATCH001", 1, 
                receivedDate, buyingPrice, 100);
        
        assertEquals("ITM001", newBatch.getItemCode());
        assertEquals("BATCH001", newBatch.getBatchNumber());
        assertEquals(1, newBatch.getLocationId());
        assertEquals(receivedDate, newBatch.getReceivedDate());
        assertEquals(buyingPrice, newBatch.getBuyingPrice());
        assertEquals(100, newBatch.getQuantity());
        assertEquals(100, newBatch.getInitialQuantity());
    }
    
    @Test
    @DisplayName("Should set and get id")
    void testSetId() {
        batch.setId(50);
        assertEquals(50, batch.getId());
    }
    
    @Test
    @DisplayName("Should set and get id using setBatchId")
    void testSetBatchId() {
        batch.setBatchId(75);
        assertEquals(75, batch.getBatchId());
        assertEquals(75, batch.getId());
    }
    
    @Test
    @DisplayName("Should set and get itemCode")
    void testItemCode() {
        batch.setItemCode("ITM999");
        assertEquals("ITM999", batch.getItemCode());
    }
    
    @Test
    @DisplayName("Should set and get batchNumber")
    void testBatchNumber() {
        batch.setBatchNumber("BATCH2024001");
        assertEquals("BATCH2024001", batch.getBatchNumber());
    }
    
    @Test
    @DisplayName("Should set and get locationId")
    void testLocationId() {
        batch.setLocationId(10);
        assertEquals(10, batch.getLocationId());
    }
    
    @Test
    @DisplayName("Should set and get receivedDate")
    void testReceivedDate() {
        LocalDate received = LocalDate.of(2024, 1, 15);
        batch.setReceivedDate(received);
        assertEquals(received, batch.getReceivedDate());
    }
    
    @Test
    @DisplayName("Should set and get expiryDate")
    void testExpiryDate() {
        LocalDate expiry = LocalDate.of(2024, 12, 31);
        batch.setExpiryDate(expiry);
        assertEquals(expiry, batch.getExpiryDate());
    }
    
    @Test
    @DisplayName("Should set and get buyingPrice")
    void testBuyingPrice() {
        BigDecimal price = new BigDecimal("250.50");
        batch.setBuyingPrice(price);
        assertEquals(price, batch.getBuyingPrice());
    }
    
    @Test
    @DisplayName("Should set and get quantity")
    void testQuantity() {
        batch.setQuantity(200);
        assertEquals(200, batch.getQuantity());
    }
    
    @Test
    @DisplayName("Should set and get quantity using setCurrentStock")
    void testSetCurrentStock() {
        batch.setCurrentStock(150);
        assertEquals(150, batch.getCurrentStock());
        assertEquals(150, batch.getQuantity());
    }
    
    @Test
    @DisplayName("Should set and get initialQuantity")
    void testInitialQuantity() {
        batch.setInitialQuantity(500);
        assertEquals(500, batch.getInitialQuantity());
    }
    
    @Test
    @DisplayName("Should set and get createdAt")
    void testCreatedAt() {
        LocalDateTime created = LocalDateTime.now().minusDays(7);
        batch.setCreatedAt(created);
        assertEquals(created, batch.getCreatedAt());
    }
    
    @Test
    @DisplayName("Should set itemCode when setItem is called")
    void testSetItem() {
        Item item = new Item();
        item.setCode("ITM555");
        
        batch.setItem(item);
        assertEquals("ITM555", batch.getItemCode());
    }
    
    @Test
    @DisplayName("Should handle null item in setItem")
    void testSetItemNull() {
        batch.setItemCode("ITM123");
        batch.setItem(null);
        // ItemCode should remain unchanged when null item is set
        assertEquals("ITM123", batch.getItemCode());
    }
    
    @Test
    @DisplayName("Should return null from getItem")
    void testGetItem() {
        // getItem returns null (transient field)
        assertNull(batch.getItem());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        batch.setId(null);
        batch.setItemCode(null);
        batch.setBatchNumber(null);
        batch.setLocationId(null);
        batch.setReceivedDate(null);
        batch.setExpiryDate(null);
        batch.setBuyingPrice(null);
        batch.setQuantity(null);
        batch.setInitialQuantity(null);
        
        assertNull(batch.getId());
        assertNull(batch.getItemCode());
        assertNull(batch.getBatchNumber());
        assertNull(batch.getLocationId());
        assertNull(batch.getReceivedDate());
        assertNull(batch.getExpiryDate());
        assertNull(batch.getBuyingPrice());
        assertNull(batch.getQuantity());
        assertNull(batch.getInitialQuantity());
    }
    
    @Test
    @DisplayName("Should support FIFO tracking with receivedDate")
    void testFIFOTracking() {
        LocalDate olderDate = LocalDate.of(2024, 1, 1);
        LocalDate newerDate = LocalDate.of(2024, 1, 15);
        
        Batch olderBatch = new Batch("ITM001", "BATCH001", 1, olderDate, 
                new BigDecimal("100.00"), 50);
        Batch newerBatch = new Batch("ITM001", "BATCH002", 1, newerDate, 
                new BigDecimal("100.00"), 50);
        
        assertTrue(olderBatch.getReceivedDate().isBefore(newerBatch.getReceivedDate()));
    }
    
    @Test
    @DisplayName("Should support expiry management")
    void testExpiryManagement() {
        LocalDate futureExpiry = LocalDate.now().plusMonths(6);
        LocalDate pastExpiry = LocalDate.now().minusDays(10);
        
        batch.setExpiryDate(futureExpiry);
        assertTrue(batch.getExpiryDate().isAfter(LocalDate.now()));
        
        batch.setExpiryDate(pastExpiry);
        assertTrue(batch.getExpiryDate().isBefore(LocalDate.now()));
    }
    
    @Test
    @DisplayName("Should track stock depletion")
    void testStockDepletion() {
        batch.setInitialQuantity(100);
        batch.setQuantity(100);
        
        // Simulate stock depletion
        batch.setQuantity(75);
        assertEquals(75, batch.getQuantity());
        assertEquals(100, batch.getInitialQuantity());
        
        batch.setQuantity(0);
        assertEquals(0, batch.getQuantity());
        assertTrue(batch.getQuantity() <= batch.getInitialQuantity());
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        batch.setBatchNumber("BATCH123");
        batch.setItemCode("ITM456");
        
        String toString = batch.toString();
        assertNotNull(toString);
    }
}
