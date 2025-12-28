package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.BillItem;

/**
 * Repository interface for BillItem entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface BillItemRepository {
    
    /**
     * Create a new bill item.
     * @param billItem the bill item to create
     * @return the created bill item with generated ID
     */
    BillItem create(BillItem billItem);
    
    /**
     * Find all items for a specific bill.
     * @param billId the bill ID
     * @return list of bill items
     */
    List<BillItem> findByBillId(Integer billId);
    
    /**
     * Find a bill item by its ID.
     * @param billItemId the bill item ID
     * @return Optional containing the bill item if found
     */
    Optional<BillItem> findById(Integer billItemId);
    
    /**
     * Find all items for a specific bill.
     * @param billSerialNo the bill serial number
     * @return list of bill items
     */
    List<BillItem> findByBillSerialNo(Integer billSerialNo);
    
    /**
     * Find bill items by item code.
     * @param itemCode the item code
     * @return list of bill items for the item
     */
    List<BillItem> findByItemCode(String itemCode);
    
    /**
     * Find bill items by batch ID.
     * @param batchId the batch ID
     * @return list of bill items from the batch
     */
    List<BillItem> findByBatchId(Integer batchId);
    
    /**
     * Retrieve all bill items.
     * @return list of all bill items
     */
    List<BillItem> findAll();
    
    /**
     * Save a new bill item.
     * @param billItem the bill item to save
     * @return the saved bill item with generated ID
     */
    BillItem save(BillItem billItem);
    
    /**
     * Update an existing bill item.
     * @param billItem the bill item to update
     * @return the updated bill item
     */
    BillItem update(BillItem billItem);
    
    /**
     * Delete a bill item by ID.
     * @param billItemId the bill item ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer billItemId);
    
    /**
     * Delete all items for a specific bill.
     * @param billSerialNo the bill serial number
     * @return true if deleted successfully
     */
    boolean deleteByBillSerialNo(Integer billSerialNo);
    
    /**
     * Get total quantity sold for an item.
     * @param itemCode the item code
     * @return total quantity sold
     */
    int getTotalQuantitySold(String itemCode);
}
