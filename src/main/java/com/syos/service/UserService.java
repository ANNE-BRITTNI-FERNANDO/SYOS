package com.syos.service;

import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.Role;
import com.syos.model.User;
import com.syos.repository.RoleRepository;
import com.syos.repository.UserRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.PasswordHasher;
import com.syos.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Service for user management operations.
 * Handles CRUD operations for users and role assignments.
 * Implements SRP - focused only on user management.
 */
public class UserService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordHasher passwordHasher;
    
    /**
     * Constructor with dependency injection.
     * @param userRepository repository for user data access
     * @param roleRepository repository for role data access
     */
    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordHasher = PasswordHasher.getInstance();
    }
    
    /**
     * Create a new user.
     * 
     * @param username user's username
     * @param password user's plain-text password
     * @param fullName user's full name
     * @param email user's email
     * @param phoneNumber user's phone number
     * @param roleId user's role ID
     * @return created user
     */
    public User createUser(String username, String password, String fullName,
                          String email, String phoneNumber, Integer roleId) {
        // Validate inputs
        validateUserInput(username, password, fullName, email, phoneNumber);
        
        // Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ValidationException("Username '" + username + "' already exists");
        }
        
        // Check if email already exists
        if (Validator.isValidString(email) && userRepository.findByEmail(email).isPresent()) {
            throw new ValidationException("Email '" + email + "' is already registered");
        }
        
        // Verify role exists
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role with ID " + roleId + " not found"));
        
        // Hash password
        String passwordHash = passwordHasher.hash(password);
        
        // Create user object
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordHash);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setRole(role);
        user.setActive(true);
        
        // Save to database
        User createdUser = userRepository.create(user);
        logger.info("Created new user: '{}' with role '{}'", username, role.getRoleName());
        
        return createdUser;
    }
    
    /**
     * Update an existing user.
     * 
     * @param userId user ID
     * @param fullName new full name
     * @param email new email
     * @param phoneNumber new phone number
     * @return updated user
     */
    public User updateUser(Integer userId, String fullName, String email, String phoneNumber) {
        User user = getUserById(userId);
        
        // Validate inputs
        if (!Validator.isValidString(fullName)) {
            throw new ValidationException("Full name cannot be empty");
        }
        
        if (Validator.isValidString(email) && !Validator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        
        // Check if email is taken by another user
        if (Validator.isValidString(email)) {
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getUserId().equals(userId)) {
                throw new ValidationException("Email '" + email + "' is already registered");
            }
        }
        
        // Update fields
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        
        userRepository.update(user);
        logger.info("Updated user: '{}'", user.getUsername());
        
        return user;
    }
    
    /**
     * Change a user's password.
     * 
     * @param userId user ID
     * @param currentPassword current password
     * @param newPassword new password
     */
    public void changePassword(Integer userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        
        // Verify current password
        if (!passwordHasher.verify(currentPassword, user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect");
        }
        
        // Validate new password
        if (!Validator.isValidString(newPassword) || newPassword.length() < 6) {
            throw new ValidationException("New password must be at least 6 characters long");
        }
        
        // Hash and update password
        String newPasswordHash = passwordHasher.hash(newPassword);
        user.setPasswordHash(newPasswordHash);
        userRepository.update(user);
        
        logger.info("Password changed for user: '{}'", user.getUsername());
    }
    
    /**
     * Deactivate a user account.
     * 
     * @param userId user ID
     */
    public void deactivateUser(Integer userId) {
        User user = getUserById(userId);
        user.setActive(false);
        userRepository.update(user);
        logger.info("Deactivated user: '{}'", user.getUsername());
    }
    
    /**
     * Activate a user account.
     * 
     * @param userId user ID
     */
    public void activateUser(Integer userId) {
        User user = getUserById(userId);
        user.setActive(true);
        userRepository.update(user);
        logger.info("Activated user: '{}'", user.getUsername());
    }
    
    /**
     * Change a user's role.
     * 
     * @param userId user ID
     * @param newRoleId new role ID
     */
    public void changeUserRole(Integer userId, Integer newRoleId) {
        User user = getUserById(userId);
        Role newRole = roleRepository.findById(newRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role with ID " + newRoleId + " not found"));
        
        String oldRole = user.getRole().getRoleName();
        user.setRole(newRole);
        userRepository.update(user);
        
        logger.info("Changed role for user '{}' from '{}' to '{}'",
                user.getUsername(), oldRole, newRole.getRoleName());
    }
    
    /**
     * Get user by ID.
     * 
     * @param userId user ID
     * @return user
     * @throws ResourceNotFoundException if user not found
     */
    public User getUserById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with ID " + userId + " not found"));
    }
    
    /**
     * Get user by username.
     * 
     * @param username username
     * @return user
     * @throws ResourceNotFoundException if user not found
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User '" + username + "' not found"));
    }
    
    /**
     * Get all users.
     * 
     * @return list of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Get all users with a specific role.
     * 
     * @param roleId role ID
     * @return list of users with that role
     */
    public List<User> getUsersByRole(Integer roleId) {
        return userRepository.findByRoleId(roleId);
    }
    
    /**
     * Get all active users.
     * 
     * @return list of active users
     */
    public List<User> getActiveUsers() {
        return userRepository.findActiveUsers();
    }
    
    /**
     * Validate user input.
     */
    private void validateUserInput(String username, String password, String fullName,
                                   String email, String phoneNumber) {
        if (!Validator.isValidString(username) || username.length() < 3) {
            throw new ValidationException("Username must be at least 3 characters long");
        }
        
        if (!Validator.isValidString(password) || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }
        
        if (!Validator.isValidString(fullName)) {
            throw new ValidationException("Full name cannot be empty");
        }
        
        if (Validator.isValidString(email) && !Validator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        
        if (Validator.isValidString(phoneNumber) && !Validator.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Invalid phone number format");
        }
    }
    
    /**
     * Delete a user by ID.
     * 
     * @param userId user ID to delete
     */
    public void deleteUser(Integer userId) {
        if (userId == null) {
            throw new ValidationException("User ID is required");
        }
        
        // Soft delete - deactivate user instead of hard delete
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setIsActive(false);
            userRepository.update(user);
            logger.info("Deactivated (soft deleted) user: '{}' (ID: {})", user.getUsername(), userId);
        }
    }
}
