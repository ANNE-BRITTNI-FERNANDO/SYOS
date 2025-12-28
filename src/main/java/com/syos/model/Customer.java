package com.syos.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import com.syos.model.enums.CustomerType;

/**
 * Entity representing a customer (both online and walk-in).
 * 
 * <p>This class supports both registered online customers with credentials
 * and walk-in customers without registration, following OCP for extensibility.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only customer data</p>
 * <p><strong>SOLID Principle:</strong> OCP - Extensible for different customer types</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private CustomerType customerType;
    private LocalDateTime registrationDate;
    private LocalDateTime updatedAt;
    private String username;
    private String password;
    private boolean isActive;
    
    public Customer() {
        this.customerType = CustomerType.WALK_IN;
        this.registrationDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
    }
    
    public Customer(String name, CustomerType customerType) {
        this();
        this.name = name;
        this.customerType = customerType;
    }
    
    public Customer(Integer id, String name, String email, String phone, String address,
                    CustomerType customerType, String username, String password) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.customerType = customerType;
        this.username = username;
        this.password = password;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getCustomerId() {
        return id;
    }
    
    public void setCustomerId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getFullName() {
        return name;
    }
    
    public void setFullName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getCustomerName() {
        return name;
    }
    
    public void setCustomerName(String name) {
        this.name = name;
    }
    
    public String getPhoneNumber() {
        return phone;
    }
    
    public void setPhoneNumber(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public CustomerType getCustomerType() {
        return customerType;
    }
    
    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }
    
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return registrationDate;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.registrationDate = createdAt;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public boolean isOnlineCustomer() {
        return customerType == CustomerType.ONLINE;
    }
    
    public boolean isWalkInCustomer() {
        return customerType == CustomerType.WALK_IN;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(id, customer.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", customerType=" + customerType +
                ", isActive=" + isActive +
                '}';
    }
}
