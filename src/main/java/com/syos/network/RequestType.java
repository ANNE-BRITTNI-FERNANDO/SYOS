package com.syos.network;

/**
 * Types of requests that can be sent to the server.
 * 
 * Clean Architecture: Part of Interface Adapters layer
 */
public enum RequestType {
    // Authentication
    LOGIN,
    LOGOUT,
    
    // Inventory Operations
    GET_ITEM,
    SEARCH_ITEMS,
    GET_STOCK,
    UPDATE_STOCK,
    
    // Billing Operations
    CREATE_BILL,
    ADD_ITEM_TO_BILL,
    FINALIZE_BILL,
    GET_BILL_ITEMS,
    CANCEL_BILL,
    
    // Payment Operations
    PROCESS_PAYMENT,
    
    // User Management (Admin only)
    USER_MANAGEMENT,
    
    // Product Management (Admin only)
    PRODUCT_MANAGEMENT,
    
    // Inventory Management (Admin only)
    INVENTORY_MANAGEMENT,
    
    // Customer Management
    CUSTOMER_MANAGEMENT,
    
    // Reports (Admin only)
    REPORTS,
    
    // Real-time Updates
    SUBSCRIBE_UPDATES,
    UNSUBSCRIBE_UPDATES,
    
    // System
    PING,
    GET_SERVER_STATUS
}
