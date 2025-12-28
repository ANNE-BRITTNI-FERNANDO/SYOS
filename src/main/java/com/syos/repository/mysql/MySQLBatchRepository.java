package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.Batch;
import com.syos.repository.BatchRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of BatchRepository.
 * Implements DAO pattern with JDBC operations.
 * This is a critical class for inventory management using FIFO and expiry-based strategies.
 */
public class MySQLBatchRepository implements BatchRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLBatchRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Batch> findById(Integer batchId) {
        logger.debug("MySQLBatchRepository.findById called with batchId={}", batchId);
        // JOIN with Item to get item_code since Batch table only has item_id FK
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.batch_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, batchId);
            logger.debug("Executing SQL: {} with batchId={}", sql, batchId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Batch batch = mapResultSetToBatchWithItemCode(rs);
                logger.debug("Found Batch: batchId={}, batchNumber={}, itemCode={}, quantity={}", 
                    batch.getBatchId(), batch.getBatchNumber(), batch.getItemCode(), batch.getQuantity());
                return Optional.of(batch);
            }
            logger.warn("No Batch found with batchId={}", batchId);
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding batch by ID: {}", batchId, e);
            throw new DatabaseException("Failed to find batch by ID: " + batchId, e);
        }
    }
    
    @Override
    public List<Batch> findByItemCode(String itemCode) {
        // Database uses item_id FK, need to JOIN with Item table
        String sql = "SELECT b.* FROM Batch b " +
                    "JOIN Item i ON b.item_id = i.item_id " +
                    "WHERE i.item_code = ? ORDER BY b.received_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatch(rs, itemCode));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches by item code: {}", itemCode, e);
            throw new DatabaseException("Failed to find batches by item code: " + itemCode, e);
        }
    }
    
    @Override
    public List<Batch> findByLocation(Integer locationId) {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.location_id = ? ORDER BY b.received_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, locationId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches by location: {}", locationId, e);
            throw new DatabaseException("Failed to find batches by location: " + locationId, e);
        }
    }
    
    @Override
    public List<Batch> findAvailableBatchesFIFO(String itemCode) {
        // Batch table uses item_id FK, need to JOIN with Item to filter by item_code
        String sql = "SELECT b.* FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE i.item_code = ? AND b.quantity > 0 AND b.expiry_date > CURDATE() " +
                     "ORDER BY b.received_date ASC, b.batch_id ASC";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatch(rs, itemCode));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding available batches (FIFO) for item: {}", itemCode, e);
            throw new DatabaseException("Failed to find available batches (FIFO): " + itemCode, e);
        }
    }
    
    @Override
    public List<Batch> findAvailableBatchesByExpiry(String itemCode) {
        // Batch table uses item_id FK, need to JOIN with Item to filter by item_code
        String sql = "SELECT b.* FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE i.item_code = ? AND b.quantity > 0 AND b.expiry_date > CURDATE() " +
                     "ORDER BY b.expiry_date ASC, b.batch_id ASC";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatch(rs, itemCode));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding available batches (expiry) for item: {}", itemCode, e);
            throw new DatabaseException("Failed to find available batches (expiry): " + itemCode, e);
        }
    }
    
    @Override
    public List<Batch> findExpiredBatches() {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.expiry_date <= CURDATE() ORDER BY b.expiry_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding expired batches", e);
            throw new DatabaseException("Failed to find expired batches", e);
        }
    }
    
    @Override
    public List<Batch> findExpiringSoon(int days) {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.expiry_date > CURDATE() AND b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                     "AND b.quantity > 0 " +
                     "ORDER BY b.expiry_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, days);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches expiring soon (within {} days)", days, e);
            throw new DatabaseException("Failed to find batches expiring soon", e);
        }
    }
    
    @Override
    public List<Batch> findExpiringBefore(LocalDate expiryDate) {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.expiry_date < ? AND b.quantity > 0 ORDER BY b.expiry_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(expiryDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches expiring before: {}", expiryDate, e);
            throw new DatabaseException("Failed to find batches expiring before date: " + expiryDate, e);
        }
    }
    
    @Override
    public List<Batch> findByBatchNumber(String batchNumber) {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE b.batch_number = ? ORDER BY b.received_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, batchNumber);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches by batch number: {}", batchNumber, e);
            throw new DatabaseException("Failed to find batches by batch number: " + batchNumber, e);
        }
    }
    
    @Override
    public List<Batch> findAll() {
        // JOIN with Item to get item_code
        String sql = "SELECT b.*, i.item_code FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "ORDER BY b.received_date DESC";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                batches.add(mapResultSetToBatchWithItemCode(rs));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding all batches", e);
            throw new DatabaseException("Failed to retrieve all batches", e);
        }
    }
    
    @Override
    public Batch save(Batch batch) {
        // Schema uses item_id as FK, need to get item_id from item_code
        String itemIdSql = "SELECT item_id FROM Item WHERE item_code = ?";
        Integer itemId = null;
        
        logger.info("Looking up item_id for item_code: {}", batch.getItemCode());
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement itemStmt = conn.prepareStatement(itemIdSql)) {
            
            itemStmt.setString(1, batch.getItemCode());
            ResultSet rs = itemStmt.executeQuery();
            if (rs.next()) {
                itemId = rs.getInt("item_id");
                logger.info("Found item_id: {} for item_code: {}", itemId, batch.getItemCode());
            } else {
                logger.error("Item not found in database: {}", batch.getItemCode());
                throw new DatabaseException("Item '" + batch.getItemCode() + "' does not exist. Please create the product first.");
            }
        } catch (SQLException e) {
            logger.error("SQL error finding item ID for code: {}", batch.getItemCode(), e);
            throw new DatabaseException("Failed to find item: " + batch.getItemCode(), e);
        }
        
        String sql = "INSERT INTO Batch (item_id, batch_number, location_id, received_date, " +
                     "expiry_date, buying_price, quantity, initial_quantity) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        logger.info("Inserting batch: item_id={}, batch_number={}, location_id={}, quantity={}", 
                   itemId, batch.getBatchNumber(), batch.getLocationId(), batch.getQuantity());
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, itemId);
            stmt.setString(2, batch.getBatchNumber());
            stmt.setInt(3, batch.getLocationId());
            stmt.setDate(4, Date.valueOf(batch.getReceivedDate()));
            stmt.setDate(5, Date.valueOf(batch.getExpiryDate()));
            stmt.setBigDecimal(6, batch.getBuyingPrice());
            stmt.setInt(7, batch.getQuantity());
            stmt.setInt(8, batch.getInitialQuantity());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                logger.error("Batch insert affected 0 rows");
                throw new DatabaseException("Creating batch failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    batch.setBatchId(generatedKeys.getInt(1));
                    logger.info("Batch created successfully with ID: {}", batch.getBatchId());
                    return batch;
                } else {
                    logger.error("Batch insert succeeded but no ID generated");
                    throw new DatabaseException("Creating batch failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving batch for item: {} - SQL State: {}, Error Code: {}, Message: {}", 
                        batch.getItemCode(), e.getSQLState(), e.getErrorCode(), e.getMessage(), e);
            
            // Provide specific error messages based on SQL error
            String errorMsg;
            if (e.getErrorCode() == 1452) { // Foreign key constraint
                if (e.getMessage().contains("item_id")) {
                    errorMsg = "Item '" + batch.getItemCode() + "' does not exist. Please create the product first.";
                } else if (e.getMessage().contains("location_id")) {
                    errorMsg = "Invalid location ID: " + batch.getLocationId();
                } else {
                    errorMsg = "Foreign key constraint violation: " + e.getMessage();
                }
            } else if (e.getErrorCode() == 1062) { // Duplicate entry
                errorMsg = "Duplicate batch: A batch with number '" + batch.getBatchNumber() + 
                          "' already exists for this item at this location.";
            } else {
                errorMsg = "Database error: " + e.getMessage();
            }
            
            throw new DatabaseException(errorMsg, e);
        }
    }
    
    @Override
    public Batch update(Batch batch) {
        // Batch table uses item_id FK, need to lookup item_id from item_code
        String itemIdSql = "SELECT item_id FROM Item WHERE item_code = ?";
        Integer itemId = null;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement itemStmt = conn.prepareStatement(itemIdSql)) {
            
            itemStmt.setString(1, batch.getItemCode());
            ResultSet itemRs = itemStmt.executeQuery();
            
            if (itemRs.next()) {
                itemId = itemRs.getInt("item_id");
            } else {
                throw new DatabaseException("Item not found with code: " + batch.getItemCode());
            }
            
        } catch (SQLException e) {
            logger.error("Error looking up item_id for update", e);
            throw new DatabaseException("Failed to lookup item for update", e);
        }
        
        String sql = "UPDATE Batch SET item_id = ?, batch_number = ?, location_id = ?, " +
                     "received_date = ?, expiry_date = ?, buying_price = ?, quantity = ?, " +
                     "initial_quantity = ? WHERE batch_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);  // Use item_id FK
            stmt.setString(2, batch.getBatchNumber());
            stmt.setInt(3, batch.getLocationId());
            stmt.setDate(4, Date.valueOf(batch.getReceivedDate()));
            stmt.setDate(5, Date.valueOf(batch.getExpiryDate()));
            stmt.setBigDecimal(6, batch.getBuyingPrice());
            stmt.setInt(7, batch.getQuantity());
            stmt.setInt(8, batch.getInitialQuantity());
            stmt.setInt(9, batch.getBatchId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating batch failed, no rows affected.");
            }
            
            logger.info("Batch updated successfully: {}", batch.getBatchId());
            return batch;
            
        } catch (SQLException e) {
            logger.error("Error updating batch: {}", batch.getBatchId(), e);
            throw new DatabaseException("Failed to update batch: " + batch.getBatchId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer batchId) {
        String sql = "DELETE FROM batch WHERE batch_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, batchId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Batch deleted successfully: {}", batchId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting batch: {}", batchId, e);
            throw new DatabaseException("Failed to delete batch: " + batchId, e);
        }
    }
    
    @Override
    public int getTotalStock(String itemCode) {
        // Batch table uses item_id FK, need to JOIN with Item to filter by item_code
        String sql = "SELECT COALESCE(SUM(b.quantity), 0) as total_stock FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE i.item_code = ? AND b.expiry_date > CURDATE()";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total_stock");
            }
            return 0;
            
        } catch (SQLException e) {
            logger.error("Error getting total stock for item: {}", itemCode, e);
            throw new DatabaseException("Failed to get total stock: " + itemCode, e);
        }
    }
    
    @Override
    public boolean deductQuantity(Integer batchId, int quantity) {
        String sql = "UPDATE batch SET quantity = quantity - ? WHERE batch_id = ? AND quantity >= ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, batchId);
            stmt.setInt(3, quantity);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Deducted {} units from batch {}", quantity, batchId);
                return true;
            }
            logger.warn("Failed to deduct quantity from batch {}: insufficient stock", batchId);
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deducting quantity from batch: {}", batchId, e);
            throw new DatabaseException("Failed to deduct quantity from batch: " + batchId, e);
        }
    }
    
    @Override
    public List<Batch> findByItemIdWithStock(String itemCode) {
        // Batch table uses item_id FK, so we need to JOIN with Item table to filter by item_code
        String sql = "SELECT b.* FROM Batch b " +
                     "JOIN Item i ON b.item_id = i.item_id " +
                     "WHERE i.item_code = ? AND b.quantity > 0 AND b.expiry_date > CURDATE() " +
                     "ORDER BY b.received_date";
        List<Batch> batches = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                batches.add(mapResultSetToBatch(rs, itemCode));
            }
            return batches;
            
        } catch (SQLException e) {
            logger.error("Error finding batches with stock for item: {}", itemCode, e);
            throw new DatabaseException("Failed to find batches with stock: " + itemCode, e);
        }
    }
    
    @Override
    public boolean deductStock(Integer batchId, int quantity) {
        return deductQuantity(batchId, quantity);
    }
    
    // Mapper for queries that JOIN with Item table and include item_code in SELECT
    private Batch mapResultSetToBatchWithItemCode(ResultSet rs) throws SQLException {
        Batch batch = new Batch();
        batch.setBatchId(rs.getInt("batch_id"));  // Schema uses batch_id as PK
        batch.setItemCode(rs.getString("item_code"));  // Read from JOIN result
        batch.setBatchNumber(rs.getString("batch_number"));
        batch.setLocationId(rs.getInt("location_id"));
        batch.setReceivedDate(rs.getDate("received_date").toLocalDate());
        
        // Handle NULL expiry date
        java.sql.Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            batch.setExpiryDate(expiryDate.toLocalDate());
        }
        
        batch.setBuyingPrice(rs.getBigDecimal("buying_price"));
        batch.setQuantity(rs.getInt("quantity"));
        batch.setInitialQuantity(rs.getInt("initial_quantity"));
        return batch;
    }
    
    // Mapper for queries that only SELECT from Batch table (no item_code in ResultSet)
    private Batch mapResultSetToBatch(ResultSet rs, String itemCode) throws SQLException {
        Batch batch = new Batch();
        batch.setBatchId(rs.getInt("batch_id"));  // Schema uses batch_id as PK
        batch.setItemCode(itemCode);  // Use provided itemCode parameter
        batch.setBatchNumber(rs.getString("batch_number"));
        batch.setLocationId(rs.getInt("location_id"));
        batch.setReceivedDate(rs.getDate("received_date").toLocalDate());
        
        // Handle NULL expiry date
        java.sql.Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            batch.setExpiryDate(expiryDate.toLocalDate());
        }
        
        batch.setBuyingPrice(rs.getBigDecimal("buying_price"));
        batch.setQuantity(rs.getInt("quantity"));
        batch.setInitialQuantity(rs.getInt("initial_quantity"));
        return batch;
    }
}
