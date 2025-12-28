package com.syos;

import com.syos.cli.ConsoleUI;
import com.syos.util.ApplicationLogger;

/**
 * Main application entry point for SYOS Grocery Management System.
 * 
 * This system demonstrates the following design patterns:
 * 1. Singleton Pattern - DatabaseConnection, ConfigurationManager, ApplicationLogger
 * 2. DAO Pattern - Repository interfaces and implementations
 * 3. Factory Method Pattern - DAOFactory, ReportFactory
 * 4. Strategy Pattern - PaymentStrategy, RestockingStrategy
 * 5. Observer Pattern - StockObserver
 * 6. State Pattern - BillState (Open, Paid, Cancelled)
 * 7. Builder Pattern - BillBuilder, ReportBuilder
 * 8. Facade Pattern - SyosSystemFacade
 * 9. Command Pattern - CLI commands
 * 10. Template Method Pattern - Implicit in service methods
 * 
 * SOLID Principles demonstrated throughout:
 * - Single Responsibility Principle (SRP): Each class has one reason to change
 * - Open/Closed Principle (OCP): Open for extension, closed for modification
 * - Liskov Substitution Principle (LSP): Implementations substitutable for interfaces
 * - Interface Segregation Principle (ISP): Focused, role-specific interfaces
 * - Dependency Inversion Principle (DIP): Depend on abstractions, not concretions
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class SyosApplication {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    /**
     * Application entry point.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        logger.info("=".repeat(60));
        logger.info("Starting SYOS Grocery Management System...");
        logger.info("=".repeat(60));
        
        try {
            // Initialize and start console UI
            ConsoleUI consoleUI = new ConsoleUI();
            consoleUI.start();
            
        } catch (Exception e) {
            logger.error("Fatal error during application startup", e);
            System.err.println("\n✗ Fatal error: " + e.getMessage());
            System.err.println("Please check the logs for details.");
            System.exit(1);
        }
        
        logger.info("=".repeat(60));
        logger.info("SYOS Grocery Management System terminated");
        logger.info("=".repeat(60));
    }
}
