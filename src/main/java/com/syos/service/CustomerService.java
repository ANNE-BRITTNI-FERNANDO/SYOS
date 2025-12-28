package com.syos.service;

import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.Customer;
import com.syos.model.enums.CustomerType;
import com.syos.repository.CustomerRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.Validator;

import java.util.List;

/**
 * Service for customer management operations.
 * Handles CRUD operations for customers.
 * Implements SRP - focused only on customer management.
 */
public class CustomerService {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final CustomerRepository customerRepository;
    
    /**
     * Constructor with dependency injection.
     * @param customerRepository repository for customer data access
     */
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    /**
     * Create a new customer.
     * 
     * @param customerName customer name
     * @param customerType customer type (ONLINE or WALKIN)
     * @param email customer email (optional)
     * @param phoneNumber customer phone number (optional)
     * @param address customer address (optional)
     * @return created customer
     */
    public Customer createCustomer(String customerName, CustomerType customerType,
                                   String email, String phoneNumber, String address) {
        // Validate inputs
        validateCustomerInput(customerName, customerType, email, phoneNumber);
        
        // Create customer object
        Customer customer = new Customer();
        customer.setCustomerName(customerName);
        customer.setCustomerType(customerType);
        customer.setEmail(email);
        customer.setPhoneNumber(phoneNumber);
        customer.setAddress(address);
        
        // Save to database
        Customer createdCustomer = customerRepository.create(customer);
        logger.info("Created new customer: '{}' ({})", customerName, customerType);
        
        return createdCustomer;
    }
    
    /**
     * Update an existing customer.
     * 
     * @param customerId customer ID
     * @param customerName new customer name
     * @param email new email
     * @param phoneNumber new phone number
     * @param address new address
     * @return updated customer
     */
    public Customer updateCustomer(Integer customerId, String customerName,
                                   String email, String phoneNumber, String address) {
        Customer customer = getCustomerById(customerId);
        
        // Validate inputs
        if (!Validator.isValidString(customerName)) {
            throw new ValidationException("Customer name cannot be empty");
        }
        
        if (Validator.isValidString(email) && !Validator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        
        if (Validator.isValidString(phoneNumber) && !Validator.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Invalid phone number format");
        }
        
        // Update fields
        customer.setCustomerName(customerName);
        customer.setEmail(email);
        customer.setPhoneNumber(phoneNumber);
        customer.setAddress(address);
        
        customerRepository.update(customer);
        logger.info("Updated customer ID: {}", customerId);
        
        return customer;
    }
    
    /**
     * Delete a customer.
     * 
     * @param customerId customer ID
     */
    public void deleteCustomer(Integer customerId) {
        Customer customer = getCustomerById(customerId);
        customerRepository.delete(customerId);
        logger.info("Deleted customer: '{}' (ID: {})", customer.getCustomerName(), customerId);
    }
    
    /**
     * Get customer by ID.
     * 
     * @param customerId customer ID
     * @return customer
     * @throws ResourceNotFoundException if customer not found
     */
    public Customer getCustomerById(Integer customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with ID " + customerId + " not found"));
    }
    
    /**
     * Get all customers.
     * 
     * @return list of all customers
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    /**
     * Get customers by type.
     * 
     * @param customerType customer type filter
     * @return list of customers of that type
     */
    public List<Customer> getCustomersByType(CustomerType customerType) {
        return customerRepository.findByType(customerType);
    }
    
    /**
     * Get top customers by purchase amount.
     * 
     * @param limit maximum number of customers to return
     * @return list of top customers
     */
    public List<Customer> getTopCustomers(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive");
        }
        return customerRepository.findTopCustomers(limit);
    }
    
    /**
     * Search customers by name or phone.
     * 
     * @param searchTerm search term
     * @return list of matching customers
     */
    public List<Customer> searchCustomers(String searchTerm) {
        if (!Validator.isValidString(searchTerm)) {
            return getAllCustomers();
        }
        
        // Simple search: filter by name or phone containing search term
        return customerRepository.findAll().stream()
                .filter(c -> c.getCustomerName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           (c.getPhoneNumber() != null && c.getPhoneNumber().contains(searchTerm)))
                .toList();
    }
    
    /**
     * Validate customer input.
     */
    private void validateCustomerInput(String customerName, CustomerType customerType,
                                       String email, String phoneNumber) {
        if (!Validator.isValidString(customerName)) {
            throw new ValidationException("Customer name cannot be empty");
        }
        
        if (customerType == null) {
            throw new ValidationException("Customer type must be specified");
        }
        
        if (Validator.isValidString(email) && !Validator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        
        if (Validator.isValidString(phoneNumber) && !Validator.isValidPhoneNumber(phoneNumber)) {
            throw new ValidationException("Invalid phone number format");
        }
    }
}
