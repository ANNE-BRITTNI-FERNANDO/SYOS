package com.syos.service.strategy;

import com.syos.model.Batch;

import java.util.List;

/**
 * Strategy interface for selecting batches for sale.
 * Implements Strategy Pattern - allows different algorithms for batch selection.
 * This demonstrates Open/Closed Principle - new strategies can be added without modifying existing code.
 */
public interface RestockingStrategy {
    
    /**
     * Select the best batch(es) from available batches based on the strategy.
     * 
     * @param availableBatches list of available batches for an item
     * @param quantityNeeded the quantity needed to fulfill
     * @return the selected batch to use for this sale
     */
    Batch selectBatchForSale(List<Batch> availableBatches, int quantityNeeded);
    
    /**
     * Get the name of this strategy.
     * @return strategy name
     */
    String getStrategyName();
    
    /**
     * Get a description of how this strategy works.
     * @return strategy description
     */
    String getDescription();
}
