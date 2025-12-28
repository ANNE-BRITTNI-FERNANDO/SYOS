package com.syos.service;

import com.syos.model.InventoryLocation;
import com.syos.model.enums.LocationType;
import com.syos.repository.LocationRepository;
import com.syos.util.ApplicationLogger;

import java.util.List;

/**
 * Service for inventory location management operations.
 */
public class LocationService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final LocationRepository locationRepository;
    
    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }
    
    /**
     * Create a new inventory location.
     */
    public InventoryLocation createLocation(String name, String typeStr, String description) {
        LocationType type;
        if ("STORE_WAREHOUSE".equalsIgnoreCase(typeStr) || "WAREHOUSE".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_WAREHOUSE;
        } else if ("STORE_SHELF".equalsIgnoreCase(typeStr) || "STORE".equalsIgnoreCase(typeStr) || "SHELF".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_SHELF;
        } else if ("ONLINE_WAREHOUSE".equalsIgnoreCase(typeStr) || "ONLINE".equalsIgnoreCase(typeStr)) {
            type = LocationType.ONLINE_WAREHOUSE;
        } else {
            throw new IllegalArgumentException("Type must be STORE_SHELF, STORE_WAREHOUSE, or ONLINE_WAREHOUSE");
        }
        
        InventoryLocation location = new InventoryLocation(name, type);
        location.setDescription(description);
        return locationRepository.save(location);
    }
    
    /**
     * Get all locations.
     */
    public List<InventoryLocation> getAllLocations() {
        return locationRepository.findAll();
    }
    
    /**
     * Get locations by type string.
     */
    public List<InventoryLocation> getLocationsByType(String typeStr) {
        LocationType type;
        if ("STORE_WAREHOUSE".equalsIgnoreCase(typeStr) || "WAREHOUSE".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_WAREHOUSE;
        } else if ("STORE_SHELF".equalsIgnoreCase(typeStr) || "STORE".equalsIgnoreCase(typeStr) || "SHELF".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_SHELF;
        } else if ("ONLINE_WAREHOUSE".equalsIgnoreCase(typeStr) || "ONLINE".equalsIgnoreCase(typeStr)) {
            type = LocationType.ONLINE_WAREHOUSE;
        } else {
            return List.of();
        }
        return locationRepository.findByType(type);
    }
    
    /**
     * Get store warehouses only.
     */
    public List<InventoryLocation> getStoreWarehouses() {
        return locationRepository.findByType(LocationType.STORE_WAREHOUSE);
    }
    
    /**
     * Get store shelves only.
     */
    public List<InventoryLocation> getStoreShelves() {
        return locationRepository.findByType(LocationType.STORE_SHELF);
    }
    
    /**
     * Get online warehouses only.
     */
    public List<InventoryLocation> getOnlineWarehouses() {
        return locationRepository.findByType(LocationType.ONLINE_WAREHOUSE);
    }
    
    /**
     * Get location by ID.
     */
    public InventoryLocation getLocationById(Integer locationId) {
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found: " + locationId));
    }
    
    /**
     * Update location details.
     */
    public void updateLocation(Integer locationId, String name, String typeStr, String description) {
        InventoryLocation location = getLocationById(locationId);
        location.setLocationName(name);
        location.setDescription(description);
        
        LocationType type;
        if ("STORE_WAREHOUSE".equalsIgnoreCase(typeStr) || "WAREHOUSE".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_WAREHOUSE;
        } else if ("STORE_SHELF".equalsIgnoreCase(typeStr) || "STORE".equalsIgnoreCase(typeStr) || "SHELF".equalsIgnoreCase(typeStr)) {
            type = LocationType.STORE_SHELF;
        } else if ("ONLINE_WAREHOUSE".equalsIgnoreCase(typeStr) || "ONLINE".equalsIgnoreCase(typeStr)) {
            type = LocationType.ONLINE_WAREHOUSE;
        } else {
            throw new IllegalArgumentException("Type must be STORE_SHELF, STORE_WAREHOUSE, or ONLINE_WAREHOUSE");
        }
        location.setLocationType(type);
        
        locationRepository.update(location);
        logger.info("Location {} updated", locationId);
    }
    
    /**
     * Delete location.
     */
    public void deleteLocation(Integer locationId) {
        locationRepository.delete(locationId);
        logger.info("Location {} deleted", locationId);
    }
}
