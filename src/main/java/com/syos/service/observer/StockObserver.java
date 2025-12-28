package com.syos.service.observer;

import com.syos.model.Item;

/**
 * Observer interface for stock level monitoring.
 * Implements Observer Pattern.
 * Observers are notified when stock levels change.
 */
public interface StockObserver {
    
    /**
     * Called when stock level changes for an item.
     * 
     * @param item the item whose stock changed
     * @param currentStock the current stock quantity
     */
    void update(Item item, int currentStock);
    
    /**
     * Get the name of this observer.
     * @return observer name
     */
    String getObserverName();
}
