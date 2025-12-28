-- ============================================================
-- SYOS Grocery Management System - Data Seeder (NEW SCHEMA)
-- Matches schema_new.sql exactly
-- ============================================================

USE syos_db;

-- ============================================================
-- 1. Seed Roles
-- ============================================================
INSERT IGNORE INTO Role (role_name, description, permissions) VALUES
('ADMIN', 'System Administrator', 'USER_MANAGEMENT,INVENTORY_MANAGEMENT,BILLING,REPORTS,SYSTEM_CONFIG'),
('EMPLOYEE', 'Store Employee', 'BILLING,INVENTORY_VIEW,REPORTS_VIEW'),
('MANAGER', 'Store Manager', 'BILLING,INVENTORY_MANAGEMENT,REPORTS,USER_VIEW');

-- ============================================================
-- 2. Seed Users (Password: 'admin123' hashed with BCrypt)
-- ============================================================
INSERT IGNORE INTO User (username, password_hash, full_name, email, phone_number, role_id, is_active) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', 'admin@syos.lk', '0771234567', 1, TRUE),
('emp001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Kasun Perera', 'kasun@syos.lk', '0772345678', 2, TRUE),
('emp002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Nimali Fernando', 'nimali@syos.lk', '0773456789', 2, TRUE),
('manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Priya Manager', 'manager@syos.lk', '0774567890', 3, TRUE);

-- ============================================================
-- 3. Seed Customers
-- ============================================================
INSERT IGNORE INTO Customer (customer_name, customer_type, email, phone_number, address) VALUES
('Saman Jayawardena', 'ONLINE', 'saman.j@gmail.com', '0771234567', '123, Galle Road, Colombo 03'),
('Dilini Silva', 'ONLINE', 'dilini.s@gmail.com', '0772345678', '45, Kandy Road, Kaduwela'),
('Rohan Perera', 'ONLINE', 'rohan.p@yahoo.com', '0773456789', '78, Negombo Road, Wattala'),
('Walk-in Customer', 'WALKIN', NULL, NULL, NULL);

-- ============================================================
-- 4. Seed Categories
-- ============================================================
INSERT IGNORE INTO Category (category_name, description) VALUES
('Beverages', 'Soft drinks, juices, and other beverages'),
('Dairy', 'Milk, cheese, yogurt, and dairy products'),
('Bakery', 'Bread, pastries, and baked goods'),
('Snacks', 'Chips, biscuits, and snack items'),
('Cleaning', 'Household cleaning products');

-- ============================================================
-- 5. Seed Items
-- ============================================================
INSERT IGNORE INTO Item (item_code, item_name, description, category_id, unit_of_measure, selling_price, reorder_level, is_active) VALUES
-- Beverages
('BEV001', 'Coca Cola 1.5L', 'Coca Cola Carbonated Drink', 1, 'UNIT', 250.00, 100, TRUE),
('BEV002', 'Sprite 1.5L', 'Sprite Lemon Lime Drink', 1, 'UNIT', 250.00, 100, TRUE),
('BEV003', 'Milo Powder 400g', 'Milo Chocolate Malt Powder', 1, 'UNIT', 680.00, 50, TRUE),

-- Dairy
('DAI001', 'Fresh Milk 1L', 'Highland Fresh Milk Full Cream', 2, 'LITER', 310.00, 80, TRUE),
('DAI002', 'Cheddar Cheese 200g', 'Anchor Cheddar Cheese Block', 2, 'UNIT', 850.00, 40, TRUE),
('DAI003', 'Yogurt 80g Cup', 'Ambewela Fruit Yogurt', 2, 'UNIT', 65.00, 120, TRUE),

-- Bakery
('BAK001', 'White Bread', 'Freshly Baked White Bread Loaf', 3, 'UNIT', 120.00, 150, TRUE),
('BAK002', 'Wheat Bread', 'Whole Wheat Bread Loaf', 3, 'UNIT', 140.00, 100, TRUE),

-- Snacks
('SNK001', 'Lays Chips 90g', 'Lays Classic Salted Chips', 4, 'UNIT', 180.00, 200, TRUE),
('SNK002', 'Marie Biscuits 400g', 'Munchee Marie Biscuits', 4, 'UNIT', 220.00, 150, TRUE),
('SNK003', 'Chocolate Bar 50g', 'Cadbury Dairy Milk Chocolate', 4, 'UNIT', 185.00, 250, TRUE),

-- Cleaning
('CLN001', 'Sunlight Soap 100g', 'Sunlight Laundry Bar Soap', 5, 'UNIT', 55.00, 200, TRUE),
('CLN002', 'Vim Liquid 500ml', 'Vim Dishwash Liquid', 5, 'LITER', 320.00, 100, TRUE);

-- ============================================================
-- 6. Seed Inventory Locations
-- ============================================================
INSERT IGNORE INTO InventoryLocation (location_name, location_type, description) VALUES
('Main Store Shelf', 'STORE_SHELF', 'Main store shelf for walk-in customers'),
('Store Warehouse', 'STORE_WAREHOUSE', 'Warehouse for backup stock'),
('Online Warehouse', 'ONLINE_WAREHOUSE', 'Separate warehouse for online orders');

