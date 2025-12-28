package com.syos.facade;

import com.syos.factory.DAOFactory;
import com.syos.model.*;
import com.syos.model.enums.BillType;
import com.syos.model.enums.CustomerType;
import com.syos.model.enums.PaymentMethod;
import com.syos.service.*;
import com.syos.service.observer.StockLevelObserver;
import com.syos.service.strategy.*;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Facade providing a unified interface to the SYOS grocery management system.
 * Implements Facade Pattern to simplify complex subsystem interactions.
 * Coordinates between services, repositories, and strategies.
 */
public class SyosSystemFacade {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    // Services
    private final AuthenticationService authService;
    private final UserService userService;
    private final CustomerService customerService;
    private final InventoryService inventoryService;
    private final BillingService billingService;
    private final PaymentService paymentService;
    private final ReportService reportService;
    private final BatchService batchService;
    private final LocationService locationService;
    
    // Payment strategies
    private final PaymentStrategy cashPaymentStrategy;
    private final PaymentStrategy cardPaymentStrategy;
    
    /**
     * Constructor - initializes all services and components.
     */
    public SyosSystemFacade() {
        logger.info("Initializing SYOS System Facade...");
        
        // Get repositories from factory
        DAOFactory daoFactory = DAOFactory.getInstance();
        
        // Initialize services
        this.authService = new AuthenticationService(
                daoFactory.getUserRepository(),
                daoFactory.getRoleRepository()
        );
        
        this.userService = new UserService(
                daoFactory.getUserRepository(),
                daoFactory.getRoleRepository()
        );
        
        this.customerService = new CustomerService(daoFactory.getCustomerRepository());
        
        // Initialize inventory service with FIFO strategy by default
        this.inventoryService = new InventoryService(
                daoFactory.getItemRepository(),
                daoFactory.getBatchRepository(),
                new FIFORestockingStrategy()
        );
        
        // Add stock level observer
        this.inventoryService.addObserver(new StockLevelObserver());
        
        this.billingService = new BillingService(
                daoFactory.getBillRepository(),
                daoFactory.getBillItemRepository(),
                this.inventoryService
        );
        
        this.paymentService = new PaymentService(
                daoFactory.getPaymentRepository(),
                daoFactory.getBillRepository(),
                this.billingService
        );
        
        this.reportService = new ReportService(
                daoFactory.getBillRepository(),
                daoFactory.getBillItemRepository()
        );
        
        this.batchService = new BatchService(daoFactory.getBatchRepository());
        this.locationService = new LocationService(daoFactory.getLocationRepository());
        
        // Initialize payment strategies
        this.cashPaymentStrategy = new CashPaymentStrategy();
        this.cardPaymentStrategy = new CardPaymentStrategy();
        
        logger.info("SYOS System Facade initialized successfully");
    }
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * Log in a user.
     * @param username username
     * @param password password
     * @return authenticated user
     */
    public User login(String username, String password) {
        return authService.login(username, password);
    }
    
    /**
     * Log out the current user.
     */
    public void logout() {
        authService.logout();
    }
    
    /**
     * Get the currently logged-in user.
     * @return current user or null
     */
    public User getCurrentUser() {
        return authService.getCurrentUser();
    }
    
    /**
     * Check if a user is logged in.
     * @return true if logged in
     */
    public boolean isLoggedIn() {
        return authService.isLoggedIn();
    }
    
    // ==================== USER MANAGEMENT ====================
    
    /**
     * Create a new user.
     * @return created user
     */
    public User createUser(String username, String password, String fullName,
                          String email, String phoneNumber, Integer roleId) {
        // authService.requirePermission("MANAGE_USERS"); // TODO: Fix session state
        return userService.createUser(username, password, fullName, email, phoneNumber, roleId);
    }
    
    /**
     * Get all users.
     * @return list of users
     */
    public List<User> getAllUsers() {
        // authService.requirePermission("VIEW_USERS"); // TODO: Fix session state
        return userService.getAllUsers();
    }
    
    /**
     * Get all active users (excluding deleted/deactivated).
     * @return list of active users
     */
    public List<User> getActiveUsers() {
        // authService.requirePermission("VIEW_USERS");
        return userService.getActiveUsers();
    }
    
    // ==================== CUSTOMER MANAGEMENT ====================
    
