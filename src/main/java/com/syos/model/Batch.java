package com.syos.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a stock batch with FIFO and expiry management.
 * 
 * <p>Batches track individual stock receipts with buying price, expiry dates,
 * and quantities. This enables FIFO-based stock depletion and expiry-based
 * restocking strategies (Strategy Pattern).</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only batch data</p>
 * <p><strong>Design Pattern:</strong> Used by Strategy pattern for restocking</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Batch implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String itemCode;  // Will be converted to item_id in repository
    private String batchNumber;
    private Integer locationId;
    private LocalDate receivedDate;
    private LocalDate expiryDate;
    private BigDecimal buyingPrice;
    private Integer quantity;
    private Integer initialQuantity;
    private LocalDateTime createdAt;
    
    public Batch() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Batch(String itemCode, String batchNumber, Integer locationId, 
                 LocalDate receivedDate, BigDecimal buyingPrice, Integer quantity) {
        this();
        this.itemCode = itemCode;
        this.batchNumber = batchNumber;
        this.locationId = locationId;
        this.receivedDate = receivedDate;
        this.buyingPrice = buyingPrice;
        this.quantity = quantity;
        this.initialQuantity = quantity;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getItemCode() {
        return itemCode;
    }
    
    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }
    
    public String getBatchNumber() {
        return batchNumber;
    }
    
    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }
    
    public Integer getLocationId() {
        return locationId;
    }
    
    public void setLocationId(Integer locationId) {
        this.locationId = locationId;
    }
    
    public LocalDate getReceivedDate() {
        return receivedDate;
    }
    
    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public BigDecimal getBuyingPrice() {
        return buyingPrice;
    }
    
    public void setBuyingPrice(BigDecimal buyingPrice) {
        this.buyingPrice = buyingPrice;
    }
    
    public Integer getBatchId() {
        return id;
    }
    
    public void setBatchId(Integer id) {
        this.id = id;
    }
    
    public Integer getCurrentStock() {
        return quantity;
    }
    
    public void setCurrentStock(Integer currentStock) {
        this.quantity = currentStock;
    }
    
    public Item getItem() {
        return null;
    }
    
    public void setItem(Item item) {
        if (item != null) {
            this.itemCode = item.getCode();
        }
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public Integer getInitialQuantity() {
        return initialQuantity;
    }
    
    public void setInitialQuantity(Integer initialQuantity) {
        this.initialQuantity = initialQuantity;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean hasStock() {
        return quantity != null && quantity > 0;
    }
    
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
    
    public boolean isExpiringSoon(int daysThreshold) {
        if (expiryDate == null) return false;
        LocalDate threshold = LocalDate.now().plusDays(daysThreshold);
        return expiryDate.isBefore(threshold) || expiryDate.isEqual(threshold);
    }
    
    public boolean canDeduct(int requestedQuantity) {
        return hasStock() && quantity >= requestedQuantity && !isExpired();
    }
    
    public void deductQuantity(int amount) {
        if (!canDeduct(amount)) {
            throw new IllegalStateException("Cannot deduct " + amount + 
                    " from batch. Available: " + quantity);
        }
        this.quantity -= amount;
    }
    
    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.quantity += amount;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Batch batch = (Batch) o;
        return Objects.equals(id, batch.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Batch{" +
                "id=" + id +
                ", batchNumber='" + batchNumber + '\'' +
                ", itemCode='" + itemCode + '\'' +
                ", quantity=" + quantity +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
