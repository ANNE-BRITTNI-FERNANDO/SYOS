package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.BillItem;
import com.syos.model.Batch;
import com.syos.model.Item;
import com.syos.repository.BillItemRepository;
import com.syos.repository.BatchRepository;
import com.syos.repository.ItemRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of BillItemRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLBillItemRepository implements BillItemRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    private final BatchRepository batchRepository;
    private final ItemRepository itemRepository;
    
    public MySQLBillItemRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.batchRepository = new MySQLBatchRepository();
        this.itemRepository = new MySQLItemRepository();
    }
    
    @Override
    public Optional<BillItem> findById(Integer billItemId) {
        String sql = "SELECT * FROM BillItem WHERE bill_item_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billItemId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToBillItem(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding bill item by ID: {}", billItemId, e);
            throw new DatabaseException("Failed to find bill item by ID: " + billItemId, e);
        }
    }
    
    @Override
    public List<BillItem> findByBillSerialNo(Integer billSerialNo) {
        String sql = "SELECT * FROM BillItem WHERE bill_id = ? ORDER BY bill_item_id";
        List<BillItem> billItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billSerialNo);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                billItems.add(mapResultSetToBillItem(rs));
            }
            return billItems;
            
        } catch (SQLException e) {
            logger.error("Error finding bill items by bill serial number: {}", billSerialNo, e);
            throw new DatabaseException("Failed to find bill items by serial number: " + billSerialNo, e);
        }
    }
    
    @Override
    public List<BillItem> findByItemCode(String itemCode) {
        String sql = "SELECT * FROM BillItem WHERE item_id = ? ORDER BY bill_id DESC";
        List<BillItem> billItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, Integer.parseInt(itemCode));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                billItems.add(mapResultSetToBillItem(rs));
            }
            return billItems;
            
        } catch (SQLException e) {
            logger.error("Error finding bill items by item code: {}", itemCode, e);
            throw new DatabaseException("Failed to find bill items by item code: " + itemCode, e);
        }
    }
    
    @Override
    public List<BillItem> findByBatchId(Integer batchId) {
        String sql = "SELECT * FROM BillItem WHERE batch_id = ? ORDER BY bill_id DESC";
        List<BillItem> billItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, batchId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                billItems.add(mapResultSetToBillItem(rs));
            }
            return billItems;
            
        } catch (SQLException e) {
            logger.error("Error finding bill items by batch ID: {}", batchId, e);
            throw new DatabaseException("Failed to find bill items by batch ID: " + batchId, e);
        }
    }
    
    @Override
    public List<BillItem> findAll() {
        String sql = "SELECT * FROM BillItem ORDER BY bill_id DESC, bill_item_id";
        List<BillItem> billItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                billItems.add(mapResultSetToBillItem(rs));
            }
            return billItems;
            
        } catch (SQLException e) {
            logger.error("Error finding all bill items", e);
            throw new DatabaseException("Failed to retrieve all bill items", e);
        }
    }
    
    @Override
    public BillItem save(BillItem billItem) {
        String sql = "INSERT INTO BillItem (bill_id, item_id, batch_id, quantity, " +
                     "unit_price, total_amount) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, billItem.getBillId());
            stmt.setInt(2, billItem.getItemId());
            stmt.setInt(3, billItem.getBatchId());
            stmt.setInt(4, billItem.getQuantity());
            stmt.setBigDecimal(5, billItem.getUnitPrice());
            stmt.setBigDecimal(6, billItem.getTotalAmount());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating bill item failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    billItem.setBillItemId(generatedKeys.getInt(1));
                    logger.info("Bill item created successfully with ID: {}", billItem.getBillItemId());
                    return billItem;
                } else {
                    throw new DatabaseException("Creating bill item failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving bill item for bill: {}", billItem.getBillId(), e);
            throw new DatabaseException("Failed to save bill item", e);
        }
    }
    
    @Override
    public BillItem create(BillItem billItem) {
        return save(billItem);
    }
    
    @Override
    public List<BillItem> findByBillId(Integer billId) {
        String sql = "SELECT * FROM BillItem WHERE bill_id = ? ORDER BY bill_item_id";
        List<BillItem> billItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                billItems.add(mapResultSetToBillItem(rs));
            }
            return billItems;
            
        } catch (SQLException e) {
            logger.error("Error finding bill items by bill ID: {}", billId, e);
            throw new DatabaseException("Failed to find bill items by bill ID: " + billId, e);
        }
    }
    
    @Override
    public BillItem update(BillItem billItem) {
        String sql = "UPDATE BillItem SET bill_id = ?, item_id = ?, batch_id = ?, " +
                     "quantity = ?, unit_price = ?, total_amount = ? " +
                     "WHERE bill_item_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billItem.getBillId());
            stmt.setInt(2, billItem.getItemId());
            stmt.setInt(3, billItem.getBatchId());
            stmt.setInt(4, billItem.getQuantity());
            stmt.setBigDecimal(5, billItem.getUnitPrice());
            stmt.setBigDecimal(6, billItem.getTotalAmount());
            stmt.setInt(7, billItem.getBillItemId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating bill item failed, no rows affected.");
            }
            
            logger.info("Bill item updated successfully: {}", billItem.getBillItemId());
            return billItem;
            
        } catch (SQLException e) {
            logger.error("Error updating bill item: {}", billItem.getBillItemId(), e);
            throw new DatabaseException("Failed to update bill item: " + billItem.getBillItemId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer billItemId) {
        String sql = "DELETE FROM BillItem WHERE bill_item_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billItemId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Bill item deleted successfully: {}", billItemId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting bill item: {}", billItemId, e);
            throw new DatabaseException("Failed to delete bill item: " + billItemId, e);
        }
    }
    
    @Override
    public boolean deleteByBillSerialNo(Integer billSerialNo) {
        String sql = "DELETE FROM BillItem WHERE bill_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billSerialNo);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Deleted {} bill items for bill: {}", affectedRows, billSerialNo);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting bill items for bill: {}", billSerialNo, e);
            throw new DatabaseException("Failed to delete bill items for bill: " + billSerialNo, e);
        }
    }
    
    @Override
    public int getTotalQuantitySold(String itemCode) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) as total_quantity FROM BillItem " +
                     "WHERE item_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, Integer.parseInt(itemCode));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total_quantity");
            }
            return 0;
            
        } catch (SQLException e) {
            logger.error("Error getting total quantity sold for item: {}", itemCode, e);
            throw new DatabaseException("Failed to get total quantity sold: " + itemCode, e);
        }
    }
    
    private BillItem mapResultSetToBillItem(ResultSet rs) throws SQLException {
        BillItem billItem = new BillItem();
        billItem.setBillItemId(rs.getInt("bill_item_id"));
        billItem.setBillId(rs.getInt("bill_id"));
        billItem.setItemId(rs.getInt("item_id"));
        billItem.setBatchId(rs.getInt("batch_id"));
        billItem.setQuantity(rs.getInt("quantity"));
        billItem.setUnitPrice(rs.getBigDecimal("unit_price"));
        billItem.setTotalAmount(rs.getBigDecimal("total_amount"));
        
        // Load associated Batch object
        int batchId = rs.getInt("batch_id");
        logger.debug("Loading Batch with ID {} for BillItem {}", batchId, billItem.getBillItemId());
        Optional<Batch> batchOpt = batchRepository.findById(batchId);
        if (batchOpt.isPresent()) {
            billItem.setBatch(batchOpt.get());
            logger.debug("Successfully loaded Batch {} for BillItem {}", batchId, billItem.getBillItemId());
        } else {
            logger.error("Failed to load Batch with ID {} for BillItem {} - Batch not found in database", 
                batchId, billItem.getBillItemId());
        }
        
        // Load associated Item object using numeric item_id
        int itemId = rs.getInt("item_id");
        logger.debug("Loading Item with ID {} for BillItem {}", itemId, billItem.getBillItemId());
        MySQLItemRepository mysqlItemRepo = (MySQLItemRepository) itemRepository;
        Optional<Item> itemOpt = mysqlItemRepo.findByNumericId(itemId);
        if (itemOpt.isPresent()) {
            billItem.setItem(itemOpt.get());
            logger.debug("Successfully loaded Item {} for BillItem {}", itemId, billItem.getBillItemId());
        } else {
            logger.error("Failed to load Item with ID {} for BillItem {} - Item not found in database", 
                itemId, billItem.getBillItemId());
        }
        
        return billItem;
    }
}
