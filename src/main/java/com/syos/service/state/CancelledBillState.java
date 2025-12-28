package com.syos.service.state;

import com.syos.exception.InvalidBillException;
import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;
import com.syos.util.ApplicationLogger;

/**
 * State representing a CANCELLED bill.
 * In this state, the bill is void and cannot be processed or modified.
 * Implements State Pattern.
 */
public class CancelledBillState implements BillState {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public void process(Bill bill) {
        // Cannot process a cancelled bill
        logger.error("Attempt to process CANCELLED bill {}", bill.getSerialNo());
        throw new InvalidBillException("Cannot process a cancelled bill");
    }
    
    @Override
    public void cancel(Bill bill) {
        // Already cancelled
        logger.warn("Bill {} is already CANCELLED", bill.getSerialNo());
        throw new InvalidBillException("Bill is already cancelled");
    }
    
    @Override
    public BillStatus getStatus() {
        return BillStatus.CANCELLED;
    }
    
    @Override
    public boolean canAddItems() {
        // CANCELLED bills cannot accept items
        return false;
    }
    
    @Override
    public boolean canModify() {
        // CANCELLED bills cannot be modified
        return false;
    }
    
    @Override
    public String getDescription() {
        return "Bill is CANCELLED - void and cannot be processed or modified";
    }
}
