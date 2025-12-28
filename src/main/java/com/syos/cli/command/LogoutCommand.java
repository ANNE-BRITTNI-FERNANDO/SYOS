package com.syos.cli.command;

import com.syos.facade.SyosSystemFacade;
import com.syos.util.ApplicationLogger;

/**
 * Command for user logout.
 * Implements Command Pattern.
 */
public class LogoutCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final SyosSystemFacade facade;
    
    public LogoutCommand(SyosSystemFacade facade) {
        this.facade = facade;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("               LOGOUT");
        System.out.println("=".repeat(50));
        
        try {
            if (!facade.isLoggedIn()) {
                System.out.println("You are not logged in.");
            } else {
                String username = facade.getCurrentUser().getUsername();
                facade.logout();
                System.out.println("✓ Logged out successfully. Goodbye, " + username + "!");
            }
        } catch (Exception e) {
            System.out.println("✗ Error during logout: " + e.getMessage());
            logger.error("Error during logout", e);
        }
        
        System.out.println("=".repeat(50));
    }
    
    @Override
    public String getName() {
        return "Logout";
    }
    
    @Override
    public String getDescription() {
        return "Log out from the system";
    }
}
