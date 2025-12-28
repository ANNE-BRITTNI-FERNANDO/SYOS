package com.syos.model.enums;

/**
 * Enumeration representing units of measure for items.
 * 
 * <p>This enum defines how items are measured and sold in the system,
 * supporting various product types from individual units to weight-based sales.</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public enum UnitOfMeasure {
    /**
     * Individual countable units (default).
     */
    UNIT,
    
    /**
     * Kilograms for weight-based items.
     */
    KG,
    
    /**
     * Bottles for beverages.
     */
    BOTTLE,
    
    /**
     * Packages or packs.
     */
    PACK,
    
    /**
     * Individual pieces.
     */
    PIECE,
    
    /**
     * Bars (e.g., soap bars, chocolate bars).
     */
    BAR,
    
    /**
     * Cups or containers.
     */
    CUP,
    
    /**
     * Loaves (e.g., bread).
     */
    LOAF,
    
    /**
     * Tubes (e.g., toothpaste).
     */
    TUBE,
    
    /**
     * Books or notebooks.
     */
    BOOK,
    
    /**
     * Reams (e.g., paper).
     */
    REAM
}
