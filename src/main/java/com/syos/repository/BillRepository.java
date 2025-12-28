package com.syos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;

/**
 * Repository interface for Bill entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface BillRepository {
    
    /**
     * Find a bill by its ID.
     * @param billId the bill ID
     * @return Optional containing the bill if found
     */
    Optional<Bill> findById(Integer billId);
    
    /**
     * Generate a new serial number for a bill.
     * @return the generated serial number
     */
    String generateSerialNumber();
    
    /**
     * Create a new bill.
     * @param bill the bill to create
     * @return the created bill with generated serial number
     */
    Bill create(Bill bill);
    
    /**
     * Find a bill by its serial number.
     * @param serialNo the bill serial number
     * @return Optional containing the bill if found
     */
    Optional<Bill> findBySerialNo(Integer serialNo);
    
    /**
     * Find bills by customer ID.
     * @param customerId the customer ID
     * @return list of bills for the customer
     */
    List<Bill> findByCustomer(Integer customerId);
    
    /**
     * Find bills by type.
     * @param billType the bill type
     * @return list of bills of the specified type
     */
    List<Bill> findByType(BillType billType);
    
    /**
     * Find bills by status.
     * @param billStatus the bill status
     * @return list of bills with the specified status
     */
    List<Bill> findByStatus(BillStatus billStatus);
    
    /**
     * Find bills processed by a specific user.
     * @param username the username of the processor
     * @return list of bills processed by the user
     */
    List<Bill> findByProcessedBy(String username);
    
    /**
     * Find bills within a date range.
     * @param startDate the start date
     * @param endDate the end date
     * @return list of bills in the date range
     */
    List<Bill> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Find bills on a specific date.
     * @param date the date
     * @return list of bills on the specified date
     */
    List<Bill> findByDate(LocalDate date);
    
    /**
     * Retrieve all bills.
     * @return list of all bills
     */
    List<Bill> findAll();
    
    /**
     * Save a new bill.
     * @param bill the bill to save
     * @return the saved bill with generated serial number
     */
    Bill save(Bill bill);
    
    /**
     * Update an existing bill.
     * @param bill the bill to update
     * @return the updated bill
     */
    Bill update(Bill bill);
    
    /**
     * Delete a bill by serial number.
     * @param serialNo the bill serial number to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer serialNo);
    
    /**
     * Get total sales amount for a date range.
     * @param startDate the start date
     * @param endDate the end date
     * @return total sales amount
     */
    java.math.BigDecimal getTotalSales(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get count of bills by status.
     * @param billStatus the bill status
     * @return count of bills
     */
    int countByStatus(BillStatus billStatus);
    
    /**
     * Generate next bill serial number.
     * @return the next available serial number
     */
    int generateNextSerialNo();
}
