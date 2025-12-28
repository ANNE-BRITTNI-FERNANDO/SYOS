package com.syos.cli.command;

import com.syos.facade.SyosSystemFacade;
import com.syos.model.Batch;
import com.syos.model.Item;
import com.syos.util.ApplicationLogger;

import java.util.List;
import java.util.Scanner;

/**
 * Command for managing inventory.
 * Implements Command Pattern.
 */
public class ManageInventoryCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final Scanner scanner;
    
    public ManageInventoryCommand(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                INVENTORY MANAGEMENT");
        System.out.println("=".repeat(60));
        
        try {
            if (!facade.isLoggedIn()) {
                System.out.println("✗ You must be logged in to manage inventory.");
                return;
            }
            
            System.out.println("\nSelect Action:");
            System.out.println("1. View Reorder Alerts");
            System.out.println("2. View Expiring Items");
            System.out.println("3. Switch to FIFO Strategy");
            System.out.println("4. Switch to Expiry-Based Strategy");
            System.out.print("Choice: ");
            
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            switch (choice) {
                case 1:
                    viewReorderAlerts();
                    break;
                case 2:
                    viewExpiringItems();
                    break;
                case 3:
                    facade.useFIFOStrategy();
                    System.out.println("\n✓ Switched to FIFO restocking strategy");
                    break;
                case 4:
                    facade.useExpiryBasedStrategy();
                    System.out.println("\n✓ Switched to expiry-based restocking strategy");
                    break;
                default:
                    System.out.println("✗ Invalid choice");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("\n✗ Invalid input. Please enter valid numbers.");
        } catch (Exception e) {
            System.out.println("\n✗ Error managing inventory: " + e.getMessage());
            logger.error("Error managing inventory", e);
        }
        
        System.out.println("=".repeat(60));
    }
    
    private void viewReorderAlerts() {
        List<Item> itemsNeedingReorder = facade.getItemsNeedingReorder();
        
        if (itemsNeedingReorder.isEmpty()) {
            System.out.println("\n✓ All items are adequately stocked!");
        } else {
            System.out.println("\n⚠️  REORDER ALERTS:");
            System.out.println("-".repeat(60));
            System.out.println(String.format("%-10s %-30s %-15s %-15s",
                    "Item ID", "Item Name", "Current Stock", "Reorder Level"));
            System.out.println("-".repeat(60));
            
            for (Item item : itemsNeedingReorder) {
                int currentStock = facade.getCurrentStock(item.getItemCode());
                System.out.println(String.format("%-10s %-30s %-15d %-15d",
                        item.getItemCode(), item.getItemName(),
                        currentStock, item.getReorderLevel()));
            }
        }
    }
    
    private void viewExpiringItems() {
        System.out.print("\nEnter days threshold (e.g., 7 for items expiring in next 7 days): ");
        int days = Integer.parseInt(scanner.nextLine().trim());
        
        List<Batch> expiringBatches = facade.getBatchesExpiringSoon(days);
        
        if (expiringBatches.isEmpty()) {
            System.out.println("\n✓ No items expiring in the next " + days + " days");
        } else {
            System.out.println("\n⚠️  EXPIRING ITEMS (Next " + days + " days):");
            System.out.println("-".repeat(60));
            System.out.println(String.format("%-10s %-30s %-15s %-15s",
                    "Batch ID", "Item Name", "Stock", "Expiry Date"));
            System.out.println("-".repeat(60));
            
            for (Batch batch : expiringBatches) {
                System.out.println(String.format("%-10d %-30s %-15d %-15s",
                        batch.getBatchId(), batch.getItem().getItemName(),
                        batch.getCurrentStock(), batch.getExpiryDate()));
            }
        }
    }
    
    @Override
    public String getName() {
        return "Manage Inventory";
    }
    
    @Override
    public String getDescription() {
        return "View stock alerts and manage inventory settings";
    }
}
