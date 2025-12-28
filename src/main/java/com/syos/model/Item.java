package com.syos.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import com.syos.model.enums.UnitOfMeasure;

/**
 * Entity representing a product/item in the inventory.
 * 
 * <p>Items are identified by unique codes following a pattern (CategoryCode + Number)
 * for meaningful identification. This class follows SRP and is designed for extensibility
 * (e.g., future QR code integration).</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only item master data</p>
 * <p><strong>SOLID Principle:</strong> OCP - Extensible for new item types</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer itemId;  // Database primary key
    private String code;
    private String name;
    private String description;
    private Integer categoryId;
    private UnitOfMeasure unitOfMeasure;
    private Integer reorderLevel;
    private BigDecimal currentSellingPrice;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Item() {
        this.unitOfMeasure = UnitOfMeasure.UNIT;
        this.reorderLevel = 50;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Item(String code, String name, Integer categoryId, BigDecimal currentSellingPrice) {
        this();
        this.code = code;
        this.name = name;
        this.categoryId = categoryId;
        this.currentSellingPrice = currentSellingPrice;
    }
    
    public Integer getItemId() {
        return itemId;
    }
    
    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getItemCode() {
        return code;
    }
    
    public void setItemCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
    
    public UnitOfMeasure getUnitOfMeasure() {
        return unitOfMeasure;
    }
    
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }
    
    public Integer getReorderLevel() {
        return reorderLevel;
    }
    
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
    
    public String getItemName() {
        return name;
    }
    
    public void setItemName(String itemName) {
        this.name = itemName;
    }
    
    public BigDecimal getSellingPrice() {
        return currentSellingPrice;
    }
    
    public void setSellingPrice(BigDecimal sellingPrice) {
        this.currentSellingPrice = sellingPrice;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getCurrentSellingPrice() {
        return currentSellingPrice;
    }
    
    public void setCurrentSellingPrice(BigDecimal currentSellingPrice) {
        this.currentSellingPrice = currentSellingPrice;
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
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
    
    public boolean needsReorder(int currentStock) {
        return currentStock < reorderLevel;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Item item = (Item) o;
        return Objects.equals(code, item.code);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
    
    @Override
    public String toString() {
        return "Item{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", currentSellingPrice=" + currentSellingPrice +
                ", isActive=" + isActive +
                '}';
    }
}
