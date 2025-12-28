package com.syos.model.enums;

/**
 * Enumeration representing the status of a bill in the system.
 * 
 * <p>This enum defines the possible states a bill can be in during its lifecycle,
 * following the State pattern for bill status management.</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum BillStatus {
    /**
     * Bill is currently being processed and items are being added.
     */
    OPEN,
    
    /**
     * Bill has been completed and payment has been received.
     */
    PAID,
    
    /**
     * Bill has been cancelled and will not be processed.
     */
    CANCELLED
}
