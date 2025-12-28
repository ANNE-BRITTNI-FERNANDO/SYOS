package com.syos.factory;

import com.syos.repository.*;
import com.syos.repository.mysql.*;

/**
 * Factory class for creating DAO instances.
 * Implements Factory Method pattern.
 * Follows Dependency Inversion Principle by returning interfaces.
 * This provides a centralized way to create repository instances and allows
 * easy switching between different implementations (e.g., MySQL, PostgreSQL, In-Memory).
 */
public class DAOFactory {
    
    private static DAOFactory instance;
    
    // Private constructor to prevent instantiation (Singleton pattern)
    private DAOFactory() {
    }
    
    /**
     * Get the singleton instance of DAOFactory.
     * Thread-safe lazy initialization.
     * @return DAOFactory instance
     */
    public static synchronized DAOFactory getInstance() {
        if (instance == null) {
            instance = new DAOFactory();
        }
        return instance;
    }
    
    /**
     * Create a RoleRepository instance.
     * @return RoleRepository implementation
     */
    public RoleRepository getRoleRepository() {
        return new MySQLRoleRepository();
    }
    
    /**
     * Create a UserRepository instance.
     * @return UserRepository implementation
     */
    public UserRepository getUserRepository() {
        return new MySQLUserRepository();
    }
    
    /**
     * Create a CustomerRepository instance.
     * @return CustomerRepository implementation
     */
    public CustomerRepository getCustomerRepository() {
        return new MySQLCustomerRepository();
    }
    
    /**
     * Create a CategoryRepository instance.
     * @return CategoryRepository implementation
     */
    public CategoryRepository getCategoryRepository() {
        return new MySQLCategoryRepository();
    }
    
    /**
     * Create an ItemRepository instance.
     * @return ItemRepository implementation
     */
    public ItemRepository getItemRepository() {
        return new MySQLItemRepository();
    }
    
    /**
     * Create an InventoryLocationRepository instance.
     * @return InventoryLocationRepository implementation
     */
    public InventoryLocationRepository getInventoryLocationRepository() {
        return new MySQLInventoryLocationRepository();
    }
    
    /**
     * Create a BatchRepository instance.
     * @return BatchRepository implementation
     */
    public BatchRepository getBatchRepository() {
        return new MySQLBatchRepository();
    }
    
    /**
     * Create a LocationRepository instance.
     * @return LocationRepository implementation
     */
    public LocationRepository getLocationRepository() {
        return new LocationRepository();
    }
    
    /**
     * Create a BillRepository instance.
     * @return BillRepository implementation
     */
    public BillRepository getBillRepository() {
        return new MySQLBillRepository();
    }
    
    /**
     * Create a BillItemRepository instance.
     * @return BillItemRepository implementation
     */
    public BillItemRepository getBillItemRepository() {
        return new MySQLBillItemRepository();
    }
    
    /**
     * Create a PaymentRepository instance.
     * @return PaymentRepository implementation
     */
    public PaymentRepository getPaymentRepository() {
        return new MySQLPaymentRepository();
    }
    
    /**
     * Create all repositories at once.
     * Useful for initialization or testing.
     * @return Object containing all repository instances
     */
    public RepositorySet getAllRepositories() {
        return new RepositorySet(
            getRoleRepository(),
            getUserRepository(),
            getCustomerRepository(),
            getCategoryRepository(),
            getItemRepository(),
            getInventoryLocationRepository(),
            getBatchRepository(),
            getBillRepository(),
            getBillItemRepository(),
            getPaymentRepository()
        );
    }
    
    /**
     * Inner class to hold all repository instances.
     * This makes it easier to pass all repositories to services.
     */
    public static class RepositorySet {
        public final RoleRepository roleRepository;
        public final UserRepository userRepository;
        public final CustomerRepository customerRepository;
        public final CategoryRepository categoryRepository;
        public final ItemRepository itemRepository;
        public final InventoryLocationRepository inventoryLocationRepository;
        public final BatchRepository batchRepository;
        public final BillRepository billRepository;
        public final BillItemRepository billItemRepository;
        public final PaymentRepository paymentRepository;
        
        public RepositorySet(
            RoleRepository roleRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            CategoryRepository categoryRepository,
            ItemRepository itemRepository,
            InventoryLocationRepository inventoryLocationRepository,
            BatchRepository batchRepository,
            BillRepository billRepository,
            BillItemRepository billItemRepository,
            PaymentRepository paymentRepository
        ) {
            this.roleRepository = roleRepository;
            this.userRepository = userRepository;
            this.customerRepository = customerRepository;
            this.categoryRepository = categoryRepository;
            this.itemRepository = itemRepository;
            this.inventoryLocationRepository = inventoryLocationRepository;
            this.batchRepository = batchRepository;
            this.billRepository = billRepository;
            this.billItemRepository = billItemRepository;
            this.paymentRepository = paymentRepository;
        }
    }
}
