package com.syos.model.enums;

/**
 * Enumeration representing inventory storage location types.
 * 
 * <p>This enum defines the different physical locations where inventory can be stored,
 * enabling separate stock management for store and online operations.</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum LocationType {
    /**
     * Main store shelf accessible to walk-in customers.
     */
    STORE_SHELF,
    
    /**
     * Store warehouse for backup stock.
     */
    STORE_WAREHOUSE,
    
    /**
     * Online warehouse for e-commerce orders.
     */
    ONLINE_WAREHOUSE
}
