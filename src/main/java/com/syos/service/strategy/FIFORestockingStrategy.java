package com.syos.service.strategy;

import com.syos.model.Batch;
import com.syos.util.ApplicationLogger;

import java.time.LocalDate;
import java.util.List;

/**
 * FIFO (First-In-First-Out) Restocking Strategy.
 * Selects the oldest batch first based on received date.
 * This is the traditional inventory management approach.
 * Implements Strategy Pattern.
 */
public class FIFORestockingStrategy implements RestockingStrategy {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public Batch selectBatchForSale(List<Batch> availableBatches, int quantityNeeded) {
        if (availableBatches == null || availableBatches.isEmpty()) {
            logger.warn("No available batches to select from");
            return null;
        }
        
        // Filter expired batches (safety check)
        LocalDate today = LocalDate.now();
        List<Batch> validBatches = availableBatches.stream()
                .filter(b -> b.getExpiryDate().isAfter(today))
                .filter(Batch::hasStock)
                .toList();
        
        if (validBatches.isEmpty()) {
            logger.warn("No valid (non-expired) batches available");
            return null;
        }
        
        // FIFO: Select batch with earliest received date
        Batch selectedBatch = validBatches.stream()
                .min((b1, b2) -> {
                    int dateCompare = b1.getReceivedDate().compareTo(b2.getReceivedDate());
                    if (dateCompare != 0) {
                        return dateCompare;
                    }
                    // If same received date, use batch ID as tiebreaker
                    return b1.getBatchId().compareTo(b2.getBatchId());
                })
                .orElse(null);
        
        if (selectedBatch != null) {
            logger.debug("FIFO Strategy selected batch {} (received: {})",
                    selectedBatch.getBatchId(),
                    selectedBatch.getReceivedDate());
        }
        
        return selectedBatch;
    }
    
    @Override
    public String getStrategyName() {
        return "FIFO (First-In-First-Out)";
    }
    
    @Override
    public String getDescription() {
        return "Selects the oldest batch first based on received date. " +
               "Traditional inventory management approach.";
    }
}