-- ============================================================
-- 7. Seed Batches
-- ============================================================
INSERT IGNORE INTO Batch (item_id, batch_number, location_id, received_date, expiry_date, buying_price, quantity, initial_quantity) VALUES
-- Beverages
(1, 'BEV001-B001', 1, '2025-12-01', '2026-06-01', 200.00, 150, 200),
(1, 'BEV001-B002', 2, '2025-12-15', '2026-07-15', 200.00, 200, 200),
(2, 'BEV002-B001', 1, '2025-12-05', '2026-06-05', 200.00, 140, 200),
(3, 'BEV003-B001', 1, '2025-11-20', '2026-11-20', 550.00, 80, 100),

-- Dairy
(4, 'DAI001-B001', 1, '2025-12-24', '2026-01-07', 250.00, 100, 120),
(4, 'DAI001-B002', 1, '2025-12-25', '2026-01-08', 250.00, 110, 120),
(5, 'DAI002-B001', 1, '2025-12-10', '2026-03-10', 700.00, 60, 80),
(6, 'DAI003-B001', 1, '2025-12-23', '2026-01-05', 50.00, 150, 200),

-- Bakery (Short expiry)
(7, 'BAK001-B001', 1, '2025-12-26', '2025-12-28', 90.00, 200, 250),
(8, 'BAK002-B001', 1, '2025-12-26', '2025-12-28', 110.00, 150, 200),

-- Snacks
(9, 'SNK001-B001', 1, '2025-11-15', '2026-11-15', 140.00, 250, 300),
(9, 'SNK001-B002', 2, '2025-12-01', '2026-12-01', 140.00, 400, 400),
(10, 'SNK002-B001', 1, '2025-11-20', '2026-11-20', 180.00, 180, 250),
(11, 'SNK003-B001', 1, '2025-12-10', '2026-09-10', 150.00, 300, 350),
(11, 'SNK003-B002', 3, '2025-12-15', '2026-10-15', 150.00, 400, 400),

-- Cleaning
(12, 'CLN001-B001', 1, '2025-11-01', NULL, 42.00, 250, 300),
(12, 'CLN001-B002', 2, '2025-12-05', NULL, 42.00, 500, 500),
(13, 'CLN002-B001', 1, '2025-11-15', '2027-11-15', 260.00, 120, 150);

-- ============================================================
-- 8. Sample Bills
-- ============================================================
INSERT IGNORE INTO Bill (customer_id, issued_by_user_id, bill_type, serial_no, subtotal, tax_amount, total_amount, status, bill_date) VALUES
(4, 2, 'STORE', 'BILL-2025-001', 1590.00, 0.00, 1590.00, 'PAID', '2025-12-20 10:30:00'),
(4, 3, 'STORE', 'BILL-2025-002', 980.00, 0.00, 980.00, 'PAID', '2025-12-21 14:15:00'),
(1, 2, 'ONLINE', 'BILL-2025-003', 6650.00, 0.00, 6650.00, 'PAID', '2025-12-22 16:45:00');

-- ============================================================
-- 9. Sample Bill Items
-- ============================================================
INSERT IGNORE INTO BillItem (bill_id, item_id, batch_id, quantity, unit_price, total_amount) VALUES
-- Bill 1
(1, 1, 1, 2, 250.00, 500.00),
(1, 9, 11, 3, 180.00, 540.00),
(1, 4, 5, 1, 310.00, 310.00),
(1, 7, 9, 2, 120.00, 240.00),

-- Bill 2
(2, 12, 16, 5, 55.00, 275.00),
(2, 10, 13, 3, 220.00, 660.00),
(2, 6, 8, 1, 65.00, 65.00),

-- Bill 3
(3, 1, 2, 5, 250.00, 1250.00),
(3, 11, 15, 10, 185.00, 1850.00),
(3, 9, 12, 20, 180.00, 3600.00);

-- ============================================================
-- 10. Sample Payments
-- ============================================================
INSERT IGNORE INTO Payment (bill_id, payment_method, payment_date, amount_paid, change_amount, payment_status) VALUES
(1, 'CASH', '2025-12-20 10:30:00', 1590.00, 0.00, 'COMPLETED'),
(2, 'CASH', '2025-12-21 14:15:00', 980.00, 0.00, 'COMPLETED'),
(3, 'CARD', '2025-12-22 16:45:00', 6650.00, 0.00, 'COMPLETED');

-- ============================================================
-- Verification: Show inserted data
-- ============================================================
SELECT 'Roles:', COUNT(*) FROM Role;
SELECT 'Users:', COUNT(*) FROM User;
SELECT 'Customers:', COUNT(*) FROM Customer;
SELECT 'Categories:', COUNT(*) FROM Category;
SELECT 'Items:', COUNT(*) FROM Item;
SELECT 'Locations:', COUNT(*) FROM InventoryLocation;
SELECT 'Batches:', COUNT(*) FROM Batch;
SELECT 'Bills:', COUNT(*) FROM Bill;
SELECT 'Bill Items:', COUNT(*) FROM BillItem;
SELECT 'Payments:', COUNT(*) FROM Payment;
