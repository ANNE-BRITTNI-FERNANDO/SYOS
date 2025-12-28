package com.syos.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing an item category for classification.
 * 
 * <p>Categories provide hierarchical organization of items with unique codes
 * following the domain-driven design approach.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Manages only category data</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class Category {
    private Integer id;
    private String code;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    
    public Category() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Category(String code, String name) {
        this();
        this.code = code;
        this.name = name;
    }
    
    public Category(Integer id, String code, String name, String description) {
        this();
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getCategoryId() {
        return id;
    }
    
    public void setCategoryId(Integer id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return Objects.equals(id, category.id) && Objects.equals(code, category.code);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, code);
    }
    
    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
