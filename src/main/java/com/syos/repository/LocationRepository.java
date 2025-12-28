package com.syos.repository;

import com.syos.model.InventoryLocation;
import com.syos.model.enums.LocationType;
import com.syos.util.DatabaseConnection;
import com.syos.util.ApplicationLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository for InventoryLocation data access.
 */
public class LocationRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public LocationRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new location.
     */
    public InventoryLocation save(InventoryLocation location) {
        String sql = "INSERT INTO inventorylocation (location_name, location_type, description) " +
                    "VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, location.getLocationName());
            stmt.setString(2, location.getLocationType().name());
            stmt.setString(3, location.getDescription());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    location.setLocationId(rs.getInt(1));
                }
            }
            
            logger.info("Location created: {}", location.getLocationName());
            return location;
            
        } catch (SQLException e) {
            logger.error("Error creating location", e);
            throw new RuntimeException("Failed to create location: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find location by ID.
     */
    public Optional<InventoryLocation> findById(Integer locationId) {
        String sql = "SELECT * FROM inventorylocation WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToLocation(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding location by ID", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find all locations.
     */
    public List<InventoryLocation> findAll() {
        String sql = "SELECT * FROM inventorylocation ORDER BY location_type, location_name";
        List<InventoryLocation> locations = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                locations.add(mapResultSetToLocation(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Error finding all locations", e);
        }
        
        return locations;
    }
    
    /**
     * Find locations by type.
     */
    public List<InventoryLocation> findByType(LocationType type) {
        String sql = "SELECT * FROM inventorylocation WHERE location_type = ? " +
                    "ORDER BY location_name";
        List<InventoryLocation> locations = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, type.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    locations.add(mapResultSetToLocation(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding locations by type", e);
        }
        
        return locations;
    }
    
    /**
     * Update location.
     */
    public void update(InventoryLocation location) {
        String sql = "UPDATE inventorylocation SET location_name = ?, location_type = ?, " +
                    "description = ? WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, location.getLocationName());
            stmt.setString(2, location.getLocationType().name());
            stmt.setString(3, location.getDescription());
            stmt.setInt(4, location.getLocationId());
            
            stmt.executeUpdate();
            logger.info("Location updated: {}", location.getLocationName());
            
        } catch (SQLException e) {
            logger.error("Error updating location", e);
            throw new RuntimeException("Failed to update location: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete location.
     */
    public void delete(Integer locationId) {
        String sql = "DELETE FROM inventorylocation WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            stmt.executeUpdate();
            logger.info("Location deleted: {}", locationId);
            
        } catch (SQLException e) {
            logger.error("Error deleting location", e);
            throw new RuntimeException("Failed to delete location: " + e.getMessage(), e);
        }
    }
    
    private InventoryLocation mapResultSetToLocation(ResultSet rs) throws SQLException {
        Integer id = rs.getInt("location_id");
        String name = rs.getString("location_name");
        String typeStr = rs.getString("location_type");
        String description = rs.getString("description");
        
        // Map database enum value to LocationType (handle old and new values)
        LocationType type;
        switch (typeStr) {
            case "WAREHOUSE":
            case "STORE_WAREHOUSE":
                type = LocationType.STORE_WAREHOUSE;
                break;
            case "STORE":
            case "SHELF":
            case "STORE_SHELF":
                type = LocationType.STORE_SHELF;
                break;
            case "OTHER":
            case "ONLINE":
            case "ONLINE_WAREHOUSE":
                type = LocationType.ONLINE_WAREHOUSE;
                break;
            default:
                type = LocationType.valueOf(typeStr);
        }
        
        return new InventoryLocation(id, name, type, description, true);
    }
}
