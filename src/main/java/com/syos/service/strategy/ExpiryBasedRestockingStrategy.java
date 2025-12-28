package com.syos.service.strategy;

import com.syos.model.Batch;
import com.syos.util.ApplicationLogger;

import java.time.LocalDate;
import java.util.List;

/**
 * Expiry-Based Restocking Strategy.
 * Selects the batch closest to expiry first (FEFO - First-Expired-First-Out).
 * This minimizes waste by ensuring items closer to expiry are sold first.
 * Implements Strategy Pattern.
 */
public class ExpiryBasedRestockingStrategy implements RestockingStrategy {
    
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
        
        // FEFO: Select batch with earliest expiry date
        Batch selectedBatch = validBatches.stream()
                .min((b1, b2) -> {
                    int expiryCompare = b1.getExpiryDate().compareTo(b2.getExpiryDate());
                    if (expiryCompare != 0) {
                        return expiryCompare;
                    }
                    // If same expiry date, use received date (FIFO as tiebreaker)
                    int receivedCompare = b1.getReceivedDate().compareTo(b2.getReceivedDate());
                    if (receivedCompare != 0) {
                        return receivedCompare;
                    }
                    // If still tied, use batch ID
                    return b1.getBatchId().compareTo(b2.getBatchId());
                })
                .orElse(null);
        
        if (selectedBatch != null) {
            logger.debug("Expiry-Based Strategy selected batch {} (expires: {})",
                    selectedBatch.getBatchId(),
                    selectedBatch.getExpiryDate());
            
            // Log warning if batch is expiring soon
            if (selectedBatch.isExpiringSoon(7)) {
                logger.warn("Selected batch {} expires within 7 days ({})",
                        selectedBatch.getBatchId(),
                        selectedBatch.getExpiryDate());
            }
        }
        
        return selectedBatch;
    }
    
    @Override
    public String getStrategyName() {
        return "FEFO (First-Expired-First-Out)";
    }
    
    @Override
    public String getDescription() {
        return "Selects batches closest to expiry first. " +
               "Minimizes waste by ensuring items expiring soonest are sold first.";
    }
}
