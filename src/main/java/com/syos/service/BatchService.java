package com.syos.service;

import com.syos.model.Batch;
import com.syos.repository.BatchRepository;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service for batch management operations.
 */
public class BatchService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final BatchRepository batchRepository;
    
    public BatchService(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }
    
    /**
     * Create a new batch.
     */
    public Batch createBatch(String itemCode, String batchNumber, Integer locationId, 
                            LocalDate receivedDate, LocalDate expiryDate, 
                            BigDecimal buyingPrice, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        Batch batch = new Batch(itemCode, batchNumber, locationId, receivedDate, buyingPrice, quantity);
        batch.setExpiryDate(expiryDate);
        return batchRepository.save(batch);
    }
    
    /**
     * Transfer stock from one batch to another location.
     */
    public Batch transferStock(Integer fromBatchId, Integer toLocationId, Integer quantity) {
        Batch sourceBatch = batchRepository.findById(fromBatchId)
                .orElseThrow(() -> new RuntimeException("Source batch not found"));
        
        if (sourceBatch.getCurrentStock() < quantity) {
            throw new RuntimeException("Insufficient stock in source batch");
        }
        
        // Reduce stock from source
        batchRepository.deductQuantity(fromBatchId, quantity);
        
        // Create new batch at destination with same item and expiry
        String newBatchNumber = sourceBatch.getBatchNumber() + "-T-" + System.currentTimeMillis();
        Batch newBatch = new Batch(sourceBatch.getItemCode(), newBatchNumber, toLocationId, 
                                   LocalDate.now(), sourceBatch.getBuyingPrice(), quantity);
        newBatch.setExpiryDate(sourceBatch.getExpiryDate());
        
        return batchRepository.save(newBatch);
    }
    
    /**
     * Adjust batch stock (for corrections).
     */
    public void adjustStock(Integer batchId, Integer newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));
        batch.setQuantity(newQuantity);
        batchRepository.update(batch);
        logger.info("Batch {} stock adjusted to {}", batchId, newQuantity);
    }
    
    /**
     * Get all batches for an item by code.
     */
    public List<Batch> getBatchesByItemCode(String itemCode) {
        return batchRepository.findByItemCode(itemCode);
    }
    
    /**
     * Get all batches at a location.
     */
    public List<Batch> getBatchesByLocation(Integer locationId) {
        return batchRepository.findByLocation(locationId);
    }
    
    /**
     * Get all batches.
     */
    public List<Batch> getAllBatches() {
        return batchRepository.findAll();
    }
    
    /**
     * Get expiring batches.
     */
    public List<Batch> getExpiringBatches(int withinDays) {
        return batchRepository.findExpiringSoon(withinDays);
    }
    
    /**
     * Delete a batch (only if stock is 0).
     */
    public void deleteBatch(Integer batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        if (batch.getCurrentStock() > 0) {
            throw new RuntimeException("Cannot delete batch with remaining stock");
        }
        
        batchRepository.delete(batchId);
    }
    
    /**
     * Get total stock for an item.
     */
    public int getTotalStock(String itemCode) {
        return batchRepository.getTotalStock(itemCode);
    }
    
    /**
     * Get next batch sequence number for an item.
     * This generates a unique sequence number for batches created on the same day.
     */
    public int getNextBatchSequence(String itemCode) {
        try {
            List<Batch> batches = batchRepository.findByItemCode(itemCode);
            if (batches == null || batches.isEmpty()) {
                return 1;
            }
            
            // Find the highest sequence number for today's date
            String today = LocalDate.now().toString().replace("-", "");
            int maxSequence = 0;
            
            for (Batch batch : batches) {
                String batchNumber = batch.getBatchNumber();
                if (batchNumber != null && batchNumber.contains(today)) {
                    // Extract sequence from format: ITEMCODE-YYYYMMDD-XXX
                    String[] parts = batchNumber.split("-");
                    if (parts.length >= 3) {
                        try {
                            int sequence = Integer.parseInt(parts[parts.length - 1]);
                            if (sequence > maxSequence) {
                                maxSequence = sequence;
                            }
                        } catch (NumberFormatException e) {
                            // Ignore non-numeric sequences
                        }
                    }
                }
            }
            
            return maxSequence + 1;
        } catch (Exception e) {
            logger.error("Error getting next batch sequence for item: " + itemCode, e);
            return 1; // Default to 1 if error
        }
    }
}
