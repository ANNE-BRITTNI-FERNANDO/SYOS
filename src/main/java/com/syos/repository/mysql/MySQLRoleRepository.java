package com.syos.repository.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.syos.exception.DatabaseException;
import com.syos.model.Role;
import com.syos.repository.RoleRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

/**
 * MySQL implementation of RoleRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLRoleRepository implements RoleRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLRoleRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Role> findById(Integer roleId) {
        String sql = "SELECT * FROM role WHERE role_id = ?";
        logger.debug("Finding role by ID: {}", roleId);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Role role = mapResultSetToRole(rs);
                logger.debug("Found role: {} (ID: {})", role.getName(), role.getId());
                return Optional.of(role);
            }
            logger.debug("No role found with ID: {}", roleId);
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding role by ID: {}", roleId, e);
            throw new DatabaseException("Failed to find role by ID: " + roleId, e);
        }
    }
    
    @Override
    public Optional<Role> findByName(String name) {
        String sql = "SELECT * FROM role WHERE role_name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToRole(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding role by name: {}", name, e);
            throw new DatabaseException("Failed to find role by name: " + name, e);
        }
    }
    
    @Override
    public List<Role> findAll() {
        String sql = "SELECT * FROM role ORDER BY role_id";
        List<Role> roles = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                roles.add(mapResultSetToRole(rs));
            }
            return roles;
            
        } catch (SQLException e) {
            logger.error("Error finding all roles", e);
            throw new DatabaseException("Failed to retrieve all roles", e);
        }
    }
    
    @Override
    public Role save(Role role) {
        String sql = "INSERT INTO role (role_name, permissions, created_at) VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, role.getName());
            stmt.setString(2, role.getPermissions());
            stmt.setTimestamp(3, Timestamp.valueOf(role.getCreatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating role failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    role.setRoleId(generatedKeys.getInt(1));
                    logger.info("Role created successfully with ID: {}", role.getRoleId());
                    return role;
                } else {
                    throw new DatabaseException("Creating role failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving role: {}", role.getName(), e);
            throw new DatabaseException("Failed to save role: " + role.getName(), e);
        }
    }
    
    @Override
    public Role update(Role role) {
        String sql = "UPDATE role SET role_name = ?, permissions = ? WHERE role_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role.getName());
            stmt.setString(2, role.getPermissions());
            stmt.setInt(3, role.getRoleId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating role failed, no rows affected.");
            }
            
            logger.info("Role updated successfully: {}", role.getRoleId());
            return role;
            
        } catch (SQLException e) {
            logger.error("Error updating role: {}", role.getRoleId(), e);
            throw new DatabaseException("Failed to update role: " + role.getRoleId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer roleId) {
        String sql = "DELETE FROM role WHERE role_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roleId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Role deleted successfully: {}", roleId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting role: {}", roleId, e);
            throw new DatabaseException("Failed to delete role: " + roleId, e);
        }
    }
    
    @Override
    public boolean hasPermission(Integer roleId, String permission) {
        String sql = "SELECT permissions FROM role WHERE role_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String permissions = rs.getString("permissions");
                return permissions != null && permissions.contains(permission);
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking permission for role: {}", roleId, e);
            throw new DatabaseException("Failed to check permission for role: " + roleId, e);
        }
    }
    
    private Role mapResultSetToRole(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setName(rs.getString("role_name"));
        role.setPermissions(rs.getString("permissions"));
        role.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return role;
    }
}
