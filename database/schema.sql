-- ============================================================
-- SYOS Grocery Management System - Database Schema
-- 10 Entities: Role, User, Customer, Category, Item, Batch, 
--              Bill, BillItem, Payment, InventoryLocation
-- ============================================================

DROP DATABASE IF EXISTS syos_grocery_db;
CREATE DATABASE syos_grocery_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE syos_grocery_db;

-- ============================================================
-- Entity 1: Role (User Role Management)
-- ============================================================
CREATE TABLE role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    permissions TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_role_name (name)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 2: User (System Users - Admins & Employees)
-- ============================================================
CREATE TABLE user (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    role_id INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE RESTRICT,
    INDEX idx_user_role (role_id),
    INDEX idx_user_active (is_active)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 3: Customer (Online and Walk-in Customers)
-- ============================================================
CREATE TABLE customer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    address TEXT,
    customer_type ENUM('ONLINE', 'WALK_IN') NOT NULL DEFAULT 'WALK_IN',
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_customer_type (customer_type),
    INDEX idx_customer_email (email),
    INDEX idx_customer_username (username)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 4: Category (Item Classification)
-- ============================================================
CREATE TABLE category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_code (code)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 5: Item (Product Master)
-- ============================================================
CREATE TABLE item (
    code VARCHAR(20) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id INT NOT NULL,
    unit_of_measure VARCHAR(20) NOT NULL DEFAULT 'UNIT',
    reorder_level INT NOT NULL DEFAULT 50,
    current_selling_price DECIMAL(10, 2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE RESTRICT,
    INDEX idx_item_category (category_id),
    INDEX idx_item_active (is_active),
    INDEX idx_item_name (name)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 6: Inventory Location (Store vs Online Warehouse)
-- ============================================================
CREATE TABLE inventory_location (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    location_type ENUM('STORE_SHELF', 'STORE_WAREHOUSE', 'ONLINE_WAREHOUSE') NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_location_type (location_type)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 7: Batch (Stock Batches with FIFO & Expiry Management)
-- ============================================================
CREATE TABLE batch (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(20) NOT NULL,
    batch_number VARCHAR(50) NOT NULL,
    location_id INT NOT NULL,
    received_date DATE NOT NULL,
    expiry_date DATE,
    buying_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    initial_quantity INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_code) REFERENCES item(code) ON DELETE RESTRICT,
    FOREIGN KEY (location_id) REFERENCES inventory_location(id) ON DELETE RESTRICT,
    UNIQUE KEY unique_batch_item_location (batch_number, item_code, location_id),
    INDEX idx_batch_item (item_code),
    INDEX idx_batch_location (location_id),
    INDEX idx_batch_expiry (expiry_date),
    INDEX idx_batch_received (received_date)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 8: Bill (Transaction Header)
-- ============================================================
CREATE TABLE bill (
    serial_no INT AUTO_INCREMENT PRIMARY KEY,
    bill_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    bill_type ENUM('STORE', 'ONLINE') NOT NULL,
    customer_id INT,
    processed_by VARCHAR(50),
    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    bill_status ENUM('OPEN', 'PAID', 'CANCELLED') NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE SET NULL,
    FOREIGN KEY (processed_by) REFERENCES user(username) ON DELETE SET NULL,
    INDEX idx_bill_date (bill_date),
    INDEX idx_bill_type (bill_type),
    INDEX idx_bill_status (bill_status),
    INDEX idx_bill_customer (customer_id)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 9: Bill Item (Transaction Line Items)
-- ============================================================
CREATE TABLE bill_item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_serial_no INT NOT NULL,
    item_code VARCHAR(20) NOT NULL,
    batch_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    line_discount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    line_total DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_serial_no) REFERENCES bill(serial_no) ON DELETE CASCADE,
    FOREIGN KEY (item_code) REFERENCES item(code) ON DELETE RESTRICT,
    FOREIGN KEY (batch_id) REFERENCES batch(id) ON DELETE RESTRICT,
    INDEX idx_billitem_bill (bill_serial_no),
    INDEX idx_billitem_item (item_code),
    INDEX idx_billitem_batch (batch_id)
) ENGINE=InnoDB;

-- ============================================================
-- Entity 10: Payment (Payment Records)
-- ============================================================
CREATE TABLE payment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_serial_no INT NOT NULL,
    payment_method ENUM('CASH', 'CARD', 'ONLINE') NOT NULL DEFAULT 'CASH',
    amount_tendered DECIMAL(10, 2) NOT NULL,
    change_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    payment_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_serial_no) REFERENCES bill(serial_no) ON DELETE CASCADE,
    INDEX idx_payment_bill (bill_serial_no),
    INDEX idx_payment_method (payment_method),
    INDEX idx_payment_timestamp (payment_timestamp)
) ENGINE=InnoDB;

-- ============================================================
-- Triggers for Business Logic
-- ============================================================

-- Trigger: Update batch quantity after bill item insertion
DELIMITER //

CREATE TRIGGER after_bill_item_insert
AFTER INSERT ON bill_item
FOR EACH ROW
BEGIN
    UPDATE batch
    SET quantity = quantity - NEW.quantity
    WHERE id = NEW.batch_id;
END//

-- Trigger: Update bill totals after bill item changes
CREATE TRIGGER after_bill_item_insert_update_bill
AFTER INSERT ON bill_item
FOR EACH ROW
BEGIN
    UPDATE bill
    SET subtotal = (SELECT SUM(line_total) FROM bill_item WHERE bill_serial_no = NEW.bill_serial_no),
        total_amount = subtotal - discount
    WHERE serial_no = NEW.bill_serial_no;
END//

-- Trigger: Prevent selling expired items
CREATE TRIGGER before_bill_item_insert_check_expiry
BEFORE INSERT ON bill_item
FOR EACH ROW
BEGIN
    DECLARE batch_expiry DATE;
    
    SELECT expiry_date INTO batch_expiry
    FROM batch
    WHERE id = NEW.batch_id;
    
    IF batch_expiry IS NOT NULL AND batch_expiry < CURDATE() THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cannot sell expired items';
    END IF;
END//

-- Trigger: Update bill status to PAID after payment
CREATE TRIGGER after_payment_insert
AFTER INSERT ON payment
FOR EACH ROW
BEGIN
    UPDATE bill
    SET bill_status = 'PAID'
    WHERE serial_no = NEW.bill_serial_no;
END//

DELIMITER ;

-- ============================================================
-- Views for Common Queries
-- ============================================================

-- View: Current Stock Levels by Item and Location
CREATE VIEW v_current_stock AS
SELECT 
    i.code AS item_code,
    i.name AS item_name,
    c.name AS category_name,
    il.name AS location_name,
    il.location_type,
    SUM(b.quantity) AS total_quantity,
    i.reorder_level,
    CASE 
        WHEN SUM(b.quantity) < i.reorder_level THEN 'REORDER'
        WHEN SUM(b.quantity) < (i.reorder_level * 1.5) THEN 'LOW'
        ELSE 'ADEQUATE'
    END AS stock_status
FROM item i
JOIN category c ON i.category_id = c.id
JOIN batch b ON i.code = b.item_code
JOIN inventory_location il ON b.location_id = il.id
WHERE i.is_active = TRUE
GROUP BY i.code, i.name, c.name, il.name, il.location_type, i.reorder_level;

-- View: Items Below Reorder Level
CREATE VIEW v_items_to_reorder AS
SELECT 
    i.code,
    i.name,
    c.name AS category,
    il.location_type,
    SUM(b.quantity) AS current_stock,
    i.reorder_level,
    (i.reorder_level - SUM(b.quantity)) AS quantity_needed
FROM item i
JOIN category c ON i.category_id = c.id
JOIN batch b ON i.code = b.item_code
JOIN inventory_location il ON b.location_id = il.id
WHERE i.is_active = TRUE
GROUP BY i.code, i.name, c.name, il.location_type, i.reorder_level
HAVING current_stock < i.reorder_level;

-- View: Daily Sales Summary
CREATE VIEW v_daily_sales AS
SELECT 
    DATE(b.bill_date) AS sale_date,
    b.bill_type,
    i.code AS item_code,
    i.name AS item_name,
    SUM(bi.quantity) AS total_quantity,
    SUM(bi.line_total) AS total_revenue,
    COUNT(DISTINCT b.serial_no) AS number_of_bills
FROM bill b
JOIN bill_item bi ON b.serial_no = bi.bill_serial_no
JOIN item i ON bi.item_code = i.code
WHERE b.bill_status = 'PAID'
GROUP BY DATE(b.bill_date), b.bill_type, i.code, i.name;

-- View: Batch Expiry Alert (Items expiring within 30 days)
CREATE VIEW v_expiry_alert AS
SELECT 
    b.id AS batch_id,
    b.batch_number,
    i.code AS item_code,
    i.name AS item_name,
    b.expiry_date,
    DATEDIFF(b.expiry_date, CURDATE()) AS days_to_expiry,
    b.quantity,
    il.name AS location
FROM batch b
JOIN item i ON b.item_code = i.code
JOIN inventory_location il ON b.location_id = il.id
WHERE b.expiry_date IS NOT NULL
  AND b.quantity > 0
  AND b.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
ORDER BY days_to_expiry ASC;
