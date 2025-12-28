package com.syos.cli.command;

import com.syos.facade.SyosSystemFacade;
import com.syos.model.*;
import com.syos.model.enums.BillType;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Professional POS Terminal Command for Store Purchases.
 * Provides a complete point-of-sale interface with item scanning,
 * cart management, checkout, and payment processing.
 */
public class POSTerminalCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final Scanner scanner;
    private final NumberFormat currencyFormatter;
    private final DateTimeFormatter dateTimeFormatter;
    
    // Current transaction state
    private Bill currentBill;
    private final List<POSCartItem> cart;
    private String transactionId;
    
    // Constants
    private static final BigDecimal VAT_RATE = new BigDecimal("0.10"); // 10% VAT
    private static final String CURRENCY = "LKR";
    
    public POSTerminalCommand(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
        this.cart = new ArrayList<>();
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("en", "LK"));
        this.dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    }
    
    @Override
    public void execute() {
        try {
            if (!facade.isLoggedIn()) {
                System.out.println("✗ You must be logged in to use the POS terminal.");
                return;
            }
            
            // Generate transaction ID
            generateTransactionId();
            
            // Create bill
            currentBill = facade.createBill(BillType.STORE, null);
            
            // Display POS header
            displayPOSHeader();
            
            // Main POS loop
            boolean running = true;
            while (running) {
                displayCart();
                displayCommands();
                
                System.out.print("Enter: ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    continue;
                }
                
                // Process command
                if (input.equalsIgnoreCase("q")) {
                    running = handleQuit();
                } else if (input.equalsIgnoreCase("c")) {
                    running = !handleCheckout();
                } else if (input.equalsIgnoreCase("r")) {
                    handleRemoveItem();
                } else {
                    handleAddItem(input);
                }
            }
            
        } catch (Exception e) {
            System.out.println("\n✗ Error in POS terminal: " + e.getMessage());
            logger.error("Error in POS terminal", e);
        }
    }
    
    /**
     * Generate unique transaction ID.
     */
    private void generateTransactionId() {
        LocalDateTime now = LocalDateTime.now();
        String date = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String time = now.format(DateTimeFormatter.ofPattern("HHmmss"));
        this.transactionId = "POS-" + date + "-" + time;
    }
    
    /**
     * Display POS terminal header.
     */
    private void displayPOSHeader() {
        System.out.println("\n" + "=".repeat(71));
        System.out.println(centerText("POS TERMINAL", 71));
        System.out.println("=".repeat(71));
        
        String mode = String.format("Mode: PHYSICAL STORE");
        String trans = String.format("Transaction: %s", transactionId);
        System.out.printf("%-35s %35s\n", mode, trans);
        
        String cashier = String.format("Cashier: %s", facade.getCurrentUser().getFullName());
        String date = String.format("Date: %s", LocalDateTime.now().format(dateTimeFormatter));
        System.out.printf("%-35s %35s\n", cashier, date);
        
        System.out.println("─".repeat(71));
    }
    
    /**
     * Display current cart contents.
     */
    private void displayCart() {
        System.out.println("┌" + "─".repeat(69) + "┐");
        System.out.println("│" + centerText("CURRENT TRANSACTION", 69) + "│");
        System.out.println("├─────────┬──────────────────────────────┬─────┬─────────┬─────────────┤");
        System.out.println("│ Code    │ Item Name                    │ Qty │ Price   │ Total       │");
        System.out.println("├─────────┼──────────────────────────────┼─────┼─────────┼─────────────┤");
        
        if (cart.isEmpty()) {
            System.out.println("│         │                              │     │         │             │");
            System.out.println("│         │" + centerText("EMPTY CART", 30) + "│     │         │             │");
            System.out.println("│         │                              │     │         │             │");
        } else {
            for (POSCartItem cartItem : cart) {
                String code = padRight(cartItem.item.getItemCode(), 7);
                String name = padRight(truncate(cartItem.item.getItemName(), 28), 28);
                String qty = String.format("%3d", cartItem.quantity);
                String price = String.format("%7.2f", cartItem.item.getCurrentSellingPrice());
                String total = String.format("%11.2f", cartItem.getTotal());
                
                System.out.printf("│ %-7s │ %-28s │ %3s │ %7s │ %11s │\n",
                        code, name, qty, price, total);
            }
        }
        
        System.out.println("└─────────┴──────────────────────────────┴─────┴─────────┴─────────────┘");
        
        // Display totals
        BigDecimal subtotal = calculateSubtotal();
        BigDecimal total = subtotal;
        
        System.out.printf("%56s %s %,11.2f\n", "", "Subtotal: " + CURRENCY, subtotal);
        System.out.printf("%56s %s %,11.2f\n", "", "Total: " + CURRENCY, total);
    }
    
    /**
     * Display available commands.
     */
    private void displayCommands() {
        System.out.println("Commands: [CODE] Add item | [r] Remove item | [c] Checkout | [q] Quit");
    }
    
    /**
     * Handle adding an item by code.
     */
    private void handleAddItem(String itemCode) {
        try {
            // Search for item
            Item item = facade.findItemByCode(itemCode.toUpperCase());
            
            if (item == null) {
                System.out.println("✗ Item not found: " + itemCode);
                return;
            }
            
            // Display item details
            System.out.println("Item Found: " + item.getItemCode() + " - " + item.getItemName());
            System.out.printf("Price: %s %.2f\n", CURRENCY, item.getCurrentSellingPrice());
            
            // Get available stock
            int availableStock = facade.getCurrentStock(item.getItemCode());
            System.out.printf("Available Stock: %d units\n", availableStock);
            
            if (availableStock <= 0) {
                System.out.println("✗ Item out of stock!");
                return;
            }
            
            // Get quantity
            System.out.print("Enter quantity [1]: ");
            String qtyInput = scanner.nextLine().trim();
            int quantity = qtyInput.isEmpty() ? 1 : Integer.parseInt(qtyInput);
            
            if (quantity <= 0) {
                System.out.println("✗ Invalid quantity!");
                return;
            }
            
            if (quantity > availableStock) {
                System.out.println("✗ Insufficient stock! Only " + availableStock + " units available.");
                return;
            }
            
            // Check if item already in cart
            POSCartItem existingItem = findInCart(item.getItemCode());
            if (existingItem != null) {
                int newQty = existingItem.quantity + quantity;
                if (newQty > availableStock) {
                    System.out.println("✗ Cannot add. Total would exceed available stock!");
                    return;
                }
                existingItem.quantity = newQty;
                System.out.printf("✓ Updated: %d x %s @ %s %.2f\n",
                        existingItem.quantity, item.getItemName(), CURRENCY, item.getCurrentSellingPrice());
            } else {
                POSCartItem cartItem = new POSCartItem(item, quantity);
                cart.add(cartItem);
                System.out.printf("✓ Added: %d x %s @ %s %.2f\n",
                        quantity, item.getItemName(), CURRENCY, item.getCurrentSellingPrice());
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid quantity!");
        } catch (Exception e) {
            System.out.println("✗ Error adding item: " + e.getMessage());
            logger.error("Error adding item to cart", e);
        }
    }
    
    /**
     * Handle removing items from cart.
     */
    private void handleRemoveItem() {
        if (cart.isEmpty()) {
            System.out.println("✗ Cart is empty!");
            return;
        }
        
        System.out.println("\nRemove Item Options:");
        System.out.println("1. Remove by item number (position in cart)");
        System.out.println("2. Remove by product code");
        System.out.print("Select option [1-2]: ");
        
        String option = scanner.nextLine().trim();
        
        if (option.equals("1")) {
            removeByPosition();
        } else if (option.equals("2")) {
            removeByCode();
        } else {
            System.out.println("✗ Invalid option!");
        }
    }
    
    /**
     * Remove item by position in cart.
     */
    private void removeByPosition() {
        System.out.println("Current items:");
        for (int i = 0; i < cart.size(); i++) {
            POSCartItem item = cart.get(i);
            System.out.printf("%d. %s - %s (Qty: %d)\n",
                    i + 1, item.item.getItemCode(), item.item.getItemName(), item.quantity);
        }
        
        System.out.print("Remove item number [1-" + cart.size() + "]: ");
        try {
            int position = Integer.parseInt(scanner.nextLine().trim()) - 1;
            
            if (position < 0 || position >= cart.size()) {
                System.out.println("✗ Invalid item number!");
                return;
            }
            
            POSCartItem item = cart.get(position);
            
            System.out.println("Select removal type:");
            System.out.println("1. Remove all quantities (" + item.quantity + " units)");
            System.out.println("2. Remove specific quantity");
            System.out.print("Select [1-2]: ");
            
            String removeType = scanner.nextLine().trim();
            
            if (removeType.equals("1")) {
                cart.remove(position);
                System.out.printf("✓ Removed: %s\n", item.item.getItemName());
            } else if (removeType.equals("2")) {
                System.out.print("Enter quantity to remove [1-" + item.quantity + "]: ");
                int qtyToRemove = Integer.parseInt(scanner.nextLine().trim());
                
                if (qtyToRemove <= 0 || qtyToRemove > item.quantity) {
                    System.out.println("✗ Invalid quantity!");
                    return;
                }
                
                item.quantity -= qtyToRemove;
                System.out.printf("✓ Removed: %d x %s\n", qtyToRemove, item.item.getItemName());
                
                if (item.quantity > 0) {
                    System.out.printf("✓ Remaining: %d x %s\n", item.quantity, item.item.getItemName());
                } else {
                    cart.remove(position);
                }
            } else {
                System.out.println("✗ Invalid option!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input!");
        }
    }
    
    /**
     * Remove item by code.
     */
    private void removeByCode() {
        System.out.print("Enter product code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        
        POSCartItem item = findInCart(code);
        if (item == null) {
            System.out.println("✗ Item not found in cart!");
            return;
        }
        
        cart.remove(item);
        System.out.printf("✓ Removed: %s\n", item.item.getItemName());
    }
    
    /**
     * Handle checkout process.
     */
    private boolean handleCheckout() {
        if (cart.isEmpty()) {
            System.out.println("✗ Cannot checkout with empty cart!");
            return false;
        }
        
        try {
            System.out.println("\n" + "=".repeat(71));
            System.out.println(centerText("CHECKOUT", 71));
            System.out.println("=".repeat(71));
            System.out.printf("Transaction: %-35s Date: %s\n",
                    transactionId, LocalDateTime.now().format(dateTimeFormatter));
            
            // Display final bill
            displayFinalBill();
            
            // Add items to bill
            for (POSCartItem cartItem : cart) {
                facade.addItemToBill(currentBill.getBillId(), cartItem.item, cartItem.quantity);
            }
            
            // Finalize bill
            currentBill = facade.finalizeBill(currentBill.getBillId());
            
            // Process payment
            BigDecimal total = calculateTotal();
            processPayment(total);
            
            System.out.println("\n✓ Transaction completed successfully!");
            System.out.println("✓ Bill saved: " + currentBill.getSerialNo());
            
            // Ask to start new transaction
            System.out.print("\nStart new transaction? [y/n]: ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                cart.clear();
                generateTransactionId();
                currentBill = facade.createBill(BillType.STORE, null);
                return false; // Continue POS
            }
            
            return true; // Exit POS
            
        } catch (Exception e) {
            System.out.println("✗ Checkout failed: " + e.getMessage());
            logger.error("Checkout failed", e);
            return false;
        }
    }
    
    /**
     * Display final bill before payment.
     */
    private void displayFinalBill() {
        System.out.println("\nFINAL BILL:");
        System.out.println("┌─────────┬──────────────────────────────┬─────┬─────────┬─────────────┐");
        System.out.println("│ Code    │ Item Name                    │ Qty │ Price   │ Total       │");
        System.out.println("├─────────┼──────────────────────────────┼─────┼─────────┼─────────────┤");
        
        for (POSCartItem cartItem : cart) {
            String code = padRight(cartItem.item.getItemCode(), 7);
            String name = padRight(truncate(cartItem.item.getItemName(), 28), 28);
            String qty = String.format("%3d", cartItem.quantity);
            String price = String.format("%7.2f", cartItem.item.getCurrentSellingPrice());
            String total = String.format("%11.2f", cartItem.getTotal());
            
            System.out.printf("│ %-7s │ %-28s │ %3s │ %7s │ %11s │\n",
                    code, name, qty, price, total);
        }
        
        System.out.println("└─────────┴──────────────────────────────┴─────┴─────────┴─────────────┘");
        
        BigDecimal subtotal = calculateSubtotal();
        BigDecimal vat = subtotal.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(vat);
        
        System.out.printf("%50s %s %,11.2f\n", "", "Subtotal: " + CURRENCY, subtotal);
        System.out.printf("%50s %s %,11.2f\n", "", "VAT (10%): " + CURRENCY, vat);
        System.out.printf("%50s %s %,11.2f\n", "", "TOTAL AMOUNT: " + CURRENCY, total);
    }
    
    /**
     * Process payment.
     */
    private void processPayment(BigDecimal total) {
        System.out.println("\nPayment (Cash Only):");
        System.out.print("Enter cash received: ");
        
        try {
            BigDecimal cashReceived = new BigDecimal(scanner.nextLine().trim());
            
            if (cashReceived.compareTo(total) < 0) {
                System.out.println("✗ Insufficient payment!");
                processPayment(total); // Retry
                return;
            }
            
            BigDecimal change = cashReceived.subtract(total);
            
            System.out.printf("%50s %s %,11.2f\n", "", "Cash Received: " + CURRENCY, cashReceived);
            System.out.printf("%50s %s %,11.2f\n", "", "Change Return: " + CURRENCY, change);
            
            System.out.print("\nConfirm transaction? [y/n]: ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (!confirm.equals("y")) {
                System.out.println("✗ Transaction cancelled!");
                throw new RuntimeException("Transaction cancelled by user");
            }
            
            // Process payment through facade
            facade.processCashPayment(currentBill.getBillId(), cashReceived);
            
            System.out.println("✓ Payment processed successfully");
            System.out.println("✓ Stock updated");
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid amount!");
            processPayment(total); // Retry
        }
    }
    
    /**
     * Handle quit command.
     */
    private boolean handleQuit() {
        if (!cart.isEmpty()) {
            System.out.print("Cart has items. Are you sure you want to quit? [y/n]: ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (!confirm.equals("y")) {
                return true; // Continue POS
            }
            
            // Cancel bill if exists
            if (currentBill != null) {
                try {
                    facade.cancelBill(currentBill.getBillId());
                } catch (Exception e) {
                    logger.error("Error cancelling bill on quit", e);
                }
            }
        }
        
        System.out.println("✓ Exiting POS Terminal");
        return false; // Exit POS
    }
    
    /**
     * Calculate subtotal of cart.
     */
    private BigDecimal calculateSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (POSCartItem item : cart) {
            subtotal = subtotal.add(item.getTotal());
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate total including VAT.
     */
    private BigDecimal calculateTotal() {
        BigDecimal subtotal = calculateSubtotal();
        BigDecimal vat = subtotal.multiply(VAT_RATE);
        return subtotal.add(vat).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Find item in cart by code.
     */
    private POSCartItem findInCart(String itemCode) {
        for (POSCartItem item : cart) {
            if (item.item.getItemCode().equalsIgnoreCase(itemCode)) {
                return item;
            }
        }
        return null;
    }
    
    /**
     * Helper method to center text.
     */
    private String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text + " ".repeat(Math.max(0, width - text.length() - padding));
    }
    
    /**
     * Helper method to pad right.
     */
    private String padRight(String text, int length) {
        if (text.length() >= length) {
            return text.substring(0, length);
        }
        return text + " ".repeat(length - text.length());
    }
    
    /**
     * Helper method to truncate text.
     */
    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
    
    @Override
    public String getName() {
        return "POS Terminal";
    }
    
    @Override
    public String getDescription() {
        return "Professional point-of-sale terminal for store purchases";
    }
    
    /**
     * Inner class to represent cart items.
     */
    private static class POSCartItem {
        Item item;
        int quantity;
        
        POSCartItem(Item item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }
        
        BigDecimal getTotal() {
            return item.getCurrentSellingPrice()
                    .multiply(new BigDecimal(quantity))
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }
}
