package com.syos.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a user role with associated permissions.
 * 
 * <p>This class follows the Single Responsibility Principle by only managing
 * role data and relationships. Permissions are managed as a comma-separated string
 * for simplicity while maintaining extensibility.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only role-related data</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Role {
    private Integer id;
    private String name;
    private String permissions;
    private LocalDateTime createdAt;
    
    /**
     * Default constructor for ORM frameworks and builders.
     */
    public Role() {
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * Constructs a role with specified name and permissions.
     * 
     * @param name the unique name of the role
     * @param permissions comma-separated list of permissions
     */
    public Role(String name, String permissions) {
        this();
        this.name = name;
        this.permissions = permissions;
    }
    
    /**
     * Full constructor for creating a role with all fields.
     * 
     * @param id the unique identifier
     * @param name the unique name of the role
     * @param permissions comma-separated list of permissions
     * @param createdAt the creation timestamp
     */
    public Role(Integer id, String name, String permissions, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.permissions = permissions;
        this.createdAt = createdAt;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getRoleId() {
        return id;
    }
    
    public void setRoleId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRoleName() {
        return name;
    }
    
    public void setRoleName(String name) {
        this.name = name;
    }
    
    public String getPermissions() {
        return permissions;
    }
    
    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Checks if this role has a specific permission.
     * 
     * @param permission the permission to check
     * @return true if the role has the permission, false otherwise
     */
    public boolean hasPermission(String permission) {
        return permissions != null && permissions.contains(permission);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return Objects.equals(id, role.id) && Objects.equals(name, role.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", permissions='" + permissions + '\'' +
                '}';
    }
}
