package com.syos.cli.command;

import com.syos.facade.SyosSystemFacade;
import com.syos.util.ApplicationLogger;

import java.time.LocalDate;
import java.util.Scanner;

/**
 * Command for generating reports.
 * Implements Command Pattern.
 */
public class GenerateReportCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final Scanner scanner;
    
    public GenerateReportCommand(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                  GENERATE REPORT");
        System.out.println("=".repeat(60));
        
        try {
            if (!facade.isLoggedIn()) {
                System.out.println("✗ You must be logged in to generate reports.");
                return;
            }
            
            System.out.println("\nSelect Report Type:");
            System.out.println("1. Daily Sales Report");
            System.out.println("2. Monthly Sales Report");
            System.out.println("3. Date Range Sales Report");
            System.out.println("4. Top Selling Items");
            System.out.print("Choice: ");
            
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            String report;
            switch (choice) {
                case 1:
                    report = generateDailyReport();
                    break;
                case 2:
                    report = generateMonthlyReport();
                    break;
                case 3:
                    report = generateDateRangeReport();
                    break;
                case 4:
                    report = generateTopSellingReport();
                    break;
                default:
                    System.out.println("✗ Invalid choice");
                    return;
            }
            
            System.out.println("\n" + report);
            
        } catch (NumberFormatException e) {
            System.out.println("\n✗ Invalid input. Please enter valid numbers.");
        } catch (Exception e) {
            System.out.println("\n✗ Error generating report: " + e.getMessage());
            logger.error("Error generating report", e);
        }
        
        System.out.println("=".repeat(60));
    }
    
    private String generateDailyReport() {
        System.out.print("\nEnter date (YYYY-MM-DD) or press Enter for today: ");
        String dateStr = scanner.nextLine().trim();
        
        LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);
        
        return facade.generateDailySalesReport(date);
    }
    
    private String generateMonthlyReport() {
        System.out.print("\nEnter year: ");
        int year = Integer.parseInt(scanner.nextLine().trim());
        
        System.out.print("Enter month (1-12): ");
        int month = Integer.parseInt(scanner.nextLine().trim());
        
        return facade.generateMonthlySalesReport(year, month);
    }
    
    private String generateDateRangeReport() {
        System.out.print("\nEnter start date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine().trim());
        
        System.out.print("Enter end date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());
        
        return facade.generateDateRangeSalesReport(startDate, endDate, "Custom Sales Report");
    }
    
    private String generateTopSellingReport() {
        System.out.print("\nEnter start date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine().trim());
        
        System.out.print("Enter end date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());
        
        System.out.print("Enter number of top items to show: ");
        int limit = Integer.parseInt(scanner.nextLine().trim());
        
        return facade.generateTopSellingItemsReport(startDate, endDate, limit);
    }
    
    @Override
    public String getName() {
        return "Generate Report";
    }
    
    @Override
    public String getDescription() {
        return "Generate sales and inventory reports";
    }
}
