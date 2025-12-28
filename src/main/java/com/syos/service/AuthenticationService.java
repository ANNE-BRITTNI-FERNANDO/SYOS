package com.syos.service;

import com.syos.exception.AuthenticationException;
import com.syos.exception.ValidationException;
import com.syos.model.Role;
import com.syos.model.User;
import com.syos.repository.RoleRepository;
import com.syos.repository.UserRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.PasswordHasher;
import com.syos.util.Validator;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for authentication and session management.
 * Handles login, logout, and session validation.
 * Implements SRP - focused only on authentication concerns.
 */
public class AuthenticationService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordHasher passwordHasher;
    private User currentUser;
    
    /**
     * Constructor with dependency injection.
     * @param userRepository repository for user data access
     * @param roleRepository repository for role data access
     */
    public AuthenticationService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordHasher = PasswordHasher.getInstance();
        this.currentUser = null;
    }
    
    /**
     * Authenticate user with username and password.
     * 
     * @param username user's username
     * @param password user's plain-text password
     * @return authenticated user
     * @throws AuthenticationException if authentication fails
     */
    public User login(String username, String password) {
        // Validate inputs
        if (!Validator.isValidString(username) || !Validator.isValidString(password)) {
            logger.warn("Login attempt with invalid credentials");
            throw new ValidationException("Username and password cannot be empty");
        }
        
        // Find user by username
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            logger.warn("Login failed: User '{}' not found", username);
            throw new AuthenticationException("Invalid username or password");
        }
        
        User user = userOpt.get();
        
        // Check if user is active
        if (!user.isActive()) {
            logger.warn("Login failed: User '{}' is inactive", username);
            throw new AuthenticationException("User account is inactive. Contact administrator.");
        }
        
        // Verify password
        String storedHash = user.getPasswordHash();
        logger.debug("Stored hash for user '{}': {}", username, storedHash);
        logger.debug("Plain password length: {}", password.length());
        
        if (!passwordHasher.verify(password, storedHash)) {
            logger.warn("Login failed: Invalid password for user '{}'", username);
            logger.debug("Password verification failed - stored hash: {}", storedHash);
            throw new AuthenticationException("Invalid username or password");
        }
        
        // Update last login timestamp
        user.setLastLogin(LocalDateTime.now());
        userRepository.update(user);
        
        // Load user's role
        logger.debug("Attempting to load role with roleId: {}", user.getRoleId());
        Optional<Role> roleOpt = roleRepository.findById(user.getRoleId());
        logger.debug("Role findById returned: {}", roleOpt.isPresent() ? "found" : "empty");
        if (roleOpt.isPresent()) {
            Role loadedRole = roleOpt.get();
            logger.debug("Loaded role: {} with permissions: {}", loadedRole.getName(), loadedRole.getPermissions());
            user.setRole(loadedRole);
        } else {
            logger.warn("Role not found for user '{}' with roleId: {}", username, user.getRoleId());
        }
        
        // Set current user session
        this.currentUser = user;
        
        logger.debug("Checking user role before logging: user.getRole() = {}", user.getRole());
        if (user.getRole() != null) {
            logger.debug("Role name from user object: {}", user.getRole().getName());
        }
        String roleName = user.getRole() != null ? user.getRole().getRoleName() : "Unknown";
        logger.info("User '{}' logged in successfully (Role: {})", user.getUsername(), roleName);
        
        return user;
    }
    
    /**
     * Log out the current user.
     */
    public void logout() {
        if (currentUser != null) {
            logger.info("User '{}' logged out", currentUser.getUsername());
            this.currentUser = null;
        }
    }
    
    /**
     * Get the currently logged-in user.
     * 
     * @return current user or null if no user is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if a user is currently logged in.
     * 
     * @return true if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Require that a user is logged in.
     * 
     * @throws AuthenticationException if no user is logged in
     */
    public void requireLogin() {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You must be logged in to perform this action");
        }
    }
    
    /**
     * Require that the current user has a specific role.
     * 
     * @param roleName required role name
     * @throws AuthenticationException if user doesn't have the role
     */
    public void requireRole(String roleName) {
        requireLogin();
        
        if (!currentUser.getRole().getRoleName().equalsIgnoreCase(roleName)) {
            logger.warn("User '{}' attempted action requiring role '{}' but has role '{}'",
                    currentUser.getUsername(), roleName, currentUser.getRole().getRoleName());
            throw new AuthenticationException("Insufficient permissions. Required role: " + roleName);
        }
    }
    
    /**
     * Check if current user has a specific permission.
     * 
     * @param permission permission to check
     * @return true if user has permission
     */
    public boolean hasPermission(String permission) {
        return isLoggedIn() && 
               userRepository.hasPermission(currentUser.getUserId(), permission);
    }
    
    /**
     * Require that current user has a specific permission.
     * 
     * @param permission required permission
     * @throws AuthenticationException if user doesn't have permission
     */
    public void requirePermission(String permission) {
        requireLogin();
        
        if (!hasPermission(permission)) {
            logger.warn("User '{}' attempted action requiring permission '{}' but lacks it",
                    currentUser.getUsername(), permission);
            throw new AuthenticationException("Insufficient permissions. Required: " + permission);
        }
    }
}
