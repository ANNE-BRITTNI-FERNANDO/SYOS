package com.syos.service;

import com.syos.exception.DatabaseException;
import com.syos.exception.InvalidBillException;
import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.*;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;
import com.syos.repository.BillItemRepository;
import com.syos.repository.BillRepository;
import com.syos.service.builder.BillBuilder;
import com.syos.service.state.*;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for billing operations.
 * Handles bill creation, item management, and state transitions.
 * Implements State Pattern for bill lifecycle management.
 * Implements Builder Pattern for bill construction.
 */
public class BillingService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    private final BillRepository billRepository;
    private final BillItemRepository billItemRepository;
    private final InventoryService inventoryService;
    
    /**
     * Constructor with dependency injection.
     * @param billRepository repository for bill data access
     * @param billItemRepository repository for bill item data access
     * @param inventoryService service for inventory operations
     */
    public BillingService(BillRepository billRepository, BillItemRepository billItemRepository,
                         InventoryService inventoryService) {
        this.billRepository = billRepository;
        this.billItemRepository = billItemRepository;
        this.inventoryService = inventoryService;
    }
    
    /**
     * Create a new bill.
     * 
     * @param billType bill type (STORE or ONLINE)
     * @param customer customer (can be null for walk-in)
     * @param issuedBy user issuing the bill
     * @return created bill
     */
    public Bill createBill(BillType billType, Customer customer, User issuedBy) {
        if (billType == null) {
            throw new ValidationException("Bill type must be specified");
        }
        
        if (issuedBy == null) {
            throw new ValidationException("Issuing user must be specified");
        }
        
        // Generate serial number
        String serialNo = billRepository.generateSerialNumber();
        
        // Use Builder pattern to construct bill
        Bill bill = new BillBuilder()
                .serialNo(serialNo)
                .billDate(LocalDateTime.now())
                .billType(billType)
                .status(BillStatus.OPEN)
                .customer(customer)
                .issuedBy(issuedBy)
                .subtotal(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .build();
        
        // Save to database
        Bill createdBill = billRepository.create(bill);
        logger.info("Created new {} bill: {} (Issued by: {})",
                billType, serialNo, issuedBy.getUsername());
        
        return createdBill;
    }
    
    /**
     * Add an item to a bill.
     * 
     * @param billId bill ID
     * @param item item to add
     * @param quantity quantity
     * @return created bill item
     */
    public BillItem addItemToBill(Integer billId, Item item, int quantity) {
        Bill bill = getBillById(billId);
        
        // Check if bill allows modifications (using State pattern)
        BillState currentState = getBillState(bill);
        if (!currentState.canAddItems()) {
            throw new InvalidBillException("Cannot add items to a " + bill.getStatus() + " bill");
        }
        
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be positive");
        }
        
        // Select batch using inventory service (uses Strategy pattern)
        Batch selectedBatch = inventoryService.selectBatchForSale(item.getItemCode(), quantity);
        
        // Calculate amount
        BigDecimal unitPrice = item.getSellingPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity))
                                         .setScale(2, RoundingMode.HALF_UP);
        
        // Create bill item
        BillItem billItem = new BillItem();
        billItem.setBill(bill);
        billItem.setItem(item);
        billItem.setBatch(selectedBatch);
        billItem.setQuantity(quantity);
        billItem.setUnitPrice(unitPrice);
        billItem.setTotalAmount(totalAmount);
        
        // Save bill item
        BillItem createdItem = billItemRepository.create(billItem);
        
        // NOTE: Stock deduction happens at payment processing, not when adding to cart
        // This allows customers to modify cart before finalizing
        
        // Recalculate bill totals
        recalculateBillTotals(billId);
        
        logger.info("Added {} x {} to bill {} (Batch: {})",
                quantity, item.getItemName(), bill.getSerialNo(), selectedBatch.getBatchId());
        
        return createdItem;
    }
    
    /**
     * Deduct stock for all items in a bill.
     * Called during payment processing.
     * 
     * @param billId bill ID
     */
    public void deductStockForBill(Integer billId) {
        Bill bill = getBillById(billId);
        List<BillItem> items = billItemRepository.findByBillId(billId);
        
        logger.debug("Deducting stock for bill {} with {} items", billId, items.size());
        
        for (BillItem billItem : items) {
            logger.debug("Processing BillItem: ID={}, BatchID={}, ItemID={}", 
                    billItem.getBillItemId(), billItem.getBatchId(), billItem.getItemId());
            
            Batch batch = billItem.getBatch();
            Item item = billItem.getItem();
            
            if (batch == null) {
                logger.error("Batch is NULL for BillItem {} (batch_id={})", 
                        billItem.getBillItemId(), billItem.getBatchId());
                throw new DatabaseException("Failed to load batch for bill item: " + billItem.getBillItemId());
            }
            
            if (item == null) {
                logger.error("Item is NULL for BillItem {} (item_id={})", 
                        billItem.getBillItemId(), billItem.getItemId());
                throw new DatabaseException("Failed to load item for bill item: " + billItem.getBillItemId());
            }
            
            int quantity = billItem.getQuantity();
            
            // Deduct stock from inventory
            inventoryService.deductStock(batch.getBatchId(), quantity, item.getItemCode());
            
            logger.info("Deducted {} x {} from batch {} for bill {}",
                    quantity, item.getItemName(), batch.getBatchId(), bill.getSerialNo());
        }
    }
    
    /**
     * Remove an item from a bill.
     * 
     * @param billItemId bill item ID
     */
    public void removeItemFromBill(Integer billItemId) {
        BillItem billItem = billItemRepository.findById(billItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill item with ID " + billItemId + " not found"));
        
        Bill bill = billItem.getBill();
        
        // Check if bill allows modifications
        BillState currentState = getBillState(bill);
        if (!currentState.canModify()) {
            throw new InvalidBillException("Cannot remove items from a " + bill.getStatus() + " bill");
        }
        
        // Delete bill item
        billItemRepository.delete(billItemId);
        
        // Recalculate bill totals
        recalculateBillTotals(bill.getBillId());
        
        logger.info("Removed item {} from bill {}", billItem.getItem().getItemName(), bill.getSerialNo());
    }
    
    /**
     * Finalize a bill (mark as ready for payment).
     * 
     * @param billId bill ID
     * @return finalized bill
     */
    public Bill finalizeBill(Integer billId) {
        Bill bill = getBillById(billId);
        
        // Verify bill has items
        List<BillItem> items = billItemRepository.findByBillId(billId);
        if (items.isEmpty()) {
            throw new InvalidBillException("Cannot finalize a bill with no items");
        }
        
        // Recalculate one final time
        recalculateBillTotals(billId);
        
        logger.info("Finalized bill {} with {} items, total: {}",
                bill.getSerialNo(), items.size(), bill.getTotalAmount());
        
        return billRepository.findById(billId).orElseThrow();
    }
    
    /**
     * Mark bill as paid (transition to PAID state).
     * 
     * @param billId bill ID
     */
    public void markBillAsPaid(Integer billId) {
        Bill bill = getBillById(billId);
        
        BillState currentState = getBillState(bill);
        currentState.process(bill); // Transition to PAID state
        
        billRepository.update(bill);
        logger.info("Bill {} marked as PAID", bill.getSerialNo());
    }
    
    /**
     * Cancel a bill (transition to CANCELLED state).
     * 
     * @param billId bill ID
     */
    public void cancelBill(Integer billId) {
        Bill bill = getBillById(billId);
        
        BillState currentState = getBillState(bill);
        currentState.cancel(bill); // Transition to CANCELLED state
        
        billRepository.update(bill);
        logger.info("Bill {} cancelled", bill.getSerialNo());
    }
    
    /**
     * Get bill by ID.
     * 
     * @param billId bill ID
     * @return bill
     */
    public Bill getBillById(Integer billId) {
        return billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill with ID " + billId + " not found"));
    }
    
    /**
     * Get items for a bill.
     * 
     * @param billId bill ID
     * @return list of bill items
     */
    public List<BillItem> getBillItems(Integer billId) {
        return billItemRepository.findByBillId(billId);
    }
    
    /**
     * Recalculate bill totals.
     * 
     * @param billId bill ID
     */
    private void recalculateBillTotals(Integer billId) {
        List<BillItem> items = billItemRepository.findByBillId(billId);
        
        BigDecimal subtotal = items.stream()
                .map(BillItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalAmount = subtotal; // No tax
        
        Bill bill = getBillById(billId);
        bill.setSubtotal(subtotal);
        bill.setTaxAmount(BigDecimal.ZERO); // No tax
        bill.setTotalAmount(totalAmount);
        bill.setUpdatedAt(LocalDateTime.now());
        
        billRepository.update(bill);
    }
    
    /**
     * Get the state object for a bill based on its status.
     * Implements State Pattern.
     * 
     * @param bill the bill
     * @return bill state object
     */
    private BillState getBillState(Bill bill) {
        return switch (bill.getStatus()) {
            case OPEN -> new OpenBillState();
            case PAID -> new PaidBillState();
            case CANCELLED -> new CancelledBillState();
        };
    }
}
