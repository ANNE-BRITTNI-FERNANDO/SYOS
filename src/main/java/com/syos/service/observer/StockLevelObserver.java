package com.syos.service.observer;

import com.syos.model.Item;
import com.syos.util.ApplicationLogger;

/**
 * Observer that monitors stock levels and logs alerts when items need reordering.
 * Implements Observer Pattern.
 */
public class StockLevelObserver implements StockObserver {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private static final int CRITICAL_THRESHOLD_PERCENTAGE = 50; // Alert when stock is 50% below reorder level
    
    @Override
    public void update(Item item, int currentStock) {
        if (item == null) {
            return;
        }
        
        int reorderLevel = item.getReorderLevel();
        
        // Check if stock is below reorder level
        if (currentStock < reorderLevel) {
            int deficit = reorderLevel - currentStock;
            logger.warn("⚠️  REORDER ALERT: Item '{}' ({}) is below reorder level. " +
                       "Current: {}, Reorder Level: {}, Deficit: {}",
                    item.getItemName(), item.getItemCode(),
                    currentStock, reorderLevel, deficit);
            
            // Check if critically low (50% below reorder level)
            int criticalThreshold = reorderLevel / 2;
            if (currentStock < criticalThreshold) {
                logger.error("🚨 CRITICAL: Item '{}' ({}) is critically low! Current stock: {}",
                        item.getItemName(), item.getItemCode(), currentStock);
            }
        }
        
        // Log info when stock is healthy
        else if (currentStock >= reorderLevel * 2) {
            logger.debug("✓ Item '{}' ({}) stock is healthy. Current: {}",
                    item.getItemName(), item.getItemCode(), currentStock);
        }
        
        // Alert when out of stock
        if (currentStock == 0) {
            logger.error("❌ OUT OF STOCK: Item '{}' ({}) has no available stock!",
                    item.getItemName(), item.getItemCode());
        }
    }
    
    @Override
    public String getObserverName() {
        return "StockLevelObserver";
    }
}
