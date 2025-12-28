package com.syos.service.strategy;

import com.syos.exception.InvalidInputException;
import com.syos.model.Bill;
import com.syos.model.Payment;
import com.syos.model.enums.PaymentMethod;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Card Payment Strategy implementation.
 * Handles card payments (exact amount, no change).
 * Implements Strategy Pattern.
 * Future enhancement: Can integrate with actual payment gateway.
 */
public class CardPaymentStrategy implements PaymentStrategy {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public Payment processPayment(Bill bill, BigDecimal amountTendered) {
        if (bill == null) {
            throw new InvalidInputException("Bill cannot be null");
        }
        
        if (amountTendered == null || amountTendered.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Amount tendered must be positive");
        }
        
        // For card payments, amount should match exactly (or be ignored and use bill total)
        BigDecimal paymentAmount = bill.getTotalAmount();
        
        // Validate amount matches bill total (with small tolerance for rounding)
        if (!validateAmount(bill.getTotalAmount(), amountTendered)) {
            logger.warn("Card payment amount mismatch. Using bill total amount.");
        }
        
        // Create payment record (no change for card payments)
        Payment payment = new Payment();
        payment.setBillSerialNo(bill.getBillId());
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setAmountTendered(paymentAmount); // Use exact bill amount
        payment.setChangeAmount(BigDecimal.ZERO); // No change for card
        payment.setPaymentTimestamp(LocalDateTime.now());
        
        logger.info("Card payment processed for bill {}: Amount LKR {}",
                bill.getBillId(), paymentAmount);
        
        // Future: Call payment gateway API here
        // boolean gatewaySuccess = paymentGateway.processCardPayment(paymentAmount);
        
        return payment;
    }
    
    @Override
    public boolean validateAmount(BigDecimal billAmount, BigDecimal amountTendered) {
        if (billAmount == null || amountTendered == null) {
            return false;
        }
        
        // For card, we expect exact amount (with tolerance of 0.01 for rounding)
        BigDecimal difference = amountTendered.subtract(billAmount).abs();
        BigDecimal tolerance = new BigDecimal("0.01");
        
        return difference.compareTo(tolerance) <= 0;
    }
    
    @Override
    public BigDecimal calculateChange(BigDecimal billAmount, BigDecimal amountTendered) {
        // Card payments don't have change
        return BigDecimal.ZERO;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Card";
    }
    
    @Override
    public boolean requiresChange() {
        return false;
    }
}
