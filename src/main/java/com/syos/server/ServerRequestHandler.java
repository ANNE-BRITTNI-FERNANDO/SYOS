package com.syos.server;

import com.syos.facade.SyosSystemFacade;
import com.syos.model.*;
import com.syos.model.enums.BillType;
import com.syos.network.*;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.util.List;

/**
 * Server-side request handler.
 * Processes requests and delegates to SyosSystemFacade (Clean Architecture).
 * 
 * Clean Architecture: Interface Adapters layer
 * - Converts network requests to use case calls
 * - Maintains separation between network layer and business logic
 */
public class ServerRequestHandler implements RequestHandler {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    
    public ServerRequestHandler(SyosSystemFacade facade) {
        this.facade = facade;
    }
    
    @Override
    public Response handle(Request request) {
        logger.debug("Handling request: {} - {}", request.getType(), request.getAction());
        
        try {
            return switch (request.getType()) {
                case LOGIN -> handleLogin(request);
                case LOGOUT -> handleLogout(request);
                case GET_ITEM -> handleGetItem(request);
                case SEARCH_ITEMS -> handleSearchItems(request);
                case GET_STOCK -> handleGetStock(request);
                case CREATE_BILL -> handleCreateBill(request);
                case ADD_ITEM_TO_BILL -> handleAddItemToBill(request);
                case FINALIZE_BILL -> handleFinalizeBill(request);
                case PROCESS_PAYMENT -> handleProcessPayment(request);
                case USER_MANAGEMENT -> handleUserManagement(request);
                case PRODUCT_MANAGEMENT -> handleProductManagement(request);
                case INVENTORY_MANAGEMENT -> handleInventoryManagement(request);
                case CUSTOMER_MANAGEMENT -> handleCustomerManagement(request);
                case REPORTS -> handleReports(request);
                case PING -> handlePing(request);
                case GET_SERVER_STATUS -> handleGetServerStatus(request);
                default -> Response.error(request.getRequestId(), "Unknown request type: " + request.getType());
            };
        } catch (Exception e) {
            logger.error("Error handling request: " + request.getRequestId(), e);
            return Response.error(request.getRequestId(), "Server error: " + e.getMessage(), "SERVER_ERROR");
        }
    }
    
    /**
     * Handle login request.
     */
    private Response handleLogin(Request request) {
        String username = (String) request.getParameter("username");
        String password = (String) request.getParameter("password");
        
        try {
            User user = facade.login(username, password);
            
            // Determine role name from role ID
            String roleName = switch (user.getRoleId()) {
                case 1 -> "ADMIN";
                case 2 -> "CASHIER";
                case 3 -> "CUSTOMER";
                default -> "UNKNOWN";
            };
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Login successful");
            response.addData("user", user);
            response.addData("userId", user.getUserId());
            response.addData("username", user.getUsername());
            response.addData("fullName", user.getFullName());
            response.addData("roleId", user.getRoleId());
            response.addData("roleName", roleName);
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Login failed: " + e.getMessage(), "AUTH_FAILED");
        }
    }
    
