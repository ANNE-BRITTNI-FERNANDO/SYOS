package com.syos.service.builder;

import com.syos.model.Bill;
import com.syos.model.BillItem;
import com.syos.model.Customer;
import com.syos.model.User;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder for constructing Bill objects.
 * Implements Builder Pattern for flexible bill creation.
 * Provides fluent API for step-by-step bill construction.
 */
public class BillBuilder {
    
    private Integer billId;
    private String serialNo;
    private LocalDateTime billDate;
    private BillType billType;
    private BillStatus status;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private Customer customer;
    private User issuedBy;
    private List<BillItem> billItems;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * Create a new BillBuilder with defaults.
     */
    public BillBuilder() {
        // Set sensible defaults
        this.billDate = LocalDateTime.now();
        this.status = BillStatus.OPEN;
        this.subtotal = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.billItems = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public BillBuilder billId(Integer billId) {
        this.billId = billId;
        return this;
    }
    
    public BillBuilder serialNo(String serialNo) {
        this.serialNo = serialNo;
        return this;
    }
    
    public BillBuilder billDate(LocalDateTime billDate) {
        this.billDate = billDate;
        return this;
    }
    
    public BillBuilder billType(BillType billType) {
        this.billType = billType;
        return this;
    }
    
    public BillBuilder status(BillStatus status) {
        this.status = status;
        return this;
    }
    
    public BillBuilder subtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
        return this;
    }
    
    public BillBuilder taxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
        return this;
    }
    
    public BillBuilder totalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }
    
    public BillBuilder customer(Customer customer) {
        this.customer = customer;
        return this;
    }
    
    public BillBuilder issuedBy(User issuedBy) {
        this.issuedBy = issuedBy;
        return this;
    }
    
    public BillBuilder addBillItem(BillItem item) {
        this.billItems.add(item);
        return this;
    }
    
    public BillBuilder billItems(List<BillItem> billItems) {
        this.billItems = new ArrayList<>(billItems);
        return this;
    }
    
    public BillBuilder createdAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }
    
    public BillBuilder updatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }
    
    /**
     * Build the Bill object.
     * @return constructed Bill
     */
    public Bill build() {
        Bill bill = new Bill();
        bill.setBillId(this.billId);
        bill.setSerialNo(this.serialNo);
        bill.setBillDate(this.billDate);
        bill.setBillType(this.billType);
        bill.setStatus(this.status);
        bill.setSubtotal(this.subtotal);
        bill.setTaxAmount(this.taxAmount);
        bill.setTotalAmount(this.totalAmount);
        if (this.customer != null) bill.setCustomerId(this.customer.getId());
        if (this.issuedBy != null) bill.setIssuedByUserId(this.issuedBy.getUserId());
        bill.setCreatedAt(this.createdAt);
        bill.setUpdatedAt(this.updatedAt);
        
        return bill;
    }
    
    /**
     * Create a builder from an existing Bill.
     * Useful for creating modified copies.
     * 
     * @param bill the bill to copy
     * @return builder with bill's values
     */
    public static BillBuilder from(Bill bill) {
        return new BillBuilder()
                .billId(bill.getBillId())
                .serialNo(bill.getSerialNo())
                .billDate(bill.getBillDate())
                .billType(bill.getBillType())
                .status(bill.getStatus())
                .subtotal(bill.getSubtotal())
                .taxAmount(bill.getTaxAmount())
                .totalAmount(bill.getTotalAmount())
                .createdAt(bill.getCreatedAt())
                .updatedAt(bill.getUpdatedAt());
    }
}
