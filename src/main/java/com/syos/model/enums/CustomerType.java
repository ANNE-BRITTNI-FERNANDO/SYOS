package com.syos.model.enums;

/**
 * Enumeration representing customer classification types.
 * 
 * <p>This enum categorizes customers based on their purchasing channel,
 * enabling different handling and reporting for online versus walk-in customers.</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum CustomerType {
    /**
     * Customer registered for online purchases with account credentials.
     */
    ONLINE,
    
    /**
     * Walk-in customer making purchases at the physical store without registration.
     */
    WALK_IN
}
