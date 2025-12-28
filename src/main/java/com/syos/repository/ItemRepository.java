package com.syos.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.syos.model.Item;

/**
 * Repository interface for Item entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface ItemRepository {
    
    /**
     * Find an item by its ID.
     * @param itemId the item ID (code)
     * @return Optional containing the item if found
     */
    Optional<Item> findById(String itemId);
    
    /**
     * Find items below reorder level.
     * @return list of items that need reordering
     */
    List<Item> findItemsBelowReorderLevel();
    
    /**
     * Update price for an item.
     * @param itemId the item ID (code)
     * @param newPrice the new selling price
     */
    void updatePrice(String itemId, java.math.BigDecimal newPrice);
    
    /**
     * Find an item by its code.
     * @param itemCode the item code
     * @return Optional containing the item if found
     */
    Optional<Item> findByCode(String itemCode);
    
    /**
     * Find items by category ID.
     * @param categoryId the category ID
     * @return list of items in the category
     */
    List<Item> findByCategory(Integer categoryId);
    
    /**
     * Find items by name (partial match).
     * @param name the item name or partial name
     * @return list of matching items
     */
    List<Item> findByNameContaining(String name);
    
    /**
     * Find all items.
     * @return list of all items
     */
    List<Item> findAll();
    
    /**
     * Find items below reorder level.
     * @return list of items that need reordering
     */
    List<Item> findBelowReorderLevel();
    
    /**
     * Find items with available stock.
     * @return list of items with stock > 0
     */
    List<Item> findInStock();
    
    /**
     * Save a new item.
     * @param item the item to save
     * @return the saved item
     */
    Item save(Item item);
    
    /**
     * Update an existing item.
     * @param item the item to update
     * @return the updated item
     */
    Item update(Item item);
    
    /**
     * Delete an item by code.
     * @param itemCode the item code to delete
     * @return true if deleted successfully
     */
    boolean delete(String itemCode);
    
    /**
     * Get current stock quantity for an item.
     * @param itemCode the item code
     * @return current stock quantity
     */
    int getCurrentStock(String itemCode);
    
    /**
     * Update selling price for an item.
     * @param itemCode the item code
     * @param newPrice the new selling price
     */
    void updateSellingPrice(String itemCode, java.math.BigDecimal newPrice);
}
