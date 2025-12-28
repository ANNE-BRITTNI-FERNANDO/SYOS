package com.syos.model.enums;

/**
 * Enumeration representing the type of bill transaction.
 * 
 * <p>This enum distinguishes between store (POS) transactions and online transactions,
 * enabling separate inventory and reporting for each channel.</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum BillType {
    /**
     * Transaction conducted at the physical store point-of-sale.
     */
    STORE,
    
    /**
     * Transaction conducted through the online shopping platform.
     */
    ONLINE
}