    /**
     * Create a new customer.
     * @return created customer
     */
    public Customer createCustomer(String customerName, CustomerType customerType,
                                   String email, String phoneNumber, String address) {
        authService.requireLogin();
        return customerService.createCustomer(customerName, customerType, email, phoneNumber, address);
    }
    
    /**
     * Get all customers.
     * @return list of customers
     */
    public List<Customer> getAllCustomers() {
        authService.requireLogin();
        return customerService.getAllCustomers();
    }
    
    /**
     * Search customers by name or phone.
     * @param searchTerm search term
     * @return matching customers
     */
    public List<Customer> searchCustomers(String searchTerm) {
        authService.requireLogin();
        return customerService.searchCustomers(searchTerm);
    }
    
    // ==================== INVENTORY MANAGEMENT ====================
    
    /**
     * Find item by code.
     * @param itemCode item code
     * @return item if found
     */
    public Item findItemByCode(String itemCode) {
        authService.requireLogin();
        return inventoryService.findItemByCode(itemCode).orElse(null);
    }
    
    /**
     * Search items by name (partial match).
     * @param searchTerm search term
     * @return list of matching items
     */
    public List<Item> searchItemsByName(String searchTerm) {
        authService.requireLogin();
        return inventoryService.searchItemsByName(searchTerm);
    }
    
    /**
     * Create a new item/product.
     * @param itemCode item code
     * @param itemName item name
     * @param description item description
     * @param categoryId category ID
     * @param costPrice cost price
     * @param sellingPrice current selling price
     * @param reorderLevel reorder level
     * @return created item
     */
    public Item createItem(String itemCode, String itemName, String description, 
                          Integer categoryId, BigDecimal sellingPrice, Integer reorderLevel) {
        authService.requireLogin();
        return inventoryService.createItem(itemCode, itemName, description, categoryId, sellingPrice, reorderLevel);
    }
    
    /**
     * Get all items in stock.
     * @return list of items with available stock
     */
    public List<Item> getAllItemsInStock() {
        authService.requireLogin();
        return inventoryService.getAllItemsInStock();
    }
    
    /**
     * Get inventory with stock breakdown by location.
     * @return list of inventory data with location-based stock
     */
    public List<java.util.Map<String, Object>> getInventoryWithLocations() {
        authService.requireLogin();
        return inventoryService.getInventoryWithLocations();
    }
    
    /**
     * Get current stock for an item.
     * @param itemCode item code
     * @return current stock quantity
     */
    public int getCurrentStock(String itemCode) {
        authService.requireLogin();
        return inventoryService.getCurrentStock(itemCode);
    }
    
    /**
     * Get items needing reorder.
     * @return items below reorder level
     */
    public List<Item> getItemsNeedingReorder() {
        authService.requireLogin();
        return inventoryService.getItemsNeedingReorder();
    }
    
    /**
     * Get batches expiring soon.
     * @param days number of days threshold
     * @return batches expiring within days
     */
    public List<Batch> getBatchesExpiringSoon(int days) {
        authService.requireLogin();
        return inventoryService.getBatchesExpiringSoon(days);
    }
    
    /**
     * Switch to FIFO restocking strategy.
     */
    public void useFIFOStrategy() {
        authService.requirePermission("MANAGE_INVENTORY");
        inventoryService.setRestockingStrategy(new FIFORestockingStrategy());
        logger.info("Switched to FIFO restocking strategy");
    }
    
    /**
     * Switch to expiry-based restocking strategy.
     */
    public void useExpiryBasedStrategy() {
        authService.requirePermission("MANAGE_INVENTORY");
        inventoryService.setRestockingStrategy(new ExpiryBasedRestockingStrategy());
        logger.info("Switched to expiry-based restocking strategy");
    }
    
    /**
     * Update item price.
     * @param itemCode item code
     * @param newPrice new price
     */
    public void updateItemPrice(String itemCode, BigDecimal newPrice) {
        authService.requirePermission("MANAGE_INVENTORY");
        inventoryService.updateItemPrice(itemCode, newPrice);
    }
    
    // ==================== BILLING ====================
    
    /**
     * Create a new bill.
     * @param billType bill type (STORE or ONLINE)
     * @param customer customer (can be null for walk-in)
     * @return created bill
     */
    public Bill createBill(BillType billType, Customer customer) {
        authService.requireLogin();
        return billingService.createBill(billType, customer, authService.getCurrentUser());
    }
    
