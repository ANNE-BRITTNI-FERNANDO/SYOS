package com.syos.service.state;

import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;

/**
 * State interface for Bill state management.
 * Implements State Pattern.
 * Different states have different behaviors for bill operations.
 */
public interface BillState {
    
    /**
     * Handle bill processing (e.g., finalizing calculations).
     * @param bill the bill to process
     */
    void process(Bill bill);
    
    /**
     * Handle bill cancellation.
     * @param bill the bill to cancel
     */
    void cancel(Bill bill);
    
    /**
     * Get the status represented by this state.
     * @return bill status
     */
    BillStatus getStatus();
    
    /**
     * Check if this bill can accept new items.
     * @return true if items can be added
     */
    boolean canAddItems();
    
    /**
     * Check if this bill can be modified.
     * @return true if bill can be modified
     */
    boolean canModify();
    
    /**
     * Get a description of this state.
     * @return state description
     */
    String getDescription();
}
