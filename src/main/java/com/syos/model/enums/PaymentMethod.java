package com.syos.model.enums;

/**
 * Enumeration representing payment methods accepted by the system.
 * 
 * <p>This enum defines available payment types, with CASH as the current implementation
 * and CARD/ONLINE prepared for future extensibility (Strategy Pattern).</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum PaymentMethod {
    /**
     * Cash payment (currently supported).
     */
    CASH,
    
    /**
     * Credit or debit card payment (extensibility for future).
     */
    CARD,
    
    /**
     * Online payment gateway (extensibility for future).
     */
    ONLINE
}
