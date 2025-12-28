package com.syos.service.state;

import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;
import com.syos.util.ApplicationLogger;

import java.time.LocalDateTime;

/**
 * State representing an OPEN bill.
 * In this state, items can be added and the bill can be modified or cancelled.
 * Implements State Pattern.
 */
public class OpenBillState implements BillState {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    @Override
    public void process(Bill bill) {
        // Processing means marking as paid (transition to PAID state)
        bill.markAsPaid();
        bill.setUpdatedAt(LocalDateTime.now());
        logger.info("Bill {} processed and marked as PAID", bill.getSerialNo());
    }
    
    @Override
    public void cancel(Bill bill) {
        // Cancelling transitions to CANCELLED state
        bill.cancel();
        bill.setUpdatedAt(LocalDateTime.now());
        logger.info("Bill {} cancelled", bill.getSerialNo());
    }
    
    @Override
    public BillStatus getStatus() {
        return BillStatus.OPEN;
    }
    
    @Override
    public boolean canAddItems() {
        // OPEN bills can accept new items
        return true;
    }
    
    @Override
    public boolean canModify() {
        // OPEN bills can be modified
        return true;
    }
    
    @Override
    public String getDescription() {
        return "Bill is OPEN - items can be added, bill can be modified or cancelled";
    }
}
