package com.syos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.syos.model.Batch;

/**
 * Repository interface for Batch entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface BatchRepository {
    
    /**
     * Find batches with stock for an item.
     * @param itemId the item ID (code)
     * @return list of batches with available stock
     */
    List<Batch> findByItemIdWithStock(String itemId);
    
    /**
     * Deduct stock from a batch.
     * @param batchId the batch ID
     * @param quantity the quantity to deduct
     * @return true if successful
     */
    boolean deductStock(Integer batchId, int quantity);
    
    /**
     * Find batches expiring before a date.
     * @param expiryDate the expiry date
     * @return list of batches expiring before the date
     */
    List<Batch> findExpiringBefore(LocalDate expiryDate);
    
    /**
     * Find a batch by its ID.
     * @param batchId the batch ID
     * @return Optional containing the batch if found
     */
    Optional<Batch> findById(Integer batchId);
    
    /**
     * Find batches by item code.
     * @param itemCode the item code
     * @return list of batches for the item
     */
    List<Batch> findByItemCode(String itemCode);
    
    /**
     * Find batches by location ID.
     * @param locationId the location ID
     * @return list of batches at the location
     */
    List<Batch> findByLocation(Integer locationId);
    
    /**
     * Find available batches for an item (FIFO order).
     * @param itemCode the item code
     * @return list of available batches ordered by received date
     */
    List<Batch> findAvailableBatchesFIFO(String itemCode);
    
    /**
     * Find available batches for an item (expiry-based order).
     * @param itemCode the item code
     * @return list of available batches ordered by expiry date
     */
    List<Batch> findAvailableBatchesByExpiry(String itemCode);
    
    /**
     * Find expired batches.
     * @return list of expired batches
     */
    List<Batch> findExpiredBatches();
    
    /**
     * Find batches expiring soon.
     * @param days the number of days to check
     * @return list of batches expiring within specified days
     */
    List<Batch> findExpiringSoon(int days);
    
    /**
     * Find batches by batch number.
     * @param batchNumber the batch number
     * @return list of batches with the specified batch number
     */
    List<Batch> findByBatchNumber(String batchNumber);
    
    /**
     * Retrieve all batches.
     * @return list of all batches
     */
    List<Batch> findAll();
    
    /**
     * Save a new batch.
     * @param batch the batch to save
     * @return the saved batch with generated ID
     */
    Batch save(Batch batch);
    
    /**
     * Update an existing batch.
     * @param batch the batch to update
     * @return the updated batch
     */
    Batch update(Batch batch);
    
    /**
     * Delete a batch by ID.
     * @param batchId the batch ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer batchId);
    
    /**
     * Get total available stock for an item across all batches.
     * @param itemCode the item code
     * @return total available quantity
     */
    int getTotalStock(String itemCode);
    
    /**
     * Deduct quantity from a specific batch.
     * @param batchId the batch ID
     * @param quantity the quantity to deduct
     * @return true if deduction successful
     */
    boolean deductQuantity(Integer batchId, int quantity);
}
