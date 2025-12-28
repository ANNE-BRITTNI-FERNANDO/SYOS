package com.syos.model;

import java.io.Serializable;
import java.util.Objects;

import com.syos.model.enums.LocationType;

/**
 * Entity representing physical inventory storage locations.
 * 
 * <p>This class supports separate inventory management for store shelf,
 * store warehouse, and online warehouse, enabling independent stock tracking.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only location data</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class InventoryLocation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer id;
    private String name;
    private LocationType locationType;
    private String description;
    private boolean isActive;
    
    public InventoryLocation() {
        this.isActive = true;
    }
    
    public InventoryLocation(String name, LocationType locationType) {
        this();
        this.name = name;
        this.locationType = locationType;
    }
    
    public InventoryLocation(Integer id, String name, LocationType locationType, 
                           String description, boolean isActive) {
        this.id = id;
        this.name = name;
        this.locationType = locationType;
        this.description = description;
        this.isActive = isActive;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getLocationId() {
        return id;
    }
    
    public void setLocationId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLocationName() {
        return name;
    }
    
    public void setLocationName(String name) {
        this.name = name;
    }
    
    public LocationType getLocationType() {
        return locationType;
    }
    
    public void setLocationType(LocationType locationType) {
        this.locationType = locationType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public boolean isStoreShelf() {
        return locationType == LocationType.STORE_SHELF;
    }
    
    public boolean isStoreWarehouse() {
        return locationType == LocationType.STORE_WAREHOUSE;
    }
    
    public boolean isOnlineWarehouse() {
        return locationType == LocationType.ONLINE_WAREHOUSE;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryLocation that = (InventoryLocation) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "InventoryLocation{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", locationType=" + locationType +
                '}';
    }
}