    /**
     * Add an item to a bill.
     * @param billId bill ID
     * @param item item to add
     * @param quantity quantity
     * @return created bill item
     */
    public BillItem addItemToBill(Integer billId, Item item, int quantity) {
        authService.requireLogin();
        return billingService.addItemToBill(billId, item, quantity);
    }
    
    /**
     * Finalize a bill (ready for payment).
     * @param billId bill ID
     * @return finalized bill
     */
    public Bill finalizeBill(Integer billId) {
        authService.requireLogin();
        return billingService.finalizeBill(billId);
    }
    
    /**
     * Get bill items.
     * @param billId bill ID
     * @return list of bill items
     */
    public List<BillItem> getBillItems(Integer billId) {
        authService.requireLogin();
        return billingService.getBillItems(billId);
    }
    
    /**
     * Cancel a bill.
     * @param billId bill ID
     */
    public void cancelBill(Integer billId) {
        authService.requireLogin();
        billingService.cancelBill(billId);
    }
    
    // ==================== PAYMENT ====================
    
    /**
     * Process cash payment.
     * @param billId bill ID
     * @param amountTendered amount tendered
     * @return payment record
     */
    public Payment processCashPayment(Integer billId, BigDecimal amountTendered) {
        authService.requireLogin();
        return paymentService.processPayment(billId, cashPaymentStrategy, amountTendered);
    }
    
    /**
     * Process card payment.
     * @param billId bill ID
     * @param amountTendered exact amount (should match bill total)
     * @return payment record
     */
    public Payment processCardPayment(Integer billId, BigDecimal amountTendered) {
        authService.requireLogin();
        return paymentService.processPayment(billId, cardPaymentStrategy, amountTendered);
    }
    
    /**
     * Get payments for a bill.
     * @param billId bill ID
     * @return list of payments
     */
    public List<Payment> getPaymentsByBill(Integer billId) {
        authService.requireLogin();
        return paymentService.getPaymentsByBill(billId);
    }
    
    /**
     * Get total payments for a date range.
     * @param startDate start date
     * @param endDate end date
     * @return total amount
     */
    public BigDecimal getTotalPayments(LocalDate startDate, LocalDate endDate) {
        authService.requirePermission("VIEW_REPORTS");
        return paymentService.getTotalPayments(startDate, endDate);
    }
    
    // ==================== REPORTING ====================
    
    /**
     * Generate daily sales report.
     * @param date target date
     * @return report content
     */
    public String generateDailySalesReport(LocalDate date) {
        authService.requirePermission("VIEW_REPORTS");
        String generatedBy = authService.getCurrentUser().getFullName();
        return reportService.generateDailySalesReport(date, generatedBy);
    }
    
    /**
     * Generate monthly sales report.
     * @param year target year
     * @param month target month
     * @return report content
     */
    public String generateMonthlySalesReport(int year, int month) {
        authService.requirePermission("VIEW_REPORTS");
        String generatedBy = authService.getCurrentUser().getFullName();
        return reportService.generateMonthlySalesReport(year, month, generatedBy);
    }
    
    /**
     * Generate date range sales report.
     * @param startDate start date
     * @param endDate end date
     * @param title report title
     * @return report content
     */
    public String generateDateRangeSalesReport(LocalDate startDate, LocalDate endDate, String title) {
        authService.requirePermission("VIEW_REPORTS");
        String generatedBy = authService.getCurrentUser().getFullName();
        return reportService.generateDateRangeSalesReport(startDate, endDate, title, generatedBy);
    }
    
    /**
     * Generate top-selling items report.
     * @param startDate start date
     * @param endDate end date
     * @param limit number of top items
     * @return report content
     */
    public String generateTopSellingItemsReport(LocalDate startDate, LocalDate endDate, int limit) {
        authService.requirePermission("VIEW_REPORTS");
        String generatedBy = authService.getCurrentUser().getFullName();
        return reportService.generateTopSellingItemsReport(startDate, endDate, limit, generatedBy);
    }
    
    // ==================== ADDITIONAL HELPER METHODS ====================
    
    /**
     * Register a new user with role name.
     */
    public User registerUser(String username, String password, String name, String email, String phone, String roleName) {
        // Map role name to role ID
        Integer roleId = switch (roleName.toUpperCase()) {
            case "ADMIN" -> 1;
            case "CASHIER" -> 2;
            case "CUSTOMER" -> 3;
            default -> 3; // Default to customer
        };
        
        return createUser(username, password, name, email, phone, roleId);
    }
    
