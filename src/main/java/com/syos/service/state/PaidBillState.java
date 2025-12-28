package com.syos.service.state;

import com.syos.exception.InvalidBillException;
import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;
import com.syos.util.ApplicationLogger;

/**
 * State representing a PAID bill.
 * In this state, the bill is finalized and cannot be modified.
 * Implements State Pattern.
 */
public class PaidBillState implements BillState {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public void process(Bill bill) {
        // Already paid, nothing to process
        logger.warn("Bill {} is already PAID, cannot process again", bill.getSerialNo());
        throw new InvalidBillException("Bill is already paid");
    }
    
    @Override
    public void cancel(Bill bill) {
        // Cannot cancel a paid bill (business rule)
        logger.error("Attempt to cancel PAID bill {}", bill.getSerialNo());
        throw new InvalidBillException("Cannot cancel a bill that has been paid. Issue a refund instead.");
    }
    
    @Override
    public BillStatus getStatus() {
        return BillStatus.PAID;
    }
    
    @Override
    public boolean canAddItems() {
        // PAID bills are finalized, no more items can be added
        return false;
    }
    
    @Override
    public boolean canModify() {
        // PAID bills cannot be modified
        return false;
    }
    
    @Override
    public String getDescription() {
        return "Bill is PAID - finalized and cannot be modified";
    }
}
