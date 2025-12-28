package com.syos.cli.command;

/**
 * Command interface for implementing Command Pattern.
 * Encapsulates user actions as command objects.
 */
public interface Command {
    
    /**
     * Execute the command.
     */
    void execute();
    
    /**
     * Get the command name.
     * @return command name
     */
    String getName();
    
    /**
     * Get the command description.
     * @return command description
     */
    String getDescription();
}