    /**
     * Delete a user by ID.
     */
    public void deleteUser(Integer userId) {
        // authService.requirePermission("MANAGE_USERS"); // TODO: Fix session state
        userService.deleteUser(userId);
    }
    
    /**
     * Find user by username.
     */
    public User findUserByUsername(String username) {
        authService.requireLogin();
        List<User> allUsers = userService.getAllUsers();
        return allUsers.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Find customer by phone number.
     */
    public Customer findCustomerByPhone(String phone) {
        List<Customer> customers = searchCustomers(phone);
        return customers.isEmpty() ? null : customers.get(0);
    }
    
    /**
     * Get all items (for product management).
     */
    public List<Item> getAllItems() {
        // authService.requireLogin(); // TODO: Fix session state
        return inventoryService.getAllItems();
    }
    
    // ==================== BATCH MANAGEMENT ====================
    
    /**
     * Create a new batch.
     */
    public Batch createBatch(String itemCode, String batchNumber, Integer locationId, 
                            LocalDate receivedDate, LocalDate expiryDate, 
                            java.math.BigDecimal buyingPrice, Integer quantity) {
        return batchService.createBatch(itemCode, batchNumber, locationId, receivedDate, 
                                       expiryDate, buyingPrice, quantity);
    }
    
    /**
     * Transfer stock from one batch to another location.
     */
    public Batch transferStock(Integer fromBatchId, Integer toLocationId, Integer quantity) {
        return batchService.transferStock(fromBatchId, toLocationId, quantity);
    }
    
    /**
     * Adjust batch stock.
     */
    public void adjustBatchStock(Integer batchId, Integer newQuantity) {
        batchService.adjustStock(batchId, newQuantity);
    }
    
    /**
     * Get batches by item code.
     */
    public List<Batch> getBatchesByItemCode(String itemCode) {
        return batchService.getBatchesByItemCode(itemCode);
    }
    
    /**
     * Get batches by location.
     */
    public List<Batch> getBatchesByLocation(Integer locationId) {
        return batchService.getBatchesByLocation(locationId);
    }
    
    /**
     * Get all batches.
     */
    public List<Batch> getAllBatches() {
        return batchService.getAllBatches();
    }
    
    /**
     * Get expiring batches.
     */
    public List<Batch> getExpiringBatches(int withinDays) {
        return batchService.getExpiringBatches(withinDays);
    }
    
    /**
     * Delete a batch.
     */
    public void deleteBatch(Integer batchId) {
        batchService.deleteBatch(batchId);
    }
    
    /**
     * Get total stock for an item.
     */
    public int getTotalStock(String itemCode) {
        return batchService.getTotalStock(itemCode);
    }
    
    // ==================== LOCATION MANAGEMENT ====================
    
    /**
     * Create a new inventory location.
     */
    public InventoryLocation createLocation(String name, String type, String description) {
        return locationService.createLocation(name, type, description);
    }
    
    /**
     * Get all locations.
     */
    public List<InventoryLocation> getAllLocations() {
        return locationService.getAllLocations();
    }
    
    /**
     * Get next batch sequence number for an item.
     * @param itemCode the item code
     * @return the next sequence number
     */
    public int getNextBatchSequence(String itemCode) {
        authService.requireLogin();
        return batchService.getNextBatchSequence(itemCode);
    }
    
    /**
     * Get locations by type.
     */
    public List<InventoryLocation> getLocationsByType(String type) {
        return locationService.getLocationsByType(type);
    }
    
    /**
     * Get store warehouses.
     */
    public List<InventoryLocation> getStoreWarehouses() {
        return locationService.getStoreWarehouses();
    }
    
    /**
     * Get store shelves.
     */
    public List<InventoryLocation> getStoreShelves() {
        return locationService.getStoreShelves();
    }
    
    /**
     * Get online warehouses.
     */
    public List<InventoryLocation> getOnlineWarehouses() {
        return locationService.getOnlineWarehouses();
    }
    
    /**
     * Get location by ID.
     */
    public InventoryLocation getLocationById(Integer locationId) {
        return locationService.getLocationById(locationId);
    }
    
    /**
     * Update location.
     */
    public void updateLocation(Integer locationId, String name, String type, String description) {
        locationService.updateLocation(locationId, name, type, description);
    }
    
    /**
     * Delete location.
     */
    public void deleteLocation(Integer locationId) {
        locationService.deleteLocation(locationId);
    }
}
