package com.syos.repository;

import java.util.List;
import java.util.Optional;
import com.syos.model.Category;

/**
 * Repository interface for Category entity operations.
 * Follows DAO pattern and Dependency Inversion Principle.
 */
public interface CategoryRepository {
    
    /**
     * Find a category by its ID.
     * @param categoryId the category ID
     * @return Optional containing the category if found
     */
    Optional<Category> findById(Integer categoryId);
    
    /**
     * Find a category by its code.
     * @param code the category code
     * @return Optional containing the category if found
     */
    Optional<Category> findByCode(String code);
    
    /**
     * Find a category by its name.
     * @param name the category name
     * @return Optional containing the category if found
     */
    Optional<Category> findByName(String name);
    
    /**
     * Retrieve all categories.
     * @return list of all categories
     */
    List<Category> findAll();
    
    /**
     * Save a new category.
     * @param category the category to save
     * @return the saved category with generated ID
     */
    Category save(Category category);
    
    /**
     * Update an existing category.
     * @param category the category to update
     * @return the updated category
     */
    Category update(Category category);
    
    /**
     * Delete a category by ID.
     * @param categoryId the category ID to delete
     * @return true if deleted successfully
     */
    boolean delete(Integer categoryId);
    
    /**
     * Check if a category has any items.
     * @param categoryId the category ID
     * @return true if category has items
     */
    boolean hasItems(Integer categoryId);
}
