package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.User;

/**
 * Repository interface for User entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface UserRepository {
    
    /**
     * Find a user by ID.
     * @param userId the user ID
     * @return Optional containing the user if found
     */
    Optional<User> findById(Integer userId);
    
    /**
     * Find users by role ID.
     * @param roleId the role ID
     * @return list of users with the specified role
     */
    List<User> findByRoleId(Integer roleId);
    
    /**
     * Find all active users.
     * @return list of active users
     */
    List<User> findActiveUsers();
    
    /**
     * Check if user has permission.
     * @param userId the user ID
     * @param permission the permission to check
     * @return true if user has the permission
     */
    boolean hasPermission(Integer userId, String permission);
    
    /**
     * Create a new user.
     * @param user the user to create
     * @return the created user
     */
    User create(User user);
    
    /**
     * Find a user by username.
     * @param username the username
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find a user by email.
     * @param email the email address
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find all active users.
     * @return list of active users
     */
    List<User> findAllActive();
    
    /**
     * Find all users.
     * @return list of all users
     */
    List<User> findAll();
    
    /**
     * Find users by role ID.
     * @param roleId the role ID
     * @return list of users with the specified role
     */
    List<User> findByRole(Integer roleId);
    
    /**
     * Save a new user.
     * @param user the user to save
     * @return the saved user
     */
    User save(User user);
    
    /**
     * Update an existing user.
     * @param user the user to update
     * @return the updated user
     */
    User update(User user);
    
    /**
     * Delete a user by username.
     * @param username the username to delete
     * @return true if deleted successfully
     */
    boolean delete(String username);
    
    /**
     * Authenticate a user with username and password.
     * @param username the username
     * @param hashedPassword the hashed password
     * @return Optional containing the user if authenticated
     */
    Optional<User> authenticate(String username, String hashedPassword);
    
    /**
     * Update last login timestamp for a user.
     * @param username the username
     */
    void updateLastLogin(String username);
}
