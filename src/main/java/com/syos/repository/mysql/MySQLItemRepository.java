package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.Item;
import com.syos.model.enums.UnitOfMeasure;
import com.syos.repository.ItemRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of ItemRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLItemRepository implements ItemRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLItemRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Item> findById(String itemId) {
        return findByCode(itemId);
    }
    
    /**
     * Find item by numeric item_id (database primary key)
     */
    public Optional<Item> findByNumericId(Integer itemId) {
        String sql = "SELECT * FROM Item WHERE item_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToItem(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding item by numeric ID: {}", itemId, e);
            throw new DatabaseException("Failed to find item by numeric ID: " + itemId, e);
        }
    }
    
    @Override
    public Optional<Item> findByCode(String itemCode) {
        String sql = "SELECT * FROM Item WHERE item_code = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToItem(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding item by code: {}", itemCode, e);
            throw new DatabaseException("Failed to find item by code: " + itemCode, e);
        }
    }
    
    @Override
    public List<Item> findByCategory(Integer categoryId) {
        String sql = "SELECT * FROM Item WHERE category_id = ? ORDER BY item_name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
            
        } catch (SQLException e) {
            logger.error("Error finding items by category: {}", categoryId, e);
            throw new DatabaseException("Failed to find items by category: " + categoryId, e);
        }
    }
    
    @Override
    public List<Item> findByNameContaining(String name) {
        String sql = "SELECT * FROM Item WHERE item_name LIKE ? ORDER BY item_name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
            
        } catch (SQLException e) {
            logger.error("Error finding items by name containing: {}", name, e);
            throw new DatabaseException("Failed to find items by name: " + name, e);
        }
    }
    
    @Override
    public List<Item> findAll() {
        String sql = "SELECT * FROM Item ORDER BY item_name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
            
        } catch (SQLException e) {
            logger.error("Error finding all items", e);
            throw new DatabaseException("Failed to retrieve all items", e);
        }
    }
    
    @Override
    public List<Item> findBelowReorderLevel() {
        String sql = "SELECT i.* FROM Item i " +
                     "LEFT JOIN v_current_stock v ON i.item_code = v.item_code " +
                     "WHERE COALESCE(v.available_quantity, 0) < i.reorder_level " +
                     "ORDER BY i.item_name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
            
        } catch (SQLException e) {
            logger.error("Error finding items below reorder level", e);
            throw new DatabaseException("Failed to find items below reorder level", e);
        }
    }
    
    @Override
    public List<Item> findItemsBelowReorderLevel() {
        return findBelowReorderLevel();
    }
    
    @Override
    public List<Item> findInStock() {
        String sql = "SELECT DISTINCT i.* FROM Item i " +
                     "JOIN Batch b ON i.item_id = b.item_id " +
                     "WHERE b.quantity > 0 AND b.expiry_date > CURDATE() " +
                     "ORDER BY i.item_name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
            
        } catch (SQLException e) {
            logger.error("Error finding items in stock", e);
            throw new DatabaseException("Failed to find items in stock", e);
        }
    }
    
    @Override
    public Item save(Item item) {
        String sql = "INSERT INTO Item (item_code, item_name, description, category_id, " +
                     "unit_of_measure, selling_price, reorder_level, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, item.getItemCode());
            stmt.setString(2, item.getItemName());
            stmt.setString(3, item.getDescription());
            stmt.setInt(4, item.getCategoryId());
            stmt.setString(5, item.getUnitOfMeasure().toString());
            stmt.setBigDecimal(6, item.getCurrentSellingPrice());
            stmt.setInt(7, item.getReorderLevel());
            stmt.setBoolean(8, item.isActive());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating item failed, no rows affected.");
            }
            
            logger.info("Item created successfully: {}", item.getItemCode());
            return item;
            
        } catch (SQLException e) {
            logger.error("Error saving item: {}", item.getItemCode(), e);
            throw new DatabaseException("Failed to save item: " + item.getItemCode(), e);
        }
    }
    
    @Override
    public Item update(Item item) {
        String sql = "UPDATE Item SET item_name = ?, description = ?, category_id = ?, " +
                     "unit_of_measure = ?, selling_price = ?, reorder_level = ?, is_active = ? WHERE item_code = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getItemName());
            stmt.setString(2, item.getDescription());
            stmt.setInt(3, item.getCategoryId());
            stmt.setString(4, item.getUnitOfMeasure().toString());
            stmt.setBigDecimal(5, item.getCurrentSellingPrice());
            stmt.setInt(6, item.getReorderLevel());
            stmt.setBoolean(7, item.isActive());
            stmt.setString(8, item.getItemCode());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating item failed, no rows affected.");
            }
            
            logger.info("Item updated successfully: {}", item.getItemCode());
            return item;
            
        } catch (SQLException e) {
            logger.error("Error updating item: {}", item.getItemCode(), e);
            throw new DatabaseException("Failed to update item: " + item.getItemCode(), e);
        }
    }
    
    @Override
    public boolean delete(String itemCode) {
        String sql = "DELETE FROM Item WHERE item_code = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Item deleted successfully: {}", itemCode);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting item: {}", itemCode, e);
            throw new DatabaseException("Failed to delete item: " + itemCode, e);
        }
    }
    
    @Override
    public int getCurrentStock(String itemCode) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) as total_stock FROM Batch " +
                     "WHERE item_id = (SELECT item_id FROM Item WHERE item_code = ?) AND expiry_date > CURDATE()";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, itemCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total_stock");
            }
            return 0;
            
        } catch (SQLException e) {
            logger.error("Error getting current stock for item: {}", itemCode, e);
            throw new DatabaseException("Failed to get current stock: " + itemCode, e);
        }
    }
    
    @Override
    public void updateSellingPrice(String itemCode, BigDecimal newPrice) {
        String sql = "UPDATE Item SET selling_price = ? WHERE item_code = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, newPrice);
            stmt.setString(2, itemCode);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating selling price failed, no rows affected.");
            }
            
            logger.info("Selling price updated for item {}: {}", itemCode, newPrice);
            
        } catch (SQLException e) {
            logger.error("Error updating selling price for item: {}", itemCode, e);
            throw new DatabaseException("Failed to update selling price: " + itemCode, e);
        }
    }
    
    @Override
    public void updatePrice(String itemCode, BigDecimal newPrice) {
        updateSellingPrice(itemCode, newPrice);
    }
    
    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getInt("item_id"));  // Read primary key
        item.setItemCode(rs.getString("item_code"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setCategoryId(rs.getInt("category_id"));
        String unitStr = rs.getString("unit_of_measure");
        if (unitStr != null) {
            try {
                item.setUnitOfMeasure(UnitOfMeasure.valueOf(unitStr));
            } catch (IllegalArgumentException e) {
                item.setUnitOfMeasure(UnitOfMeasure.UNIT);
            }
        }
        item.setReorderLevel(rs.getInt("reorder_level"));
        item.setCurrentSellingPrice(rs.getBigDecimal("selling_price"));
        item.setActive(rs.getBoolean("is_active"));
        return item;
    }
}
