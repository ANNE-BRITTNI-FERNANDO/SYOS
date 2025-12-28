package com.syos.cli;

import com.syos.cli.command.*;
import com.syos.facade.SyosSystemFacade;
import com.syos.model.User;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu manager for CLI navigation.
 * Manages command dispatch and menu display.
 */
public class MenuManager {
    
    private final Map<String, Command> commands;
    private final Scanner scanner;
    private final SyosSystemFacade facade;
    private final ExitCommand exitCommand;
    
    public MenuManager(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
        this.commands = new LinkedHashMap<>();
        this.exitCommand = new ExitCommand();
        
        initializeCommands();
    }
    
    /**
     * Initialize all available commands.
     */
    private void initializeCommands() {
        commands.put("1", new LoginCommand(facade, scanner));
        commands.put("2", new LogoutCommand(facade));
        commands.put("3", new POSTerminalCommand(facade, scanner));
        commands.put("4", new GenerateReportCommand(facade, scanner));
        commands.put("5", new ManageInventoryCommand(facade, scanner));
        commands.put("0", exitCommand);
    }
    
    /**
     * Display the main menu.
     */
    public void displayMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           SYOS GROCERY MANAGEMENT SYSTEM");
        System.out.println("=".repeat(60));
        
        // Show login status
        if (facade.isLoggedIn()) {
            User currentUser = facade.getCurrentUser();
            String roleName = currentUser.getRole() != null ? currentUser.getRole().getRoleName() : "Unknown";
            System.out.println("Logged in as: " + currentUser.getFullName() + " (" + roleName + ")");
        } else {
            System.out.println("Status: Not logged in");
        }
        
        System.out.println("-".repeat(60));
        System.out.println("\nMAIN MENU:");
        
        if (!facade.isLoggedIn()) {
            // Not logged in - show login option
            System.out.println("  1. Login");
        } else {
            // Logged in - show logout and other options
            System.out.println("  2. Logout");
        }
        
        System.out.println("  3. POS Terminal");
        System.out.println("  4. Generate Report");
        System.out.println("  5. Manage Inventory");
        System.out.println("  0. Exit");
        System.out.println("-".repeat(60));
        System.out.print("Enter your choice: ");
    }
    
    /**
     * Process user input and execute corresponding command.
     * 
     * @return true if application should continue, false if should exit
     */
    public boolean processInput() {
        String choice = scanner.nextLine().trim();
        
        Command command = commands.get(choice);
        
        if (command != null) {
            command.execute();
        } else {
            System.out.println("\n✗ Invalid choice. Please try again.");
        }
        
        return !exitCommand.shouldExit();
    }
}
