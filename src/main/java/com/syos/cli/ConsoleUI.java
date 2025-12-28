package com.syos.cli;

import com.syos.facade.SyosSystemFacade;
import com.syos.util.ApplicationLogger;

import java.util.Scanner;

/**
 * Console User Interface for SYOS Grocery Management System.
 * Provides interactive CLI for system operations.
 */
public class ConsoleUI {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final MenuManager menuManager;
    private final Scanner scanner;
    
    /**
     * Constructor - initializes UI components.
     */
    public ConsoleUI() {
        logger.info("Initializing Console UI...");
        
        this.facade = new SyosSystemFacade();
        this.scanner = new Scanner(System.in);
        this.menuManager = new MenuManager(facade, scanner);
        
        logger.info("Console UI initialized");
    }
    
    /**
     * Start the CLI application loop.
     */
    public void start() {
        displayWelcomeBanner();
        
        boolean running = true;
        
        while (running) {
            try {
                menuManager.displayMenu();
                running = menuManager.processInput();
                
            } catch (Exception e) {
                System.out.println("\n✗ An error occurred: " + e.getMessage());
                logger.error("Error in main application loop", e);
                
                // Ask if user wants to continue
                System.out.print("\nContinue? (Y/N): ");
                String response = scanner.nextLine().trim();
                if (!response.equalsIgnoreCase("Y")) {
                    running = false;
                }
            }
        }
        
        cleanup();
    }
    
    /**
     * Display welcome banner.
     */
    private void displayWelcomeBanner() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println();
        System.out.println("     ███████╗██╗   ██╗ ██████╗ ███████╗");
        System.out.println("     ██╔════╝╚██╗ ██╔╝██╔═══██╗██╔════╝");
        System.out.println("     ███████╗ ╚████╔╝ ██║   ██║███████╗");
        System.out.println("     ╚════██║  ╚██╔╝  ██║   ██║╚════██║");
        System.out.println("     ███████║   ██║   ╚██████╔╝███████║");
        System.out.println("     ╚══════╝   ╚═╝    ╚═════╝ ╚══════╝");
        System.out.println();
        System.out.println("          GROCERY MANAGEMENT SYSTEM");
        System.out.println("              Version 1.0.0");
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("\nWelcome! Please log in to continue.");
    }
    
    /**
     * Cleanup resources before exit.
     */
    private void cleanup() {
        System.out.println("\nCleaning up resources...");
        
        // Logout if still logged in
        if (facade.isLoggedIn()) {
            facade.logout();
        }
        
        // Close scanner
        scanner.close();
        
        logger.info("Application shutdown complete");
        System.out.println("✓ Goodbye!");
    }
}
