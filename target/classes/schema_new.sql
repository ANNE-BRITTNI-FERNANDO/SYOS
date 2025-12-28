-- =====================================================
-- SYOS Grocery Management System - Database Schema
-- Matches Java Entity Models Exactly
-- =====================================================

CREATE DATABASE IF NOT EXISTS syos_db;
USE syos_db;

-- =====================================================
-- 1. ROLE TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Role (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    permissions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 2. USER TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS User (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone_number VARCHAR(20),
    role_id INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES Role(role_id) ON DELETE RESTRICT,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 3. CUSTOMER TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(200) NOT NULL,
    customer_type ENUM('ONLINE', 'WALKIN') NOT NULL,
    email VARCHAR(150),
    phone_number VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customer_type (customer_type),
    INDEX idx_phone (phone_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 4. CATEGORY TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Category (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(150) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_name (category_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 5. ITEM TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Item (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    item_code VARCHAR(50) NOT NULL UNIQUE,
    item_name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id INT NOT NULL,
    unit_of_measure VARCHAR(20) NOT NULL DEFAULT 'UNIT',
    selling_price DECIMAL(10, 2) NOT NULL,
    reorder_level INT DEFAULT 10,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES Category(category_id) ON DELETE RESTRICT,
    INDEX idx_item_code (item_code),
    INDEX idx_item_name (item_name),
    INDEX idx_category_id (category_id),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 6. INVENTORY_LOCATION TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS InventoryLocation (
    location_id INT PRIMARY KEY AUTO_INCREMENT,
    location_name VARCHAR(150) NOT NULL UNIQUE,
    location_type ENUM('STORE_SHELF', 'STORE_WAREHOUSE', 'ONLINE_WAREHOUSE') NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_location_type (location_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 7. BATCH TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Batch (
    batch_id INT PRIMARY KEY AUTO_INCREMENT,
    item_id INT NOT NULL,
    batch_number VARCHAR(100) NOT NULL,
    location_id INT NOT NULL,
    received_date DATE NOT NULL,
    expiry_date DATE,
    buying_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    initial_quantity INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES Item(item_id) ON DELETE RESTRICT,
    FOREIGN KEY (location_id) REFERENCES InventoryLocation(location_id) ON DELETE RESTRICT,
    UNIQUE KEY unique_batch_number (batch_number, item_id, location_id),
    INDEX idx_item_id (item_id),
    INDEX idx_location_id (location_id),
    INDEX idx_expiry_date (expiry_date),
    INDEX idx_batch_number (batch_number),
    CHECK (quantity >= 0),
    CHECK (quantity <= initial_quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 8. BILL TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Bill (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    serial_no VARCHAR(50) NOT NULL UNIQUE,
    bill_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    bill_type ENUM('STORE', 'ONLINE') NOT NULL,
    status ENUM('OPEN', 'PAID', 'CANCELLED') NOT NULL DEFAULT 'OPEN',
    subtotal DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    customer_id INT NULL,
    issued_by_user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE SET NULL,
    FOREIGN KEY (issued_by_user_id) REFERENCES User(user_id) ON DELETE RESTRICT,
    INDEX idx_serial_no (serial_no),
    INDEX idx_bill_date (bill_date),
    INDEX idx_status (status),
    INDEX idx_customer_id (customer_id),
    INDEX idx_issued_by (issued_by_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 9. BILL_ITEM TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS BillItem (
    bill_item_id INT PRIMARY KEY AUTO_INCREMENT,
    bill_id INT NOT NULL,
    item_id INT NOT NULL,
    batch_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_id) REFERENCES Bill(bill_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES Item(item_id) ON DELETE RESTRICT,
    FOREIGN KEY (batch_id) REFERENCES Batch(batch_id) ON DELETE RESTRICT,
    INDEX idx_bill_id (bill_id),
    INDEX idx_item_id (item_id),
    INDEX idx_batch_id (batch_id),
    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (total_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 10. PAYMENT TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS Payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    bill_id INT NOT NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_method ENUM('CASH', 'CARD', 'ONLINE', 'OTHER') NOT NULL,
    amount_paid DECIMAL(12, 2) NOT NULL,
    change_amount DECIMAL(12, 2) DEFAULT 0.00,
    payment_status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED') DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_id) REFERENCES Bill(bill_id) ON DELETE RESTRICT,
    INDEX idx_bill_id (bill_id),
    INDEX idx_payment_date (payment_date),
    INDEX idx_payment_method (payment_method),
    CHECK (amount_paid >= 0),
    CHECK (change_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- TRIGGERS
-- =====================================================

-- Trigger 1: Validate batch stock deduction
DELIMITER //
CREATE TRIGGER before_batch_stock_update
BEFORE UPDATE ON Batch
FOR EACH ROW
BEGIN
    IF NEW.quantity < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Stock cannot be negative';
    END IF;
    
    IF NEW.quantity > NEW.initial_quantity THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Current stock cannot exceed initial quantity';
    END IF;
END//
DELIMITER ;

-- Trigger 2: Validate expiry date
DELIMITER //
CREATE TRIGGER before_batch_insert
BEFORE INSERT ON Batch
FOR EACH ROW
BEGIN
    IF NEW.expiry_date IS NOT NULL AND NEW.expiry_date < NEW.received_date THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Expiry date cannot be before received date';
    END IF;
    
    IF NEW.initial_quantity <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Initial quantity must be positive';
    END IF;
    
    SET NEW.quantity = NEW.initial_quantity;
END//
DELIMITER ;

-- Trigger 3: Auto-calculate bill totals
DELIMITER //
CREATE TRIGGER after_billitem_insert
AFTER INSERT ON BillItem
FOR EACH ROW
BEGIN
    UPDATE Bill 
    SET 
        subtotal = (SELECT COALESCE(SUM(total_amount), 0) FROM BillItem WHERE bill_id = NEW.bill_id),
        updated_at = CURRENT_TIMESTAMP
    WHERE bill_id = NEW.bill_id;
    
    UPDATE Bill
    SET
        tax_amount = subtotal * 0.10,
        total_amount = subtotal + tax_amount,
        updated_at = CURRENT_TIMESTAMP
    WHERE bill_id = NEW.bill_id;
END//
DELIMITER ;

-- Trigger 4: Update bill totals on item deletion
DELIMITER //
CREATE TRIGGER after_billitem_delete
AFTER DELETE ON BillItem
FOR EACH ROW
BEGIN
    UPDATE Bill 
    SET 
        subtotal = (SELECT COALESCE(SUM(total_amount), 0) FROM BillItem WHERE bill_id = OLD.bill_id),
        updated_at = CURRENT_TIMESTAMP
    WHERE bill_id = OLD.bill_id;
    
    UPDATE Bill
    SET
        tax_amount = subtotal * 0.10,
        total_amount = subtotal + tax_amount,
        updated_at = CURRENT_TIMESTAMP
    WHERE bill_id = OLD.bill_id;
END//
DELIMITER ;

-- =====================================================
-- VIEWS (Optional - for convenience queries)
-- =====================================================

-- View 1: Current stock levels by item
CREATE OR REPLACE VIEW vw_stock_levels AS
SELECT 
    i.item_id,
    i.item_code,
    i.item_name,
    c.category_name,
    COALESCE(SUM(b.quantity), 0) AS total_stock,
    i.reorder_level,
    CASE 
        WHEN COALESCE(SUM(b.quantity), 0) < i.reorder_level THEN 'LOW'
        WHEN COALESCE(SUM(b.quantity), 0) = 0 THEN 'OUT_OF_STOCK'
        ELSE 'OK'
    END AS stock_status
FROM Item i
LEFT JOIN Category c ON i.category_id = c.category_id
LEFT JOIN Batch b ON i.item_id = b.item_id
GROUP BY i.item_id, i.item_code, i.item_name, c.category_name, i.reorder_level;

-- View 2: Items needing reorder
CREATE OR REPLACE VIEW vw_reorder_alerts AS
SELECT 
    i.item_id,
    i.item_code,
    i.item_name,
    i.reorder_level,
    COALESCE(SUM(b.quantity), 0) AS current_stock,
    i.reorder_level - COALESCE(SUM(b.quantity), 0) AS shortage
FROM Item i
LEFT JOIN Batch b ON i.item_id = b.item_id
GROUP BY i.item_id, i.item_code, i.item_name, i.reorder_level
HAVING COALESCE(SUM(b.quantity), 0) < i.reorder_level;

-- View 3: Batches expiring soon (within 30 days)
CREATE OR REPLACE VIEW vw_expiring_batches AS
SELECT 
    b.batch_id,
    i.item_code,
    i.item_name,
    b.expiry_date,
    b.quantity,
    DATEDIFF(b.expiry_date, CURDATE()) AS days_until_expiry,
    l.location_name
FROM Batch b
JOIN Item i ON b.item_id = i.item_id
JOIN InventoryLocation l ON b.location_id = l.location_id
WHERE b.expiry_date IS NOT NULL 
  AND b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
  AND b.quantity > 0
ORDER BY b.expiry_date ASC;

-- View 4: Daily sales summary
CREATE OR REPLACE VIEW vw_daily_sales AS
SELECT 
    DATE(bill_date) AS sale_date,
    COUNT(DISTINCT bill_id) AS total_bills,
    SUM(total_amount) AS total_sales,
    AVG(total_amount) AS average_bill_amount,
    SUM(CASE WHEN bill_type = 'STORE' THEN 1 ELSE 0 END) AS store_bills,
    SUM(CASE WHEN bill_type = 'ONLINE' THEN 1 ELSE 0 END) AS online_bills
FROM Bill
WHERE status = 'PAID'
GROUP BY DATE(bill_date);

-- =====================================================
-- END OF SCHEMA
-- =====================================================
