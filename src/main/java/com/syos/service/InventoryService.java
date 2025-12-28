package com.syos.service;

import com.syos.exception.InsufficientStockException;
import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.Batch;
import com.syos.model.Item;
import com.syos.repository.BatchRepository;
import com.syos.repository.ItemRepository;
import com.syos.service.observer.StockObserver;
import com.syos.service.strategy.RestockingStrategy;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for inventory management operations.
 * Handles stock tracking, batch management, and reorder alerts.
 * Implements Observer Pattern for stock monitoring.
 * Implements Strategy Pattern for restocking algorithms.
 */
public class InventoryService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final ItemRepository itemRepository;
    private final BatchRepository batchRepository;
    private final List<StockObserver> observers;
    private RestockingStrategy restockingStrategy;
    
    /**
     * Constructor with dependency injection.
     * @param itemRepository repository for item data access
     * @param batchRepository repository for batch data access
     * @param restockingStrategy strategy for batch selection
     */
    public InventoryService(ItemRepository itemRepository, BatchRepository batchRepository,
                           RestockingStrategy restockingStrategy) {
        this.itemRepository = itemRepository;
        this.batchRepository = batchRepository;
        this.restockingStrategy = restockingStrategy;
        this.observers = new ArrayList<>();
    }
    
    /**
     * Add a stock observer.
     * @param observer observer to add
     */
    public void addObserver(StockObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            logger.debug("Added stock observer: {}", observer.getObserverName());
        }
    }
    
    /**
     * Remove a stock observer.
     * @param observer observer to remove
     */
    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
        logger.debug("Removed stock observer: {}", observer.getObserverName());
    }
    
    /**
     * Notify all observers of stock change.
     * @param item item whose stock changed
     * @param currentStock current stock quantity
     */
    private void notifyObservers(Item item, int currentStock) {
        for (StockObserver observer : observers) {
            observer.update(item, currentStock);
        }
    }
    
    /**
     * Set the restocking strategy.
     * @param restockingStrategy new strategy
     */
    public void setRestockingStrategy(RestockingStrategy restockingStrategy) {
        this.restockingStrategy = restockingStrategy;
        logger.info("Restocking strategy changed to: {}", restockingStrategy.getStrategyName());
    }
    
    /**
     * Find item by code.
     * @param itemCode item code
     * @return Optional containing item if found
     */
    public java.util.Optional<Item> findItemByCode(String itemCode) {
        return itemRepository.findByCode(itemCode);
    }
    
    /**
     * Search items by name (partial match).
     * @param searchTerm search term
     * @return list of matching items
     */
    public List<Item> searchItemsByName(String searchTerm) {
        return itemRepository.findByNameContaining(searchTerm);
    }
    
    /**
     * Get all items in stock.
     * @return list of items with available stock
     */
    public List<Item> getAllItemsInStock() {
        return itemRepository.findInStock();
    }
    
    /**
     * Get all items (including out of stock).
     * @return list of all items
     */
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }
    
    /**
     * Get inventory with stock breakdown by location.
     * Returns data showing total stock, store stock, warehouse stock, and online stock per item.
     * 
     * @return list of maps containing inventory data with location breakdown
     */
    public List<java.util.Map<String, Object>> getInventoryWithLocations() {
        List<Item> allItems = itemRepository.findAll();
        List<java.util.Map<String, Object>> inventoryData = new ArrayList<>();
        
        for (Item item : allItems) {
            java.util.Map<String, Object> itemData = new java.util.HashMap<>();
            itemData.put("itemCode", item.getItemCode());
            itemData.put("itemName", item.getItemName());
            itemData.put("reorderLevel", item.getReorderLevel());
            
            int totalStock = 0;
            int storeStock = 0;
            int warehouseStock = 0;
            int onlineStock = 0;
            
            try {
                // Get batches for this item - may not exist for new items
                List<Batch> batches = batchRepository.findByItemCode(item.getItemCode());
                
                for (Batch batch : batches) {
                    int batchStock = batch.getCurrentStock();
                    totalStock += batchStock;
                    
                    // Categorize by location type (location IDs: 1-3 main, 4-7 shelves)
                    Integer locationId = batch.getLocationId();
                    if (locationId != null) {
                        if (locationId == 1 || (locationId >= 4 && locationId <= 7)) {
                            // Main Store Shelf or specific shelves (A1-B2) = Store
                            storeStock += batchStock;
                        } else if (locationId == 2) {
                            // Store Warehouse
                            warehouseStock += batchStock;
                        } else if (locationId == 3) {
                            // Online Warehouse
                            onlineStock += batchStock;
                        }
                    }
                }
            } catch (Exception e) {
                // No batches found for this item (new item with no stock yet)
                logger.debug("No batches found for item: {} - {}", item.getItemCode(), e.getMessage());
            }
            
            itemData.put("totalStock", totalStock);
            itemData.put("storeStock", storeStock);
            itemData.put("warehouseStock", warehouseStock);
            itemData.put("onlineStock", onlineStock);
            
            inventoryData.add(itemData);
        }
        
        return inventoryData;
    }
    
    /**
     * Create a new item/product.
     * @param itemCode item code
     * @param itemName item name
     * @param description item description
     * @param categoryId category ID
     * @param sellingPrice selling price (current market price)
     * @param reorderLevel reorder level
     * @return created item
     */
    public Item createItem(String itemCode, String itemName, String description, 
                          Integer categoryId, BigDecimal sellingPrice, Integer reorderLevel) {
        // Validate inputs
        if (itemCode == null || itemCode.trim().isEmpty()) {
            throw new ValidationException("Item code is required");
        }
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new ValidationException("Item name is required");
        }
        
        // Check if item code already exists
        if (itemRepository.findByCode(itemCode).isPresent()) {
            throw new ValidationException("Item with code " + itemCode + " already exists");
        }
        
        // Create new item
        Item item = new Item();
        item.setItemCode(itemCode.trim());
        item.setItemName(itemName.trim());
        item.setDescription(description != null ? description.trim() : "");
        item.setCategoryId(categoryId);
        item.setCurrentSellingPrice(sellingPrice);
        item.setReorderLevel(reorderLevel != null ? reorderLevel : 10);
        item.setActive(true);
        item.setUnitOfMeasure(com.syos.model.enums.UnitOfMeasure.UNIT);
        
        Item createdItem = itemRepository.save(item);
        logger.info("Created new item: {} - {}", itemCode, itemName);
        
        return createdItem;
    }
    
    /**
     * Get current stock quantity for an item.
     * 
     * @param itemCode item code
     * @return current stock quantity
     */
    public int getCurrentStock(String itemCode) {
        return itemRepository.getCurrentStock(itemCode);
    }
    
    /**
     * Check if item has sufficient stock.
     * 
     * @param itemCode item code
     * @param quantityNeeded quantity needed
     * @return true if sufficient stock available
     */
    public boolean hasSufficientStock(String itemCode, int quantityNeeded) {
        int currentStock = getCurrentStock(itemCode);
        return currentStock >= quantityNeeded;
    }
    
    /**
     * Select a batch for sale using the current restocking strategy.
     * 
     * @param itemCode item code
     * @param quantityNeeded quantity needed
     * @return selected batch
     * @throws InsufficientStockException if no suitable batch available
     */
    public Batch selectBatchForSale(String itemCode, int quantityNeeded) {
        // Get all available batches for this item
        List<Batch> availableBatches = batchRepository.findByItemIdWithStock(itemCode);
        
        if (availableBatches.isEmpty()) {
            throw new InsufficientStockException("No stock available for item code: " + itemCode);
        }
        
        // Use strategy to select batch
        Batch selectedBatch = restockingStrategy.selectBatchForSale(availableBatches, quantityNeeded);
        
        if (selectedBatch == null) {
            throw new InsufficientStockException("No suitable batch found for item code: " + itemCode);
        }
        
        // Verify selected batch has sufficient stock
        if (selectedBatch.getCurrentStock() < quantityNeeded) {
            throw new InsufficientStockException(
                String.format("Batch %d has insufficient stock. Available: %d, Needed: %d",
                    selectedBatch.getBatchId(), selectedBatch.getCurrentStock(), quantityNeeded));
        }
        
        logger.debug("Selected batch {} for item {} using {} strategy",
                selectedBatch.getBatchId(), itemCode, restockingStrategy.getStrategyName());
        
        return selectedBatch;
    }
    
    /**
     * Deduct stock from a batch.
     * This method should be called during bill processing.
     * 
     * @param batchId batch ID
     * @param quantity quantity to deduct
     * @param itemCode item code (for observer notification)
     */
    public void deductStock(Integer batchId, int quantity, String itemCode) {
        if (quantity <= 0) {
            throw new ValidationException("Quantity to deduct must be positive");
        }
        
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch with ID " + batchId + " not found"));
        
        // Deduct stock from batch (triggers database trigger)
        batchRepository.deductStock(batchId, quantity);
        
        // Get updated stock and notify observers
        int currentStock = getCurrentStock(itemCode);
        Item item = itemRepository.findById(itemCode)
                .orElseThrow(() -> new ResourceNotFoundException("Item with code " + itemCode + " not found"));
        
        notifyObservers(item, currentStock);
        
        logger.info("Deducted {} units from batch {}. Remaining stock for item {}: {}",
                quantity, batchId, itemCode, currentStock);
    }
    
    /**
     * Get items that need reordering.
     * 
     * @return list of items below reorder level
     */
    public List<Item> getItemsNeedingReorder() {
        return itemRepository.findItemsBelowReorderLevel();
    }
    
    /**
     * Get batches expiring soon.
     * 
     * @param days number of days threshold
     * @return list of batches expiring within days
     */
    public List<Batch> getBatchesExpiringSoon(int days) {
        LocalDate thresholdDate = LocalDate.now().plusDays(days);
        return batchRepository.findExpiringBefore(thresholdDate);
    }
    
    /**
     * Get expired batches.
     * 
     * @return list of expired batches
     */
    public List<Batch> getExpiredBatches() {
        return batchRepository.findExpiredBatches();
    }
    
    /**
     * Update item price.
     * 
     * @param itemCode item code
     * @param newPrice new selling price
     */
    public void updateItemPrice(String itemCode, BigDecimal newPrice) {
        if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Price must be positive");
        }
        
        itemRepository.updatePrice(itemCode, newPrice);
        logger.info("Updated price for item {} to {}", itemCode, newPrice);
    }
    
    /**
     * Calculate total inventory value.
     * 
     * @return total value of all inventory
     */
    public BigDecimal calculateTotalInventoryValue() {
        List<Batch> allBatches = batchRepository.findAll();
        
        return allBatches.stream()
                .map(batch -> {
                    // Use batch buying price for stock value calculation
                    return batch.getBuyingPrice().multiply(BigDecimal.valueOf(batch.getCurrentStock()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
