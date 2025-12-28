package com.syos.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a line item in a bill.
 * 
 * <p>This class represents individual items purchased in a transaction,
 * linking to the batch for inventory deduction and pricing.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only bill line item data</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class BillItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer billId;
    private Integer itemId;
    private Integer batchId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    
    // Transient fields for associated objects (not persisted to database)
    private transient Batch batch;
    private transient Item item;
    private transient Bill bill;
    
    public BillItem() {
        this.createdAt = LocalDateTime.now();
    }
    
    public BillItem(Integer billId, Integer itemId, Integer batchId, 
                    Integer quantity, BigDecimal unitPrice) {
        this();
        this.billId = billId;
        this.itemId = itemId;
        this.batchId = batchId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotalAmount();
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getBillItemId() {
        return id;
    }
    
    public void setBillItemId(Integer id) {
        this.id = id;
    }
    
    public Integer getBillId() {
        return billId;
    }
    
    public void setBillId(Integer billId) {
        this.billId = billId;
    }
    
    public Integer getItemId() {
        return itemId;
    }
    
    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }
    
    public Integer getBatchId() {
        return batchId;
    }
    
    public void setBatchId(Integer batchId) {
        this.batchId = batchId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateTotalAmount();
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateTotalAmount();
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Bill getBill() {
        return bill;
    }
    
    public void setBill(Bill bill) {
        this.bill = bill;
        if (bill != null) {
            this.billId = bill.getBillId();
        }
    }
    
    public Item getItem() {
        return item;
    }
    
    public void setItem(Item item) {
        this.item = item;
        if (item != null) {
            this.itemId = item.getItemId();
        }
    }
    
    public Batch getBatch() {
        return batch;
    }
    
    public void setBatch(Batch batch) {
        this.batch = batch;
        if (batch != null) {
            this.batchId = batch.getId();
        }
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void calculateTotalAmount() {
        if (quantity != null && unitPrice != null) {
            this.totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BillItem billItem = (BillItem) o;
        return Objects.equals(id, billItem.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "BillItem{" +
                "id=" + id +
                ", billId=" + billId +
                ", itemId=" + itemId +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
