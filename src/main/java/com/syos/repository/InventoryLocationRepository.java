package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.InventoryLocation;
import com.syos.model.enums.LocationType;

/**
 * Repository interface for InventoryLocation entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface InventoryLocationRepository {
    
    /**
     * Find a location by its ID.
     * @param locationId the location ID
     * @return Optional containing the location if found
     */
    Optional<InventoryLocation> findById(Integer locationId);
    
    /**
     * Find a location by its name.
     * @param name the location name
     * @return Optional containing the location if found
     */
    Optional<InventoryLocation> findByName(String name);
    
    /**
     * Find locations by type.
     * @param locationType the location type
     * @return list of locations of the specified type
     */
    List<InventoryLocation> findByType(LocationType locationType);
    
    /**
     * Retrieve all locations.
     * @return list of all inventory locations
     */
    List<InventoryLocation> findAll();
    
    /**
     * Save a new location.
     * @param location the location to save
     * @return the saved location with generated ID
     */
    InventoryLocation save(InventoryLocation location);
    
    /**
     * Update an existing location.
     * @param location the location to update
     * @return the updated location
     */
    InventoryLocation update(InventoryLocation location);
    
    /**
     * Delete a location by ID.
     * @param locationId the location ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer locationId);
    
    /**
     * Check if a location has any batches.
     * @param locationId the location ID
     * @return true if location has batches
     */
    boolean hasBatches(Integer locationId);
}
