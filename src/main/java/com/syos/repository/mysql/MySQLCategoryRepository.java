package com.syos.repository.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.syos.exception.DatabaseException;
import com.syos.model.Category;
import com.syos.repository.CategoryRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

/**
 * MySQL implementation of CategoryRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLCategoryRepository implements CategoryRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLCategoryRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Category> findById(Integer categoryId) {
        String sql = "SELECT * FROM category WHERE category_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCategory(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding category by ID: {}", categoryId, e);
            throw new DatabaseException("Failed to find category by ID: " + categoryId, e);
        }
    }
    
    @Override
    public Optional<Category> findByCode(String code) {
        String sql = "SELECT * FROM category WHERE code = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCategory(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding category by code: {}", code, e);
            throw new DatabaseException("Failed to find category by code: " + code, e);
        }
    }
    
    @Override
    public Optional<Category> findByName(String name) {
        String sql = "SELECT * FROM category WHERE name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCategory(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding category by name: {}", name, e);
            throw new DatabaseException("Failed to find category by name: " + name, e);
        }
    }
    
    @Override
    public List<Category> findAll() {
        String sql = "SELECT * FROM category ORDER BY name";
        List<Category> categories = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            return categories;
            
        } catch (SQLException e) {
            logger.error("Error finding all categories", e);
            throw new DatabaseException("Failed to retrieve all categories", e);
        }
    }
    
    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (code, name, description) VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, category.getCode());
            stmt.setString(2, category.getName());
            stmt.setString(3, category.getDescription());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating category failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setCategoryId(generatedKeys.getInt(1));
                    logger.info("Category created successfully with ID: {}", category.getCategoryId());
                    return category;
                } else {
                    throw new DatabaseException("Creating category failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving category: {}", category.getName(), e);
            throw new DatabaseException("Failed to save category: " + category.getName(), e);
        }
    }
    
    @Override
    public Category update(Category category) {
        String sql = "UPDATE category SET code = ?, name = ?, description = ? WHERE category_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category.getCode());
            stmt.setString(2, category.getName());
            stmt.setString(3, category.getDescription());
            stmt.setInt(4, category.getCategoryId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating category failed, no rows affected.");
            }
            
            logger.info("Category updated successfully: {}", category.getCategoryId());
            return category;
            
        } catch (SQLException e) {
            logger.error("Error updating category: {}", category.getCategoryId(), e);
            throw new DatabaseException("Failed to update category: " + category.getCategoryId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer categoryId) {
        String sql = "DELETE FROM category WHERE category_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Category deleted successfully: {}", categoryId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting category: {}", categoryId, e);
            throw new DatabaseException("Failed to delete category: " + categoryId, e);
        }
    }
    
    @Override
    public boolean hasItems(Integer categoryId) {
        String sql = "SELECT COUNT(*) FROM item WHERE category_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking if category has items: {}", categoryId, e);
            throw new DatabaseException("Failed to check if category has items: " + categoryId, e);
        }
    }
    
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setCategoryId(rs.getInt("category_id"));
        category.setCode(rs.getString("code"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        return category;
    }
}
