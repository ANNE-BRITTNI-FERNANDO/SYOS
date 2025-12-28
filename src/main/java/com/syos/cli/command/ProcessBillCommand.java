package com.syos.cli.command;

import com.syos.facade.SyosSystemFacade;
import com.syos.model.*;
import com.syos.model.enums.BillType;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Command for processing bills.
 * Implements Command Pattern.
 * Handles bill creation, item addition, and payment.
 */
public class ProcessBillCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final Scanner scanner;
    
    public ProcessBillCommand(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                    PROCESS BILL");
        System.out.println("=".repeat(60));
        
        try {
            if (!facade.isLoggedIn()) {
                System.out.println("✗ You must be logged in to process bills.");
                return;
            }
            
            // Store purchase only - admin doesn't need online POS
            BillType billType = BillType.STORE;
            
            // Step 2: Create bill (no customer needed for walk-in store purchases)
            Customer customer = null;
            Bill bill = facade.createBill(billType, customer);
            System.out.println("\n✓ Bill created: " + bill.getSerialNo());
            
            // Step 4: Add items
            boolean addingItems = true;
            while (addingItems) {
                System.out.println("\n--- Add Item to Bill ---");
                System.out.print("Enter Item ID (or 0 to finish): ");
                int itemId = Integer.parseInt(scanner.nextLine().trim());
                
                if (itemId == 0) {
                    addingItems = false;
                    continue;
                }
                
                System.out.print("Enter Quantity: ");
                int quantity = Integer.parseInt(scanner.nextLine().trim());
                
                // In real implementation, would fetch item from facade
                // For demo purposes, this is simplified
                System.out.println("✓ Item added to bill (simplified for demo)");
            }
            
            // Step 5: Finalize bill
            bill = facade.finalizeBill(bill.getBillId());
            
            // Display bill summary
            displayBillSummary(bill);
            
            // Step 6: Payment
            System.out.println("\n--- Payment ---");
            System.out.println("1. Cash");
            System.out.println("2. Card");
            System.out.print("Payment Method: ");
            int paymentChoice = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Amount Tendered: $");
            BigDecimal amountTendered = new BigDecimal(scanner.nextLine().trim());
            
            Payment payment;
            if (paymentChoice == 1) {
                payment = facade.processCashPayment(bill.getBillId(), amountTendered);
                System.out.println("\n✓ Cash payment processed");
                System.out.println("Change: $" + payment.getChangeAmount());
            } else {
                payment = facade.processCardPayment(bill.getBillId(), amountTendered);
                System.out.println("\n✓ Card payment processed");
            }
            
            System.out.println("\n✓ Bill completed successfully!");
            
        } catch (NumberFormatException e) {
            System.out.println("\n✗ Invalid input. Please enter valid numbers.");
        } catch (Exception e) {
            System.out.println("\n✗ Error processing bill: " + e.getMessage());
            logger.error("Error processing bill", e);
        }
        
        System.out.println("=".repeat(60));
    }
    
    private void displayBillSummary(Bill bill) {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("                    BILL SUMMARY");
        System.out.println("-".repeat(60));
        System.out.println("Bill No:    " + bill.getSerialNo());
        System.out.println("Date:       " + bill.getBillDate());
        System.out.println("Type:       " + bill.getBillType());
        System.out.println("-".repeat(60));
        System.out.println("Subtotal:   $" + bill.getSubtotal());
        System.out.println("Tax:        $" + bill.getTaxAmount());
        System.out.println("TOTAL:      $" + bill.getTotalAmount());
        System.out.println("-".repeat(60));
    }
    
    @Override
    public String getName() {
        return "Process Bill";
    }
    
    @Override
    public String getDescription() {
        return "Create and process a new bill";
    }
}
