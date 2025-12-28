package com.syos.cli.command;

import com.syos.exception.AuthenticationException;
import com.syos.facade.SyosSystemFacade;
import com.syos.model.User;
import com.syos.util.ApplicationLogger;

import java.util.Scanner;

/**
 * Command for user login.
 * Implements Command Pattern.
 */
public class LoginCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    private final Scanner scanner;
    
    public LoginCommand(SyosSystemFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("               LOGIN");
        System.out.println("=".repeat(50));
        
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            User user = facade.login(username, password);
            
            System.out.println("\n✓ Login successful!");
            String roleName = user.getRole() != null ? user.getRole().getRoleName() : "Unknown";
            System.out.println("Welcome, " + user.getFullName() + " (" + roleName + ")");
            
        } catch (AuthenticationException e) {
            System.out.println("\n✗ Login failed: " + e.getMessage());
            logger.error("Login failed", e);
        } catch (Exception e) {
            System.out.println("\n✗ Unexpected error: " + e.getMessage());
            logger.error("Unexpected error during login", e);
        }
        
        System.out.println("=".repeat(50));
    }
    
    @Override
    public String getName() {
        return "Login";
    }
    
    @Override
    public String getDescription() {
        return "Log in to the system";
    }
}
