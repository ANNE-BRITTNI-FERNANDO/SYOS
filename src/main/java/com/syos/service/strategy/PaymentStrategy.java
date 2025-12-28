package com.syos.service.strategy;

import com.syos.model.Bill;
import com.syos.model.Payment;

import java.math.BigDecimal;

/**
 * Strategy interface for processing different payment methods.
 * Implements Strategy Pattern - allows different payment processing algorithms.
 * This demonstrates Open/Closed Principle - new payment methods can be added without modifying existing code.
 * Future: Can be extended with CardPaymentStrategy, OnlinePaymentStrategy, etc.
 */
public interface PaymentStrategy {
    
    /**
     * Process payment for a bill.
     * 
     * @param bill the bill to process payment for
     * @param amountTendered the amount tendered by customer
     * @return Payment object with transaction details
     */
    Payment processPayment(Bill bill, BigDecimal amountTendered);
    
    /**
     * Validate if the tendered amount is sufficient.
     * 
     * @param billAmount the total bill amount
     * @param amountTendered the amount tendered
     * @return true if amount is sufficient
     */
    boolean validateAmount(BigDecimal billAmount, BigDecimal amountTendered);
    
    /**
     * Calculate change to be returned.
     * 
     * @param billAmount the total bill amount
     * @param amountTendered the amount tendered
     * @return change amount
     */
    BigDecimal calculateChange(BigDecimal billAmount, BigDecimal amountTendered);
    
    /**
     * Get the payment method name.
     * @return payment method name
     */
    String getPaymentMethodName();
    
    /**
     * Check if this payment method requires change calculation.
     * @return true if change is applicable
     */
    boolean requiresChange();
}
