package com.syos.service.strategy;

import com.syos.exception.InvalidInputException;
import com.syos.model.Bill;
import com.syos.model.Payment;
import com.syos.model.enums.PaymentMethod;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cash Payment Strategy implementation.
 * Handles cash payments with change calculation.
 * Implements Strategy Pattern.
 */
public class CashPaymentStrategy implements PaymentStrategy {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public Payment processPayment(Bill bill, BigDecimal amountTendered) {
        if (bill == null) {
            throw new InvalidInputException("Bill cannot be null");
        }
        
        if (amountTendered == null || amountTendered.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Amount tendered must be positive");
        }
        
        // Validate amount is sufficient
        if (!validateAmount(bill.getTotalAmount(), amountTendered)) {
            throw new InvalidInputException(
                String.format("Insufficient payment. Bill amount: LKR %.2f, Tendered: LKR %.2f",
                    bill.getTotalAmount(), amountTendered)
            );
        }
        
        // Calculate change
        BigDecimal change = calculateChange(bill.getTotalAmount(), amountTendered);
        
        // Create payment record
        Payment payment = new Payment();
        payment.setBillSerialNo(bill.getBillId());
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setAmountTendered(amountTendered);
        payment.setChangeAmount(change);
        payment.setPaymentTimestamp(LocalDateTime.now());
        
        logger.info("Cash payment processed for bill {}: Tendered LKR {}, Change LKR {}",
                bill.getBillId(), amountTendered, change);
        
        return payment;
    }
    
    @Override
    public boolean validateAmount(BigDecimal billAmount, BigDecimal amountTendered) {
        if (billAmount == null || amountTendered == null) {
            return false;
        }
        
        // For cash, tendered amount must be >= bill amount
        return amountTendered.compareTo(billAmount) >= 0;
    }
    
    @Override
    public BigDecimal calculateChange(BigDecimal billAmount, BigDecimal amountTendered) {
        if (billAmount == null || amountTendered == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal change = amountTendered.subtract(billAmount);
        
        // Change cannot be negative
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        
        return change;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Cash";
    }
    
    @Override
    public boolean requiresChange() {
        return true;
    }
}
