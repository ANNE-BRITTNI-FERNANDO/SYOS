package com.syos.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;

/**
 * Entity representing a transaction/bill header.
 * 
 * <p>This class manages bill information and follows the State pattern for
 * status management (OPEN, PAID, CANCELLED). It aggregates bill items and
 * maintains transactional integrity.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only bill header data</p>
 * <p><strong>Design Pattern:</strong> State pattern for bill status</p>
 * <p><strong>Design Pattern:</strong> Builder pattern for construction</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer billId;
    private String serialNo;
    private LocalDateTime billDate;
    private BillType billType;
    private Integer customerId;
    private Integer issuedByUserId;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BillStatus billStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<BillItem> billItems;
    
    public Bill() {
        this.billDate = LocalDateTime.now();
        this.subtotal = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.billStatus = BillStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.billItems = new ArrayList<>();
    }
    
    public Bill(BillType billType, Integer customerId, Integer issuedByUserId) {
        this();
        this.billType = billType;
        this.customerId = customerId;
        this.issuedByUserId = issuedByUserId;
    }
    
    public Integer getBillId() {
        return billId;
    }
    
    public void setBillId(Integer billId) {
        this.billId = billId;
    }
    
    public String getSerialNo() {
        return serialNo;
    }
    
    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }
    
    public LocalDateTime getBillDate() {
        return billDate;
    }
    
    public void setBillDate(LocalDateTime billDate) {
        this.billDate = billDate;
    }
    
    public BillType getBillType() {
        return billType;
    }
    
    public void setBillType(BillType billType) {
        this.billType = billType;
    }
    
    public Integer getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }
    
    public Integer getIssuedByUserId() {
        return issuedByUserId;
    }
    
    public void setIssuedByUserId(Integer issuedByUserId) {
        this.issuedByUserId = issuedByUserId;
    }
    
    public String getProcessedBy() {
        return issuedByUserId != null ? issuedByUserId.toString() : null;
    }
    
    public void setProcessedBy(String processedBy) {
        try {
            this.issuedByUserId = processedBy != null ? Integer.parseInt(processedBy) : null;
        } catch (NumberFormatException e) {
            this.issuedByUserId = null;
        }
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
    
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BillStatus getStatus() {
        return billStatus;
    }
    
    public void setStatus(BillStatus billStatus) {
        this.billStatus = billStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BillStatus getBillStatus() {
        return billStatus;
    }
    
    public void setBillStatus(BillStatus billStatus) {
        this.billStatus = billStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<BillItem> getBillItems() {
        return Collections.unmodifiableList(billItems);
    }
    
    public void setBillItems(List<BillItem> billItems) {
        this.billItems = new ArrayList<>(billItems);
    }
    
    public void addBillItem(BillItem billItem) {
        this.billItems.add(billItem);
    }
    
    public boolean isOpen() {
        return billStatus == BillStatus.OPEN;
    }
    
    public boolean isPaid() {
        return billStatus == BillStatus.PAID;
    }
    
    public boolean isCancelled() {
        return billStatus == BillStatus.CANCELLED;
    }
    
    public boolean isStoreBill() {
        return billType == BillType.STORE;
    }
    
    public boolean isOnlineBill() {
        return billType == BillType.ONLINE;
    }
    
    public void calculateTotals() {
        this.subtotal = billItems.stream()
                .map(BillItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // Total = Subtotal - Discount + Tax
        this.totalAmount = this.subtotal.subtract(this.discountAmount).add(this.taxAmount);
        this.updatedAt = LocalDateTime.now();
    }
    
    public void applyDiscount(BigDecimal discountAmount) {
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }
        if (discountAmount.compareTo(this.subtotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed subtotal");
        }
        this.discountAmount = discountAmount;
        this.totalAmount = this.subtotal.subtract(this.discountAmount).add(this.taxAmount);
        this.updatedAt = LocalDateTime.now();
    }
    
    public void applyTax(BigDecimal taxAmount) {
        if (taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax cannot be negative");
        }
        this.taxAmount = taxAmount;
        this.totalAmount = this.subtotal.subtract(this.discountAmount).add(this.taxAmount);
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markAsPaid() {
        if (!isOpen()) {
            throw new IllegalStateException("Only open bills can be marked as paid");
        }
        this.billStatus = BillStatus.PAID;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void cancel() {
        if (isPaid()) {
            throw new IllegalStateException("Cannot cancel a paid bill");
        }
        this.billStatus = BillStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bill bill = (Bill) o;
        return Objects.equals(billId, bill.billId) && Objects.equals(serialNo, bill.serialNo);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(billId, serialNo);
    }
    
    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", serialNo='" + serialNo + '\'' +
                ", billDate=" + billDate +
                ", billType=" + billType +
                ", totalAmount=" + totalAmount +
                ", billStatus=" + billStatus +
                '}';
    }
}
