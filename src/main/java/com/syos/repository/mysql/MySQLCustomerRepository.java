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
import com.syos.model.Customer;
import com.syos.model.enums.CustomerType;
import com.syos.repository.CustomerRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

/**
 * MySQL implementation of CustomerRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLCustomerRepository implements CustomerRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLCustomerRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Customer> findById(Integer customerId) {
        String sql = "SELECT * FROM customer WHERE customer_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCustomer(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by ID: {}", customerId, e);
            throw new DatabaseException("Failed to find customer by ID: " + customerId, e);
        }
    }
    
    @Override
    public Optional<Customer> findByUsername(String username) {
        String sql = "SELECT * FROM customer WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCustomer(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by username: {}", username, e);
            throw new DatabaseException("Failed to find customer by username: " + username, e);
        }
    }
    
    @Override
    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT * FROM customer WHERE email = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCustomer(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by email: {}", email, e);
            throw new DatabaseException("Failed to find customer by email: " + email, e);
        }
    }
    
    @Override
    public Optional<Customer> findByPhone(String phone) {
        String sql = "SELECT * FROM customer WHERE phone = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToCustomer(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding customer by phone: {}", phone, e);
            throw new DatabaseException("Failed to find customer by phone: " + phone, e);
        }
    }
    
    @Override
    public List<Customer> findByType(CustomerType customerType) {
        String sql = "SELECT * FROM customer WHERE customer_type = ? ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customerType.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            return customers;
            
        } catch (SQLException e) {
            logger.error("Error finding customers by type: {}", customerType, e);
            throw new DatabaseException("Failed to find customers by type: " + customerType, e);
        }
    }
    
    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customer ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            return customers;
            
        } catch (SQLException e) {
            logger.error("Error finding all customers", e);
            throw new DatabaseException("Failed to retrieve all customers", e);
        }
    }
    
    @Override
    public Customer save(Customer customer) {
        String sql = "INSERT INTO customer (username, password, full_name, email, phone, address, " +
                     "customer_type, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, customer.getUsername());
            stmt.setString(2, customer.getPassword());
            stmt.setString(3, customer.getFullName());
            stmt.setString(4, customer.getEmail());
            stmt.setString(5, customer.getPhone());
            stmt.setString(6, customer.getAddress());
            stmt.setString(7, customer.getCustomerType().name());
            stmt.setTimestamp(8, Timestamp.valueOf(customer.getCreatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating customer failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    customer.setCustomerId(generatedKeys.getInt(1));
                    logger.info("Customer created successfully with ID: {}", customer.getCustomerId());
                    return customer;
                } else {
                    throw new DatabaseException("Creating customer failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving customer: {}", customer.getFullName(), e);
            throw new DatabaseException("Failed to save customer: " + customer.getFullName(), e);
        }
    }
    
    @Override
    public Customer create(Customer customer) {
        return save(customer);
    }
    
    @Override
    public Customer update(Customer customer) {
        String sql = "UPDATE customer SET username = ?, password = ?, full_name = ?, email = ?, " +
                     "phone = ?, address = ?, customer_type = ?, updated_at = ? WHERE customer_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customer.getUsername());
            stmt.setString(2, customer.getPassword());
            stmt.setString(3, customer.getFullName());
            stmt.setString(4, customer.getEmail());
            stmt.setString(5, customer.getPhone());
            stmt.setString(6, customer.getAddress());
            stmt.setString(7, customer.getCustomerType().name());
            stmt.setTimestamp(8, Timestamp.valueOf(customer.getUpdatedAt()));
            stmt.setInt(9, customer.getCustomerId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating customer failed, no rows affected.");
            }
            
            logger.info("Customer updated successfully: {}", customer.getCustomerId());
            return customer;
            
        } catch (SQLException e) {
            logger.error("Error updating customer: {}", customer.getCustomerId(), e);
            throw new DatabaseException("Failed to update customer: " + customer.getCustomerId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer customerId) {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Customer deleted successfully: {}", customerId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting customer: {}", customerId, e);
            throw new DatabaseException("Failed to delete customer: " + customerId, e);
        }
    }
    
    @Override
    public List<Customer> findTopCustomers(int limit) {
        String sql = "SELECT c.*, SUM(b.total_amount) as total_spent " +
                     "FROM customer c " +
                     "JOIN bill b ON c.customer_id = b.customer_id " +
                     "WHERE b.bill_status = 'PAID' " +
                     "GROUP BY c.customer_id " +
                     "ORDER BY total_spent DESC " +
                     "LIMIT ?";
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            return customers;
            
        } catch (SQLException e) {
            logger.error("Error finding top customers", e);
            throw new DatabaseException("Failed to find top customers", e);
        }
    }
    
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUsername(rs.getString("username"));
        customer.setPassword(rs.getString("password"));
        customer.setFullName(rs.getString("full_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setCustomerType(CustomerType.valueOf(rs.getString("customer_type")));
        customer.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            customer.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return customer;
    }
}
