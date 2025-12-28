package com.syos.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.syos.model.Payment;
import com.syos.model.enums.PaymentMethod;

/**
 * Repository interface for Payment entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface PaymentRepository {
    
    /**
     * Create a new payment.
     * @param payment the payment to create
     * @return the created payment with generated ID
     */
    Payment create(Payment payment);
    
    /**
     * Find payment by bill ID.
     * @param billId the bill ID
     * @return Optional containing the payment if found
     */
    Optional<Payment> findByBillId(Integer billId);
    
    /**
     * Find a payment by its ID.
     * @param paymentId the payment ID
     * @return Optional containing the payment if found
     */
    Optional<Payment> findById(Integer paymentId);
    
    /**
     * Find payment by bill serial number.
     * @param billSerialNo the bill serial number
     * @return Optional containing the payment if found
     */
    Optional<Payment> findByBillSerialNo(Integer billSerialNo);
    
    /**
     * Find payments by payment method.
     * @param paymentMethod the payment method
     * @return list of payments with the specified method
     */
    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);
    
    /**
     * Find payments within a date range.
     * @param startDate the start date
     * @param endDate the end date
     * @return list of payments in the date range
     */
    List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    BigDecimal getTotalByDateRange(LocalDate startDate, LocalDate endDate);
    
    BigDecimal getTotalByPaymentMethod(com.syos.model.enums.PaymentMethod paymentMethod, LocalDate startDate, LocalDate endDate);
    
    /**
     * Find payments on a specific date.
     * @param date the date
     * @return list of payments on the specified date
     */
    List<Payment> findByDate(LocalDate date);
    
    /**
     * Retrieve all payments.
     * @return list of all payments
     */
    List<Payment> findAll();
    
    /**
     * Save a new payment.
     * @param payment the payment to save
     * @return the saved payment with generated ID
     */
    Payment save(Payment payment);
    
    /**
     * Update an existing payment.
     * @param payment the payment to update
     * @return the updated payment
     */
    Payment update(Payment payment);
    
    /**
     * Delete a payment by ID.
     * @param paymentId the payment ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer paymentId);
    
    /**
     * Get total payment amount for a date range.
     * @param startDate the start date
     * @param endDate the end date
     * @return total payment amount
     */
    java.math.BigDecimal getTotalPayments(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get total payment amount by payment method.
     * @param paymentMethod the payment method
     * @param startDate the start date
     * @param endDate the end date
     * @return total payment amount for the method
     */
    java.math.BigDecimal getTotalByMethod(PaymentMethod paymentMethod, LocalDate startDate, LocalDate endDate);
}
