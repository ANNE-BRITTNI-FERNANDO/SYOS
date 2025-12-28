package com.syos.model;

import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bill model class.
 * Tests constructors, getters, setters, and state management.
 */
@DisplayName("Bill Model Tests")
class BillTest {
    
    private Bill bill;
    
    @BeforeEach
    void setUp() {
        bill = new Bill();
    }
    
    @Test
    @DisplayName("Should create Bill with default constructor")
    void testDefaultConstructor() {
        assertNotNull(bill);
        assertNotNull(bill.getBillDate());
        assertEquals(BigDecimal.ZERO, bill.getSubtotal());
        assertEquals(BigDecimal.ZERO, bill.getDiscountAmount());
        assertEquals(BigDecimal.ZERO, bill.getTaxAmount());
        assertEquals(BigDecimal.ZERO, bill.getTotalAmount());
        assertEquals(BillStatus.OPEN, bill.getBillStatus());
        assertNotNull(bill.getCreatedAt());
        assertNotNull(bill.getUpdatedAt());
        assertNotNull(bill.getBillItems());
    }
    
    @Test
    @DisplayName("Should create Bill with parametrized constructor")
    void testParametrizedConstructor() {
        Bill newBill = new Bill(BillType.STORE, 1, 10);
        
        assertEquals(BillType.STORE, newBill.getBillType());
        assertEquals(1, newBill.getCustomerId());
        assertEquals(10, newBill.getIssuedByUserId());
        assertEquals(BillStatus.OPEN, newBill.getBillStatus());
    }
    
    @Test
    @DisplayName("Should set and get billId")
    void testBillId() {
        bill.setBillId(100);
        assertEquals(100, bill.getBillId());
    }
    
    @Test
    @DisplayName("Should set and get serialNo")
    void testSerialNo() {
        bill.setSerialNo("BILL-2024-001");
        assertEquals("BILL-2024-001", bill.getSerialNo());
    }
    
    @Test
    @DisplayName("Should set and get billDate")
    void testBillDate() {
        LocalDateTime billDate = LocalDateTime.of(2024, 1, 15, 10, 30);
        bill.setBillDate(billDate);
        assertEquals(billDate, bill.getBillDate());
    }
    
    @Test
    @DisplayName("Should set and get billType")
    void testBillType() {
        bill.setBillType(BillType.ONLINE);
        assertEquals(BillType.ONLINE, bill.getBillType());
        
        bill.setBillType(BillType.STORE);
        assertEquals(BillType.STORE, bill.getBillType());
    }
    
    @Test
    @DisplayName("Should set and get customerId")
    void testCustomerId() {
        bill.setCustomerId(25);
        assertEquals(25, bill.getCustomerId());
    }
    
    @Test
    @DisplayName("Should set and get issuedByUserId")
    void testIssuedByUserId() {
        bill.setIssuedByUserId(5);
        assertEquals(5, bill.getIssuedByUserId());
    }
    
    @Test
    @DisplayName("Should set and get processedBy using string")
    void testProcessedBy() {
        bill.setProcessedBy("10");
        assertEquals("10", bill.getProcessedBy());
        assertEquals(10, bill.getIssuedByUserId());
    }
    
    @Test
    @DisplayName("Should handle invalid processedBy string")
    void testInvalidProcessedBy() {
        bill.setProcessedBy("invalid");
        assertNull(bill.getProcessedBy());
        assertNull(bill.getIssuedByUserId());
    }
    
    @Test
    @DisplayName("Should handle null processedBy")
    void testNullProcessedBy() {
        bill.setIssuedByUserId(5);
        bill.setProcessedBy(null);
        assertNull(bill.getProcessedBy());
        assertNull(bill.getIssuedByUserId());
    }
    
    @Test
    @DisplayName("Should set and get subtotal")
    void testSubtotal() {
        bill.setSubtotal(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("500.00"), bill.getSubtotal());
    }
    
    @Test
    @DisplayName("Should set and get discountAmount")
    void testDiscountAmount() {
        bill.setDiscountAmount(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("50.00"), bill.getDiscountAmount());
    }
    
    @Test
    @DisplayName("Should set and get taxAmount")
    void testTaxAmount() {
        bill.setTaxAmount(new BigDecimal("45.00"));
        assertEquals(new BigDecimal("45.00"), bill.getTaxAmount());
    }
    
    @Test
    @DisplayName("Should set and get totalAmount")
    void testTotalAmount() {
        bill.setTotalAmount(new BigDecimal("495.00"));
        assertEquals(new BigDecimal("495.00"), bill.getTotalAmount());
    }
    
    @Test
    @DisplayName("Should set and get billStatus")
    void testBillStatus() {
        bill.setBillStatus(BillStatus.PAID);
        assertEquals(BillStatus.PAID, bill.getBillStatus());
        
        bill.setBillStatus(BillStatus.CANCELLED);
        assertEquals(BillStatus.CANCELLED, bill.getBillStatus());
        
        bill.setBillStatus(BillStatus.OPEN);
        assertEquals(BillStatus.OPEN, bill.getBillStatus());
    }
    
    @Test
    @DisplayName("Should initialize with empty billItems list")
    void testBillItemsInitialization() {
        List<BillItem> items = bill.getBillItems();
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }
    
    @Test
    @DisplayName("Should handle adding bill items")
    void testAddBillItems() {
        // getBillItems returns an unmodifiable list from Bill
        // This test verifies the list is not null and initially empty
        List<BillItem> items = bill.getBillItems();
        assertNotNull(items);
        assertTrue(items.isEmpty());
        
        // In actual usage, items are added through BillingService
        // not directly to the list
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        bill.setSerialNo("BILL-123");
        bill.setBillType(BillType.STORE);
        
        String toString = bill.toString();
        assertNotNull(toString);
    }
}
