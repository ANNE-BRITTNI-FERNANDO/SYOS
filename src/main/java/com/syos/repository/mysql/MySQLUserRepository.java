package com.syos.repository.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.syos.exception.DatabaseException;
import com.syos.model.User;
import com.syos.repository.UserRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

/**
 * MySQL implementation of UserRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLUserRepository implements UserRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLUserRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by username: {}", username, e);
            throw new DatabaseException("Failed to find user by username: " + username, e);
        }
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by email: {}", email, e);
            throw new DatabaseException("Failed to find user by email: " + email, e);
        }
    }
    
    @Override
    public List<User> findAllActive() {
        String sql = "SELECT * FROM user WHERE is_active = TRUE ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
            
        } catch (SQLException e) {
            logger.error("Error finding active users", e);
            throw new DatabaseException("Failed to retrieve active users", e);
        }
    }
    
    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM user ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
            
        } catch (SQLException e) {
            logger.error("Error finding all users", e);
            throw new DatabaseException("Failed to retrieve all users", e);
        }
    }
    
    @Override
    public List<User> findByRole(Integer roleId) {
        String sql = "SELECT * FROM user WHERE role_id = ? ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roleId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
            
        } catch (SQLException e) {
            logger.error("Error finding users by role: {}", roleId, e);
            throw new DatabaseException("Failed to find users by role: " + roleId, e);
        }
    }
    
    @Override
    public User save(User user) {
        String sql = "INSERT INTO user (username, password_hash, full_name, email, role_id, is_active, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setInt(5, user.getRoleId());
            stmt.setBoolean(6, user.getIsActive());
            stmt.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating user failed, no rows affected.");
            }
            
            logger.info("User created successfully: {}", user.getUsername());
            return user;
            
        } catch (SQLException e) {
            logger.error("Error saving user: {}", user.getUsername(), e);
            throw new DatabaseException("Failed to save user: " + user.getUsername(), e);
        }
    }
    
    @Override
    public User create(User user) {
        return save(user);
    }
    
    @Override
    public Optional<User> findById(Integer userId) {
        String sql = "SELECT * FROM user WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Note: User table uses username as primary key, not a numeric ID
            // This method assumes userId is passed as a username string representation
            // For proper implementation, the interface should use String for user lookup
            return findByUsername(String.valueOf(userId));
            
        } catch (Exception e) {
            logger.error("Error finding user by ID: {}", userId, e);
            return Optional.empty();
        }
    }
    
    @Override
    public List<User> findByRoleId(Integer roleId) {
        return findByRole(roleId);
    }
    
    @Override
    public List<User> findActiveUsers() {
        return findAllActive();
    }
    
    @Override
    public boolean hasPermission(Integer userId, String permission) {
        // Implement permission check logic
        // This is a placeholder - proper implementation would check role permissions
        return false;
    }
    
    @Override
    public User update(User user) {
        String sql = "UPDATE user SET password_hash = ?, full_name = ?, email = ?, role_id = ?, " +
                     "is_active = ?, updated_at = ? WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getPassword());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getEmail());
            stmt.setInt(4, user.getRoleId());
            stmt.setBoolean(5, user.getIsActive());
            stmt.setTimestamp(6, Timestamp.valueOf(user.getUpdatedAt()));
            stmt.setString(7, user.getUsername());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating user failed, no rows affected.");
            }
            
            logger.info("User updated successfully: {}", user.getUsername());
            return user;
            
        } catch (SQLException e) {
            logger.error("Error updating user: {}", user.getUsername(), e);
            throw new DatabaseException("Failed to update user: " + user.getUsername(), e);
        }
    }
    
    @Override
    public boolean delete(String username) {
        String sql = "DELETE FROM user WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("User deleted successfully: {}", username);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting user: {}", username, e);
            throw new DatabaseException("Failed to delete user: " + username, e);
        }
    }
    
    @Override
    public Optional<User> authenticate(String username, String hashedPassword) {
        String sql = "SELECT * FROM user WHERE username = ? AND password_hash = ? AND is_active = TRUE";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                logger.info("User authenticated successfully: {}", username);
                return Optional.of(user);
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error authenticating user: {}", username, e);
            throw new DatabaseException("Failed to authenticate user: " + username, e);
        }
    }
    
    @Override
    public void updateLastLogin(String username) {
        String sql = "UPDATE user SET last_login = ? WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(2, username);
            
            stmt.executeUpdate();
            logger.debug("Last login updated for user: {}", username);
            
        } catch (SQLException e) {
            logger.error("Error updating last login for user: {}", username, e);
            throw new DatabaseException("Failed to update last login: " + username, e);
        }
    }
    
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRoleId(rs.getInt("role_id"));
        user.setIsActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(lastLogin.toLocalDateTime());
        }
        
        return user;
    }
}
