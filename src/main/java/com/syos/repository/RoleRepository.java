package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.Role;

/**
 * Repository interface for Role entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface RoleRepository {
    
    /**
     * Find a role by its ID.
     * @param roleId the role ID
     * @return Optional containing the role if found
     */
    Optional<Role> findById(Integer roleId);
    
    /**
     * Find a role by its name.
     * @param name the role name
     * @return Optional containing the role if found
     */
    Optional<Role> findByName(String name);
    
    /**
     * Retrieve all roles.
     * @return list of all roles
     */
    List<Role> findAll();
    
    /**
     * Save a new role.
     * @param role the role to save
     * @return the saved role with generated ID
     */
    Role save(Role role);
    
    /**
     * Update an existing role.
     * @param role the role to update
     * @return the updated role
     */
    Role update(Role role);
    
    /**
     * Delete a role by ID.
     * @param roleId the role ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer roleId);
    
    /**
     * Check if a role has a specific permission.
     * @param roleId the role ID
     * @param permission the permission to check
     * @return true if role has the permission
     */
    boolean hasPermission(Integer roleId, String permission);
}