    /**
     * Handle logout request.
     */
    private Response handleLogout(Request request) {
        try {
            facade.logout();
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Logout successful");
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Logout failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle get item request.
     */
    private Response handleGetItem(Request request) {
        String itemCode = (String) request.getParameter("itemCode");
        
        try {
            Item item = facade.findItemByCode(itemCode);
            
            if (item == null) {
                return Response.error(request.getRequestId(), "Item not found: " + itemCode, "NOT_FOUND");
            }
            
            logger.debug("Found item: code={}, name={}, price={}", 
                        item.getItemCode(), item.getItemName(), item.getCurrentSellingPrice());
            
            Response response = Response.success(request.getRequestId());
            response.addData("item", item);
            response.addData("itemCode", item.getItemCode());
            response.addData("itemName", item.getItemName());
            response.addData("price", item.getCurrentSellingPrice());
            
            logger.debug("Response data added - itemName: {}, price: {}", 
                        response.getData("itemName"), response.getData("price"));
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error getting item: " + e.getMessage());
        }
    }
    
    /**
     * Handle search items request.
     */
    private Response handleSearchItems(Request request) {
        String searchTerm = (String) request.getParameter("searchTerm");
        
        try {
            List<Item> items = facade.searchItemsByName(searchTerm);
            
            Response response = Response.success(request.getRequestId());
            response.addData("items", items);
            response.addData("count", items.size());
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error searching items: " + e.getMessage());
        }
    }
    
    /**
     * Handle get stock request.
     */
    private Response handleGetStock(Request request) {
        String itemCode = (String) request.getParameter("itemCode");
        
        try {
            int stock = facade.getCurrentStock(itemCode);
            
            Response response = Response.success(request.getRequestId());
            response.addData("stock", stock);
            response.addData("itemCode", itemCode);
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error getting stock: " + e.getMessage());
        }
    }
    
    /**
     * Handle create bill request.
     */
    private Response handleCreateBill(Request request) {
        String billTypeStr = (String) request.getParameter("billType");
        BillType billType = BillType.valueOf(billTypeStr);
        
        try {
            Bill bill = facade.createBill(billType, null);
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Bill created: " + bill.getSerialNo());
            response.addData("bill", bill);
            response.addData("billId", bill.getBillId());
            response.addData("serialNo", bill.getSerialNo());
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error creating bill: " + e.getMessage());
        }
    }
    
    /**
     * Handle add item to bill request.
     */
    private Response handleAddItemToBill(Request request) {
        Integer billId = (Integer) request.getParameter("billId");
        String itemCode = (String) request.getParameter("itemCode");
        Integer quantity = (Integer) request.getParameter("quantity");
        
        try {
            Item item = facade.findItemByCode(itemCode);
            if (item == null) {
                return Response.error(request.getRequestId(), "Item not found: " + itemCode, "NOT_FOUND");
            }
            
            BillItem billItem = facade.addItemToBill(billId, item, quantity);
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Item added to bill");
            response.addData("billItem", billItem);
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error adding item to bill: " + e.getMessage());
        }
    }
    
    /**
     * Handle finalize bill request.
     */
    private Response handleFinalizeBill(Request request) {
        Integer billId = (Integer) request.getParameter("billId");
        
        try {
            Bill bill = facade.finalizeBill(billId);
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Bill finalized");
            response.addData("bill", bill);
            response.addData("subtotal", bill.getSubtotal());
            response.addData("taxAmount", bill.getTaxAmount());
            response.addData("totalAmount", bill.getTotalAmount());
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error finalizing bill: " + e.getMessage());
        }
    }
    
    /**
     * Handle process payment request.
     */
    private Response handleProcessPayment(Request request) {
        Integer billId = (Integer) request.getParameter("billId");
        Object amountParam = request.getParameter("amountTendered");
        
        if (amountParam == null) {
            return Response.error(request.getRequestId(), "Amount tendered is required");
        }
        
        BigDecimal amountTendered = new BigDecimal(amountParam.toString());
        
        try {
            Payment payment = facade.processCashPayment(billId, amountTendered);
            
            Response response = Response.success(request.getRequestId());
            response.setMessage("Payment processed");
            response.addData("payment", payment);
            response.addData("changeAmount", payment.getChangeAmount());
            
            return response;
            
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Error processing payment: " + e.getMessage());
        }
    }
    
    /**
     * Handle ping request.
     */
    private Response handlePing(Request request) {
        Response response = Response.success(request.getRequestId());
        response.setMessage("pong");
        response.addData("serverTime", System.currentTimeMillis());
        return response;
    }
    
    /**
     * Handle get server status request.
     */
    private Response handleGetServerStatus(Request request) {
        Response response = Response.success(request.getRequestId());
        response.setMessage("Server is running");
        response.addData("status", "RUNNING");
        response.addData("serverTime", System.currentTimeMillis());
        return response;
    }
    
    /**
     * Handle user management requests (Admin only).
     */
    private Response handleUserManagement(Request request) {
        String action = request.getAction();
        
        try {
            switch (action) {
                case "registerCustomer":
                case "createUser": {
                    String username = (String) request.getParameter("username");
                    String password = (String) request.getParameter("password");
                    String name = (String) request.getParameter("name");
                    String email = (String) request.getParameter("email");
                    String phone = (String) request.getParameter("phone");
                    String role = (String) request.getParameter("role");
                    
                    // Create user based on role
                    User user = facade.registerUser(username, password, name, email, phone, 
                            role != null ? role : "CUSTOMER");
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("User created successfully");
                    response.addData("userId", user.getUserId());
                    return response;
                }
                
                case "listUsers": {
                    Boolean activeOnly = (Boolean) request.getParameter("activeOnly");
                    List<User> users;
                    if (activeOnly != null && activeOnly) {
                        users = facade.getActiveUsers();
                    } else {
                        users = facade.getAllUsers();
                    }
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("users", users);
                    return response;
                }
                
                case "deleteUser": {
                    Integer userId = (Integer) request.getParameter("userId");
                    facade.deleteUser(userId);
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("User deleted successfully");
                    return response;
                }
                
                default:
                    return Response.error(request.getRequestId(), "Unknown user management action: " + action);
            }
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "User management error: " + e.getMessage());
        }
    }
    
    /**
     * Handle product management requests (Admin only).
     */
    private Response handleProductManagement(Request request) {
        String action = request.getAction();
        
        try {
            switch (action) {
                case "listProducts": {
                    String search = (String) request.getParameter("search");
                    List<Item> items;
                    if (search != null && !search.isEmpty()) {
                        // Try searching by code first
                        Item itemByCode = facade.findItemByCode(search);
                        if (itemByCode != null) {
                            items = java.util.Collections.singletonList(itemByCode);
                        } else {
                            // Fall back to searching by name
                            items = facade.searchItemsByName(search);
                        }
                    } else {
                        items = facade.getAllItems();
                    }
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("products", items);
                    return response;
                }
                
                case "addProduct": {
                    String itemCode = (String) request.getParameter("itemCode");
                    String itemName = (String) request.getParameter("itemName");
                    String description = (String) request.getParameter("description");
                    Integer categoryId = (Integer) request.getParameter("categoryId");
                    java.math.BigDecimal sellingPrice = (java.math.BigDecimal) request.getParameter("sellingPrice");
                    Integer reorderLevel = (Integer) request.getParameter("reorderLevel");
                    
                    Item newItem = facade.createItem(itemCode, itemName, description, categoryId, 
                            sellingPrice, reorderLevel != null ? reorderLevel : 10);
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("Product added successfully");
                    response.addData("item", newItem);
                    return response;
                }
                
                case "findByCode": {
                    String itemCode = (String) request.getParameter("itemCode");
                    Item item = facade.findItemByCode(itemCode);
                    
                    if (item != null) {
                        Response response = Response.success(request.getRequestId());
                        response.addData("itemName", item.getItemName());
                        response.addData("item", item);
                        return response;
                    } else {
                        return Response.error(request.getRequestId(), "Item not found");
                    }
                }
                
                case "listCategories": {
                    // Return categories for dropdown
                    java.util.List<java.util.Map<String, Object>> categories = new java.util.ArrayList<>();
                    
                    java.util.Map<String, Object> cat1 = new java.util.HashMap<>();
                    cat1.put("categoryId", 1);
                    cat1.put("categoryName", "Beverages");
                    categories.add(cat1);
                    
                    java.util.Map<String, Object> cat2 = new java.util.HashMap<>();
                    cat2.put("categoryId", 2);
                    cat2.put("categoryName", "Dairy");
                    categories.add(cat2);
                    
                    java.util.Map<String, Object> cat3 = new java.util.HashMap<>();
                    cat3.put("categoryId", 3);
                    cat3.put("categoryName", "Bakery");
                    categories.add(cat3);
                    
                    java.util.Map<String, Object> cat4 = new java.util.HashMap<>();
                    cat4.put("categoryId", 4);
                    cat4.put("categoryName", "Snacks");
                    categories.add(cat4);
                    
                    java.util.Map<String, Object> cat5 = new java.util.HashMap<>();
                    cat5.put("categoryId", 5);
                    cat5.put("categoryName", "Cleaning");
                    categories.add(cat5);
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("categories", categories);
                    return response;
                }
                
                default:
                    return Response.error(request.getRequestId(), "Unknown product management action: " + action);
            }
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Product management error: " + e.getMessage());
        }
    }
    
    /**
     * Handle inventory management requests (Admin only).
     */
    private Response handleInventoryManagement(Request request) {
        String action = request.getAction();
        
        try {
            switch (action) {
                case "listInventory": {
                    List<Item> items = facade.getAllItems();
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("inventory", items);
                    return response;
                }
                
                case "listInventoryWithLocations": {
                    List<java.util.Map<String, Object>> inventoryData = facade.getInventoryWithLocations();
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("inventory", inventoryData);
                    return response;
                }
                
                case "createBatch": {
                    String itemCode = (String) request.getParameter("itemCode");
                    String batchNumber = (String) request.getParameter("batchNumber");
                    Integer locationId = (Integer) request.getParameter("locationId");
                    String expiryDateStr = (String) request.getParameter("expiryDate");
                    String buyingPriceStr = (String) request.getParameter("buyingPrice");
                    Integer quantity = (Integer) request.getParameter("quantity");
                    
                    // Get item ID from item code
                    Item item = facade.findItemByCode(itemCode);
                    if (item == null) {
                        return Response.error(request.getRequestId(), "Item not found: " + itemCode);
                    }
                    
                    java.time.LocalDate receivedDate = java.time.LocalDate.now();
                    java.time.LocalDate expiryDate;
                    
                    // Parse date - support both dd/MM/yyyy and yyyy-MM-dd formats
                    try {
                        if (expiryDateStr.contains("/")) {
                            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                            expiryDate = java.time.LocalDate.parse(expiryDateStr, formatter);
                        } else {
                            expiryDate = java.time.LocalDate.parse(expiryDateStr);
                        }
                    } catch (Exception e) {
                        return Response.error(request.getRequestId(), "Invalid date format. Use dd/MM/yyyy");
                    }
                    
                    BigDecimal buyingPrice = new BigDecimal(buyingPriceStr);
                    
                    Batch batch = facade.createBatch(itemCode, batchNumber, locationId, 
                                                    receivedDate, expiryDate, buyingPrice, quantity);
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("Batch created successfully");
                    response.addData("batch", batch);
                    return response;
                }
                
                case "listBatches": {
                    List<Batch> batches = facade.getAllBatches();
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("batches", batches);
                    return response;
                }
                
                case "listBatchesByLocation": {
                    Integer locationId = (Integer) request.getParameter("locationId");
                    List<Batch> batches = facade.getBatchesByLocation(locationId);
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("batches", batches);
                    return response;
                }
                
                case "listBatchesByItem": {
                    String itemCode = (String) request.getParameter("itemCode");
                    List<Batch> batches = facade.getBatchesByItemCode(itemCode);
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("batches", batches);
                    return response;
                }
                
                case "listExpiringBatches": {
                    Integer withinDays = (Integer) request.getParameter("withinDays");
                    if (withinDays == null) withinDays = 30;
                    
                    List<Batch> batches = facade.getExpiringBatches(withinDays);
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("batches", batches);
                    return response;
                }
                
                case "transferStock": {
                    Integer fromBatchId = (Integer) request.getParameter("fromBatchId");
                    Integer toLocationId = (Integer) request.getParameter("toLocationId");
                    Integer quantity = (Integer) request.getParameter("quantity");
                    
                    Batch newBatch = facade.transferStock(fromBatchId, toLocationId, quantity);
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("Stock transferred successfully");
                    response.addData("newBatch", newBatch);
                    return response;
                }
                
                case "createLocation": {
                    String name = (String) request.getParameter("name");
                    String type = (String) request.getParameter("type");
                    String description = (String) request.getParameter("description");
                    
                    InventoryLocation location = facade.createLocation(name, type, description);
                    
                    Response response = Response.success(request.getRequestId());
                    response.setMessage("Location created successfully");
                    response.addData("location", location);
                    return response;
                }
                
                case "listLocations": {
                    List<InventoryLocation> locations = facade.getAllLocations();
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("locations", locations);
                    return response;
                }
                
                case "getNextBatchSequence": {
                    String itemCode = (String) request.getParameter("itemCode");
                    int sequence = facade.getNextBatchSequence(itemCode);
                    
                    Response response = Response.success(request.getRequestId());
                    response.addData("sequence", sequence);
                    return response;
                }
                
                default:
                    return Response.error(request.getRequestId(), "Unknown inventory management action: " + action);
            }
        } catch (Exception e) {
            logger.error("Inventory management error", e);
            return Response.error(request.getRequestId(), "Inventory management error: " + e.getMessage());
        }
    }
    
    /**
     * Handle customer management requests.
     */
    private Response handleCustomerManagement(Request request) {
        String action = request.getAction();
        
        try {
            switch (action) {
                case "searchByPhone": {
                    String phone = (String) request.getParameter("phone");
                    Customer customer = facade.findCustomerByPhone(phone);
                    
                    if (customer != null) {
                        Response response = Response.success(request.getRequestId());
                        response.addData("name", customer.getName());
                        response.addData("email", customer.getEmail());
                        response.addData("phone", customer.getPhone());
                        return response;
                    } else {
                        return Response.error(request.getRequestId(), "Customer not found", "NOT_FOUND");
                    }
                }
                
                case "getProfile": {
                    String username = (String) request.getParameter("username");
                    User user = facade.findUserByUsername(username);
                    
                    if (user != null) {
                        Response response = Response.success(request.getRequestId());
                        response.addData("username", user.getUsername());
                        response.addData("name", user.getFullName());
                        response.addData("email", user.getEmail());
                        response.addData("phone", user.getPhoneNumber());
                        return response;
                    } else {
                        return Response.error(request.getRequestId(), "User not found", "NOT_FOUND");
                    }
                }
                
                default:
                    return Response.error(request.getRequestId(), "Unknown customer management action: " + action);
            }
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Customer management error: " + e.getMessage());
        }
    }
    
    /**
     * Handle reports requests (Admin only).
     */
    private Response handleReports(Request request) {
        String action = request.getAction();
        
        try {
            switch (action) {
                case "generate": {
                    String reportType = (String) request.getParameter("reportType");
                    
                    // Simplified report generation
                    Response response = Response.success(request.getRequestId());
                    response.addData("columns", List.of("Column 1", "Column 2", "Column 3"));
                    response.addData("rows", List.of());
                    response.addData("summary", "Report generated successfully (placeholder)");
                    return response;
                }
                
                default:
                    return Response.error(request.getRequestId(), "Unknown reports action: " + action);
            }
        } catch (Exception e) {
            return Response.error(request.getRequestId(), "Reports error: " + e.getMessage());
        }
    }
}
