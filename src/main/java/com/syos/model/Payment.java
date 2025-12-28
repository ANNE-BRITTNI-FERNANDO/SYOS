package com.syos.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import com.syos.model.enums.PaymentMethod;

/**
 * Entity representing a payment transaction.
 * 
 * <p>This class records payment details for bills, supporting multiple payment methods
 * through the Strategy pattern (currently CASH, extensible for CARD, ONLINE).</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only payment data</p>
 * <p><strong>Design Pattern:</strong> Part of Strategy pattern for payment processing</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer billSerialNo;
    private PaymentMethod paymentMethod;
    private BigDecimal amountTendered;
    private BigDecimal changeAmount;
    private LocalDateTime paymentTimestamp;
    
    public Payment() {
        this.paymentMethod = PaymentMethod.CASH;
        this.changeAmount = BigDecimal.ZERO;
        this.paymentTimestamp = LocalDateTime.now();
    }
    
    public Payment(Integer billSerialNo, PaymentMethod paymentMethod, BigDecimal amountTendered) {
        this();
        this.billSerialNo = billSerialNo;
        this.paymentMethod = paymentMethod;
        this.amountTendered = amountTendered;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getPaymentId() {
        return id;
    }
    
    public void setPaymentId(Integer id) {
        this.id = id;
    }
    
    public Integer getBillSerialNo() {
        return billSerialNo;
    }
    
    public void setBillSerialNo(Integer billSerialNo) {
        this.billSerialNo = billSerialNo;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public BigDecimal getAmountPaid() {
        return amountTendered;
    }
    
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountTendered = amountPaid;
    }
    
    public BigDecimal getAmountTendered() {
        return amountTendered;
    }
    
    public void setAmountTendered(BigDecimal amountTendered) {
        this.amountTendered = amountTendered;
    }
    
    public BigDecimal getChangeAmount() {
        return changeAmount;
    }
    
    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }
    
    public LocalDateTime getPaymentTimestamp() {
        return paymentTimestamp;
    }
    
    public void setPaymentTimestamp(LocalDateTime paymentTimestamp) {
        this.paymentTimestamp = paymentTimestamp;
    }
    
    public void calculateChange(BigDecimal billAmount) {
        if (amountTendered.compareTo(billAmount) < 0) {
            throw new IllegalArgumentException(
                "Amount tendered (" + amountTendered + 
                ") is less than bill amount (" + billAmount + ")"
            );
        }
        this.changeAmount = amountTendered.subtract(billAmount);
    }
    
    public boolean isCashPayment() {
        return paymentMethod == PaymentMethod.CASH;
    }
    
    public boolean isCardPayment() {
        return paymentMethod == PaymentMethod.CARD;
    }
    
    public boolean isOnlinePayment() {
        return paymentMethod == PaymentMethod.ONLINE;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(id, payment.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", billSerialNo=" + billSerialNo +
                ", paymentMethod=" + paymentMethod +
                ", amountTendered=" + amountTendered +
                ", changeAmount=" + changeAmount +
                '}';
    }
}
