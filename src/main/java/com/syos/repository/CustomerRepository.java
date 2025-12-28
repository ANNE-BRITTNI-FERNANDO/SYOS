package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.Customer;
import com.syos.model.enums.CustomerType;

/**
 * Repository interface for Customer entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface CustomerRepository {
    
    /**
     * Create a new customer.
     * @param customer the customer to create
     * @return the created customer with generated ID
     */
    Customer create(Customer customer);
    
    /**
     * Find a customer by ID.
     * @param customerId the customer ID
     * @return Optional containing the customer if found
     */
    Optional<Customer> findById(Integer customerId);
    
    /**
     * Find an online customer by username.
     * @param username the username
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByUsername(String username);
    
    /**
     * Find a customer by email.
     * @param email the email address
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Find a customer by phone number.
     * @param phone the phone number
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByPhone(String phone);
    
    /**
     * Find all customers of a specific type.
     * @param customerType the customer type
     * @return list of customers
     */
    List<Customer> findByType(CustomerType customerType);
    
    /**
     * Find all customers.
     * @return list of all customers
     */
    List<Customer> findAll();
    
    /**
     * Save a new customer.
     * @param customer the customer to save
     * @return the saved customer with generated ID
     */
    Customer save(Customer customer);
    
    /**
     * Update an existing customer.
     * @param customer the customer to update
     * @return the updated customer
     */
    Customer update(Customer customer);
    
    /**
     * Delete a customer by ID.
     * @param customerId the customer ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer customerId);
    
    /**
     * Find top customers by purchase amount.
     * @param limit the maximum number of customers to return
     * @return list of top customers
     */
    List<Customer> findTopCustomers(int limit);
}
