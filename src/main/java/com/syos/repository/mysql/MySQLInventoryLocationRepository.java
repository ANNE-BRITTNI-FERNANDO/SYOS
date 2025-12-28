package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.InventoryLocation;
import com.syos.model.enums.LocationType;
import com.syos.repository.InventoryLocationRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of InventoryLocationRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLInventoryLocationRepository implements InventoryLocationRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLInventoryLocationRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<InventoryLocation> findById(Integer locationId) {
        String sql = "SELECT * FROM inventory_location WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToLocation(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding location by ID: {}", locationId, e);
            throw new DatabaseException("Failed to find location by ID: " + locationId, e);
        }
    }
    
    @Override
    public Optional<InventoryLocation> findByName(String name) {
        String sql = "SELECT * FROM inventory_location WHERE location_name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToLocation(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding location by name: {}", name, e);
            throw new DatabaseException("Failed to find location by name: " + name, e);
        }
    }
    
    @Override
    public List<InventoryLocation> findByType(LocationType locationType) {
        String sql = "SELECT * FROM inventory_location WHERE location_type = ? ORDER BY location_name";
        List<InventoryLocation> locations = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, locationType.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                locations.add(mapResultSetToLocation(rs));
            }
            return locations;
            
        } catch (SQLException e) {
            logger.error("Error finding locations by type: {}", locationType, e);
            throw new DatabaseException("Failed to find locations by type: " + locationType, e);
        }
    }
    
    @Override
    public List<InventoryLocation> findAll() {
        String sql = "SELECT * FROM inventory_location ORDER BY location_name";
        List<InventoryLocation> locations = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                locations.add(mapResultSetToLocation(rs));
            }
            return locations;
            
        } catch (SQLException e) {
            logger.error("Error finding all locations", e);
            throw new DatabaseException("Failed to retrieve all locations", e);
        }
    }
    
    @Override
    public InventoryLocation save(InventoryLocation location) {
        String sql = "INSERT INTO inventory_location (location_name, location_type, description) " +
                     "VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, location.getLocationName());
            stmt.setString(2, location.getLocationType().name());
            stmt.setString(3, location.getDescription());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating location failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    location.setLocationId(generatedKeys.getInt(1));
                    logger.info("Location created successfully with ID: {}", location.getLocationId());
                    return location;
                } else {
                    throw new DatabaseException("Creating location failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving location: {}", location.getLocationName(), e);
            throw new DatabaseException("Failed to save location: " + location.getLocationName(), e);
        }
    }
    
    @Override
    public InventoryLocation update(InventoryLocation location) {
        String sql = "UPDATE inventory_location SET location_name = ?, location_type = ?, " +
                     "description = ? WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, location.getLocationName());
            stmt.setString(2, location.getLocationType().name());
            stmt.setString(3, location.getDescription());
            stmt.setInt(4, location.getLocationId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating location failed, no rows affected.");
            }
            
            logger.info("Location updated successfully: {}", location.getLocationId());
            return location;
            
        } catch (SQLException e) {
            logger.error("Error updating location: {}", location.getLocationId(), e);
            throw new DatabaseException("Failed to update location: " + location.getLocationId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer locationId) {
        String sql = "DELETE FROM inventory_location WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Location deleted successfully: {}", locationId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting location: {}", locationId, e);
            throw new DatabaseException("Failed to delete location: " + locationId, e);
        }
    }
    
    @Override
    public boolean hasBatches(Integer locationId) {
        String sql = "SELECT COUNT(*) FROM batch WHERE location_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking if location has batches: {}", locationId, e);
            throw new DatabaseException("Failed to check if location has batches: " + locationId, e);
        }
    }
    
    private InventoryLocation mapResultSetToLocation(ResultSet rs) throws SQLException {
        InventoryLocation location = new InventoryLocation();
        location.setLocationId(rs.getInt("location_id"));
        location.setLocationName(rs.getString("location_name"));
        
        // Map database enum value to LocationType (handle old and new values)
        String typeStr = rs.getString("location_type");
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
        location.setLocationType(type);
        
        location.setDescription(rs.getString("description"));
        return location;
    }
}
