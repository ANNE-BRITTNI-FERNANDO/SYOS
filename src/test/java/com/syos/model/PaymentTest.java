package com.syos.model;

import com.syos.model.enums.PaymentMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Payment model class.
 * Tests constructors, getters, setters, and payment calculations.
 */
@DisplayName("Payment Model Tests")
class PaymentTest {
    
    private Payment payment;
    
    @BeforeEach
    void setUp() {
        payment = new Payment();
    }
    
    @Test
    @DisplayName("Should create Payment with default constructor")
    void testDefaultConstructor() {
        assertNotNull(payment);
        assertEquals(PaymentMethod.CASH, payment.getPaymentMethod());
        assertEquals(BigDecimal.ZERO, payment.getChangeAmount());
        assertNotNull(payment.getPaymentTimestamp());
    }
    
    @Test
    @DisplayName("Should create Payment with parametrized constructor")
    void testParametrizedConstructor() {
        Payment newPayment = new Payment(100, PaymentMethod.CASH, new BigDecimal("500.00"));
        
        assertEquals(100, newPayment.getBillSerialNo());
        assertEquals(PaymentMethod.CASH, newPayment.getPaymentMethod());
        assertEquals(new BigDecimal("500.00"), newPayment.getAmountTendered());
    }
    
    @Test
    @DisplayName("Should set and get id")
    void testSetId() {
        payment.setId(50);
        assertEquals(50, payment.getId());
    }
    
    @Test
    @DisplayName("Should set and get id using setPaymentId")
    void testSetPaymentId() {
        payment.setPaymentId(75);
        assertEquals(75, payment.getPaymentId());
        assertEquals(75, payment.getId());
    }
    
    @Test
    @DisplayName("Should set and get billSerialNo")
    void testBillSerialNo() {
        payment.setBillSerialNo(200);
        assertEquals(200, payment.getBillSerialNo());
    }
    
    @Test
    @DisplayName("Should set and get paymentMethod")
    void testPaymentMethod() {
        payment.setPaymentMethod(PaymentMethod.CARD);
        assertEquals(PaymentMethod.CARD, payment.getPaymentMethod());
        
        payment.setPaymentMethod(PaymentMethod.ONLINE);
        assertEquals(PaymentMethod.ONLINE, payment.getPaymentMethod());
    }
    
    @Test
    @DisplayName("Should set and get amountPaid")
    void testSetAmountPaid() {
        payment.setAmountPaid(new BigDecimal("300.00"));
        assertEquals(new BigDecimal("300.00"), payment.getAmountPaid());
        assertEquals(new BigDecimal("300.00"), payment.getAmountTendered());
    }
    
    @Test
    @DisplayName("Should set and get amountTendered")
    void testSetAmountTendered() {
        payment.setAmountTendered(new BigDecimal("450.00"));
        assertEquals(new BigDecimal("450.00"), payment.getAmountTendered());
        assertEquals(new BigDecimal("450.00"), payment.getAmountPaid());
    }
    
    @Test
    @DisplayName("Should set and get changeAmount")
    void testChangeAmount() {
        payment.setChangeAmount(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("50.00"), payment.getChangeAmount());
    }
    
    @Test
    @DisplayName("Should set and get paymentTimestamp")
    void testPaymentTimestamp() {
        LocalDateTime timestamp = LocalDateTime.of(2024, 1, 15, 14, 30);
        payment.setPaymentTimestamp(timestamp);
        assertEquals(timestamp, payment.getPaymentTimestamp());
    }
    
    @Test
    @DisplayName("Should calculate change correctly")
    void testCalculateChange() {
        payment.setAmountTendered(new BigDecimal("500.00"));
        payment.calculateChange(new BigDecimal("450.00"));
        assertEquals(new BigDecimal("50.00"), payment.getChangeAmount());
    }
    
    @Test
    @DisplayName("Should calculate zero change when amount equals bill")
    void testCalculateZeroChange() {
        payment.setAmountTendered(new BigDecimal("450.00"));
        payment.calculateChange(new BigDecimal("450.00"));
        assertEquals(new BigDecimal("0.00"), payment.getChangeAmount());
    }
    
    @Test
    @DisplayName("Should throw exception when amount tendered is less than bill amount")
    void testCalculateChangeInsufficientAmount() {
        payment.setAmountTendered(new BigDecimal("400.00"));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> payment.calculateChange(new BigDecimal("450.00"))
        );
        
        assertTrue(exception.getMessage().contains("less than bill amount"));
    }
    
    @Test
    @DisplayName("Should identify cash payment correctly")
    void testIsCashPayment() {
        payment.setPaymentMethod(PaymentMethod.CASH);
        assertTrue(payment.isCashPayment());
        
        payment.setPaymentMethod(PaymentMethod.CARD);
        assertFalse(payment.isCashPayment());
        
        payment.setPaymentMethod(PaymentMethod.ONLINE);
        assertFalse(payment.isCashPayment());
    }
    
    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        payment.setId(null);
        payment.setBillSerialNo(null);
        payment.setAmountTendered(null);
        payment.setChangeAmount(null);
        payment.setPaymentTimestamp(null);
        
        assertNull(payment.getId());
        assertNull(payment.getBillSerialNo());
        assertNull(payment.getAmountTendered());
        assertNull(payment.getChangeAmount());
        assertNull(payment.getPaymentTimestamp());
    }
    
    @Test
    @DisplayName("Should handle toString")
    void testToString() {
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setAmountTendered(new BigDecimal("500.00"));
        
        String toString = payment.toString();
        assertNotNull(toString);
    }
}
