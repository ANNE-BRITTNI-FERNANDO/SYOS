package com.syos.service;

import com.syos.exception.PaymentException;
import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.Bill;
import com.syos.model.Payment;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.PaymentMethod;
import com.syos.repository.BillRepository;
import com.syos.repository.PaymentRepository;
import com.syos.service.strategy.PaymentStrategy;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for payment processing operations.
 * Handles payment creation and processing using different payment methods.
 * Implements Strategy Pattern for payment processing.
 */
public class PaymentService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final BillingService billingService;
    
    /**
     * Constructor with dependency injection.
     * @param paymentRepository repository for payment data access
     * @param billRepository repository for bill data access
     * @param billingService service for billing operations
     */
    public PaymentService(PaymentRepository paymentRepository, BillRepository billRepository,
                         BillingService billingService) {
        this.paymentRepository = paymentRepository;
        this.billRepository = billRepository;
        this.billingService = billingService;
    }
    
    /**
     * Process a payment using the specified payment strategy.
     * 
     * @param billId bill ID
     * @param paymentStrategy payment strategy (e.g., Cash, Card)
     * @param amountTendered amount tendered by customer
     * @return created payment
     */
    public Payment processPayment(Integer billId, PaymentStrategy paymentStrategy, BigDecimal amountTendered) {
        // Get bill
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill with ID " + billId + " not found"));
        
        // Verify bill is not already paid
        if (bill.getStatus() == BillStatus.PAID) {
            throw new PaymentException("Bill " + bill.getSerialNo() + " is already paid");
        }
        
        // Verify bill is not cancelled
        if (bill.getStatus() == BillStatus.CANCELLED) {
            throw new PaymentException("Cannot process payment for cancelled bill " + bill.getSerialNo());
        }
        
        // Deduct stock for all items in the bill before processing payment
        billingService.deductStockForBill(billId);
        
        // Use strategy to process payment
        Payment payment = paymentStrategy.processPayment(bill, amountTendered);
        
        // Save payment to database
        Payment createdPayment = paymentRepository.create(payment);
        
        // Mark bill as paid
        billingService.markBillAsPaid(billId);
        
        logger.info("Processed {} payment for bill {}. Amount: {}, Change: {}",
                payment.getPaymentMethod(), bill.getSerialNo(),
                payment.getAmountPaid(), payment.getChangeAmount());
        
        return createdPayment;
    }
    
    /**
     * Get payment by ID.
     * 
     * @param paymentId payment ID
     * @return payment
     */
    public Payment getPaymentById(Integer paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment with ID " + paymentId + " not found"));
    }
    
    /**
     * Get payments for a bill.
     * 
     * @param billId bill ID
     * @return list of payments (typically one, but could be multiple for partial payments)
     */
    public List<Payment> getPaymentsByBill(Integer billId) {
        Optional<Payment> payment = paymentRepository.findByBillId(billId);
        return payment.map(List::of).orElse(List.of());
    }
    
    /**
     * Get payments by payment method.
     * 
     * @param paymentMethod payment method
     * @return list of payments
     */
    public List<Payment> getPaymentsByMethod(PaymentMethod paymentMethod) {
        return paymentRepository.findByPaymentMethod(paymentMethod);
    }
    
    /**
     * Get payments within a date range.
     * 
     * @param startDate start date
     * @param endDate end date
     * @return list of payments
     */
    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return paymentRepository.findByDateRange(startDate, endDate);
    }
    
    /**
     * Calculate total payments for a date range.
     * 
     * @param startDate start date
     * @param endDate end date
     * @return total payment amount
     */
    public BigDecimal getTotalPayments(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return paymentRepository.getTotalByDateRange(startDate, endDate);
    }
    
    /**
     * Calculate total payments by payment method for a date range.
     * 
     * @param paymentMethod payment method
     * @param startDate start date
     * @param endDate end date
     * @return total payment amount for that method
     */
    public BigDecimal getTotalPaymentsByMethod(PaymentMethod paymentMethod, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return paymentRepository.getTotalByPaymentMethod(paymentMethod, startDate, endDate);
    }
    
    /**
     * Get all payments.
     * 
     * @return list of all payments
     */
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    /**
     * Validate date range.
     */
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start date and end date must be specified");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
    }
}
