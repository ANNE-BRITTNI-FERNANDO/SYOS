package com.syos.cli.command;

import com.syos.util.ApplicationLogger;

/**
 * Command for exiting the application.
 * Implements Command Pattern.
 */
public class ExitCommand implements Command {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private boolean shouldExit = false;
    
    @Override
    public void execute() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("    Thank you for using SYOS Grocery System!");
        System.out.println("=".repeat(50));
        logger.info("Application exiting");
        shouldExit = true;
    }
    
    public boolean shouldExit() {
        return shouldExit;
    }
    
    @Override
    public String getName() {
        return "Exit";
    }
    
    @Override
    public String getDescription() {
        return "Exit the application";
    }
}
