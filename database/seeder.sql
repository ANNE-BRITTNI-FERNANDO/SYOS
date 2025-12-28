-- ============================================================
-- SYOS Grocery Management System - Data Seeder
-- Populates database with realistic test data
-- ============================================================

USE syos_grocery_db;

-- ============================================================
-- Seed Roles
-- ============================================================
INSERT INTO role (name, permissions) VALUES
('ADMIN', 'USER_MANAGEMENT,INVENTORY_MANAGEMENT,BILLING,REPORTS,SYSTEM_CONFIG'),
('EMPLOYEE', 'BILLING,INVENTORY_VIEW,REPORTS_VIEW'),
('ONLINE_CUSTOMER', 'ONLINE_PURCHASE,VIEW_BILLS');

-- ============================================================
-- Seed Users (Password: hashed 'password123')
-- ============================================================
INSERT INTO user (username, password, full_name, email, role_id, is_active) VALUES
('admin', '$2a$10$DUMMY_HASH_ADMIN', 'System Administrator', 'admin@syos.lk', 1, TRUE),
('emp001', '$2a$10$DUMMY_HASH_EMP001', 'Kasun Perera', 'kasun@syos.lk', 2, TRUE),
('emp002', '$2a$10$DUMMY_HASH_EMP002', 'Nimali Fernando', 'nimali@syos.lk', 2, TRUE),
('emp003', '$2a$10$DUMMY_HASH_EMP003', 'Rajesh Kumar', 'rajesh@syos.lk', 2, TRUE);

-- ============================================================
-- Seed Customers
-- ============================================================
INSERT INTO customer (name, email, phone, address, customer_type, username, password, is_active) VALUES
-- Online Customers (Registered)
('Saman Jayawardena', 'saman.j@gmail.com', '+94771234567', '123, Galle Road, Colombo 03', 'ONLINE', 'saman_j', '$2a$10$DUMMY_HASH_CUSTOMER', TRUE),
('Dilini Silva', 'dilini.s@gmail.com', '+94772345678', '45, Kandy Road, Kaduwela', 'ONLINE', 'dilini_s', '$2a$10$DUMMY_HASH_CUSTOMER', TRUE),
('Rohan Perera', 'rohan.p@yahoo.com', '+94773456789', '78, Negombo Road, Wattala', 'ONLINE', 'rohan_p', '$2a$10$DUMMY_HASH_CUSTOMER', TRUE),
('Amaya Wickramasinghe', 'amaya.w@hotmail.com', '+94774567890', '12, Horana Road, Panadura', 'ONLINE', 'amaya_w', '$2a$10$DUMMY_HASH_CUSTOMER', TRUE),
('Thilina Rajapakse', 'thilina.r@gmail.com', '+94775678901', '90, Matara Road, Galle', 'ONLINE', 'thilina_r', '$2a$10$DUMMY_HASH_CUSTOMER', TRUE),

-- Walk-in Customers (No registration)
('Walk-in Customer', NULL, NULL, NULL, 'WALK_IN', NULL, NULL, TRUE);

-- ============================================================
-- Seed Categories
-- ============================================================
INSERT INTO category (code, name, description) VALUES
('BEV', 'Beverages', 'Soft drinks, juices, and other beverages'),
('DAI', 'Dairy', 'Milk, cheese, yogurt, and dairy products'),
('BAK', 'Bakery', 'Bread, pastries, and baked goods'),
('SNK', 'Snacks', 'Chips, biscuits, and snack items'),
('CLN', 'Cleaning', 'Household cleaning products'),
('PER', 'Personal Care', 'Personal hygiene and care products'),
('GRN', 'Grains & Pulses', 'Rice, lentils, flour, and grains'),
('FRZ', 'Frozen Foods', 'Frozen vegetables, meats, and ready meals'),
('CON', 'Condiments', 'Sauces, spices, and condiments'),
('STT', 'Stationery', 'Paper, pens, and office supplies');

-- ============================================================
-- Seed Items (Following code pattern: CategoryCode + Number)
-- ============================================================
INSERT INTO item (code, name, description, category_id, unit_of_measure, reorder_level, current_selling_price, is_active) VALUES
-- Beverages
('BEV001', 'Coca Cola 1.5L', 'Coca Cola Carbonated Drink', 1, 'BOTTLE', 100, 250.00, TRUE),
('BEV002', 'Sprite 1.5L', 'Sprite Lemon Lime Drink', 1, 'BOTTLE', 100, 250.00, TRUE),
('BEV003', 'Milo Powder 400g', 'Milo Chocolate Malt Powder', 1, 'PACK', 50, 680.00, TRUE),
('BEV004', 'Orange Juice 1L', 'Fresh Orange Juice', 1, 'BOTTLE', 60, 320.00, TRUE),

-- Dairy
('DAI001', 'Fresh Milk 1L', 'Highland Fresh Milk Full Cream', 2, 'BOTTLE', 80, 310.00, TRUE),
('DAI002', 'Cheddar Cheese 200g', 'Anchor Cheddar Cheese Block', 2, 'PACK', 40, 850.00, TRUE),
('DAI003', 'Yogurt 80g Cup', 'Ambewela Fruit Yogurt', 2, 'CUP', 120, 65.00, TRUE),
('DAI004', 'Butter 200g', 'Anchor Salted Butter', 2, 'PACK', 50, 720.00, TRUE),

-- Bakery
('BAK001', 'White Bread', 'Freshly Baked White Bread Loaf', 3, 'LOAF', 150, 120.00, TRUE),
('BAK002', 'Wheat Bread', 'Whole Wheat Bread Loaf', 3, 'LOAF', 100, 140.00, TRUE),
('BAK003', 'Butter Cake', 'Butter Cake Slice', 3, 'PIECE', 80, 95.00, TRUE),

-- Snacks
('SNK001', 'Lays Chips 90g', 'Lays Classic Salted Chips', 4, 'PACK', 200, 180.00, TRUE),
('SNK002', 'Marie Biscuits 400g', 'Munchee Marie Biscuits', 4, 'PACK', 150, 220.00, TRUE),
('SNK003', 'Chocolate Bar 50g', 'Cadbury Dairy Milk Chocolate', 4, 'BAR', 250, 185.00, TRUE),
('SNK004', 'Cashew Nuts 100g', 'Roasted Cashew Nuts', 4, 'PACK', 60, 550.00, TRUE),

-- Cleaning
('CLN001', 'Sunlight Soap 100g', 'Sunlight Laundry Bar Soap', 5, 'BAR', 200, 55.00, TRUE),
('CLN002', 'Vim Liquid 500ml', 'Vim Dishwash Liquid', 5, 'BOTTLE', 100, 320.00, TRUE),
('CLN003', 'Harpic Toilet Cleaner 500ml', 'Harpic Toilet Cleaning Liquid', 5, 'BOTTLE', 80, 420.00, TRUE),
('CLN004', 'Comfort Fabric Softener 800ml', 'Comfort Fabric Conditioner', 5, 'BOTTLE', 70, 580.00, TRUE),

-- Personal Care
('PER001', 'Toothpaste 100g', 'Signal White Now Toothpaste', 6, 'TUBE', 150, 285.00, TRUE),
('PER002', 'Shampoo 200ml', 'Sunsilk Shampoo', 6, 'BOTTLE', 120, 395.00, TRUE),
('PER003', 'Soap 100g', 'Lux Beauty Soap', 6, 'BAR', 200, 95.00, TRUE),
('PER004', 'Hand Sanitizer 100ml', 'Dettol Hand Sanitizer', 6, 'BOTTLE', 100, 325.00, TRUE),

-- Grains & Pulses
('GRN001', 'Basmati Rice 5kg', 'Premium Basmati Rice', 7, 'KG', 50, 1850.00, TRUE),
('GRN002', 'Red Lentils 1kg', 'Organic Red Lentils', 7, 'KG', 80, 420.00, TRUE),
('GRN003', 'All Purpose Flour 1kg', 'Prima Wheat Flour', 7, 'KG', 100, 210.00, TRUE),

-- Frozen Foods
('FRZ001', 'Chicken Nuggets 500g', 'Crysbro Chicken Nuggets', 8, 'PACK', 60, 980.00, TRUE),
('FRZ002', 'Mixed Vegetables 400g', 'Frozen Mixed Vegetables', 8, 'PACK', 70, 450.00, TRUE),

-- Condiments
('CON001', 'Tomato Ketchup 500g', 'MD Tomato Ketchup', 9, 'BOTTLE', 80, 380.00, TRUE),
('CON002', 'Soy Sauce 250ml', 'Kikkoman Soy Sauce', 9, 'BOTTLE', 60, 420.00, TRUE),
('CON003', 'Chili Sauce 340g', 'MD Chili Sauce', 9, 'BOTTLE', 70, 365.00, TRUE),

-- Stationery
('STT001', 'A4 Paper 500 Sheets', 'IK Plus A4 Copier Paper', 10, 'REAM', 30, 850.00, TRUE),
('STT002', 'Ballpoint Pen Blue', 'Cello Ballpoint Pen', 10, 'PIECE', 200, 25.00, TRUE),
('STT003', 'Notebook 200 Pages', 'Single Ruled Notebook', 10, 'BOOK', 100, 120.00, TRUE);

-- ============================================================
-- Seed Inventory Locations
-- ============================================================
INSERT INTO inventory_location (name, location_type, description, is_active) VALUES
('Store Shelf', 'STORE_SHELF', 'Main store shelf for walk-in customers', TRUE),
('Store Warehouse', 'STORE_WAREHOUSE', 'Store warehouse for backup stock', TRUE),
('Online Warehouse', 'ONLINE_WAREHOUSE', 'Separate warehouse for online orders', TRUE);

-- ============================================================
-- Seed Batches (Multiple batches per item for FIFO testing)
-- ============================================================
-- Store Shelf Batches
INSERT INTO batch (item_code, batch_number, location_id, received_date, expiry_date, buying_price, quantity, initial_quantity) VALUES
-- Beverages (Store Shelf - Location 1)
('BEV001', 'BCH-BEV001-001', 1, '2025-12-01', '2026-06-01', 200.00, 150, 200),
('BEV001', 'BCH-BEV001-002', 1, '2025-12-15', '2026-07-15', 195.00, 180, 200),
('BEV002', 'BCH-BEV002-001', 1, '2025-12-05', '2026-06-05', 200.00, 140, 200),
('BEV003', 'BCH-BEV003-001', 1, '2025-11-20', '2026-11-20', 550.00, 80, 100),
('BEV004', 'BCH-BEV004-001', 1, '2025-12-20', '2026-01-20', 250.00, 70, 100),

-- Dairy (Store Shelf - Short expiry)
('DAI001', 'BCH-DAI001-001', 1, '2025-12-24', '2026-01-07', 250.00, 100, 120),
('DAI001', 'BCH-DAI001-002', 1, '2025-12-25', '2026-01-08', 245.00, 110, 120),
('DAI002', 'BCH-DAI002-001', 1, '2025-12-10', '2026-03-10', 700.00, 60, 80),
('DAI003', 'BCH-DAI003-001', 1, '2025-12-23', '2026-01-05', 50.00, 150, 200),
('DAI004', 'BCH-DAI004-001', 1, '2025-12-01', '2026-06-01', 600.00, 70, 100),

-- Bakery (Store Shelf - Very short expiry)
('BAK001', 'BCH-BAK001-001', 1, '2025-12-26', '2025-12-28', 90.00, 200, 250),
('BAK002', 'BCH-BAK002-001', 1, '2025-12-26', '2025-12-28', 110.00, 150, 200),
('BAK003', 'BCH-BAK003-001', 1, '2025-12-26', '2025-12-27', 70.00, 100, 150),

-- Snacks (Store Shelf)
('SNK001', 'BCH-SNK001-001', 1, '2025-11-15', '2026-11-15', 140.00, 250, 300),
('SNK002', 'BCH-SNK002-001', 1, '2025-11-20', '2026-11-20', 180.00, 180, 250),
('SNK003', 'BCH-SNK003-001', 1, '2025-12-10', '2026-09-10', 150.00, 300, 350),
('SNK004', 'BCH-SNK004-001', 1, '2025-12-01', '2026-12-01', 450.00, 80, 100),

-- Cleaning (Store Shelf)
('CLN001', 'BCH-CLN001-001', 1, '2025-11-01', NULL, 42.00, 250, 300),
('CLN002', 'BCH-CLN002-001', 1, '2025-11-15', '2027-11-15', 260.00, 120, 150),
('CLN003', 'BCH-CLN003-001', 1, '2025-12-01', '2027-12-01', 350.00, 100, 120),
('CLN004', 'BCH-CLN004-001', 1, '2025-11-20', '2027-11-20', 480.00, 90, 120),

-- Personal Care (Store Shelf)
('PER001', 'BCH-PER001-001', 1, '2025-10-15', '2027-10-15', 230.00, 180, 200),
('PER002', 'BCH-PER002-001', 1, '2025-11-01', '2027-11-01', 320.00, 140, 180),
('PER003', 'BCH-PER003-001', 1, '2025-11-10', '2027-11-10', 75.00, 250, 300),
('PER004', 'BCH-PER004-001', 1, '2025-12-15', '2026-12-15', 270.00, 120, 150),

-- Grains (Store Shelf)
('GRN001', 'BCH-GRN001-001', 1, '2025-10-01', '2026-10-01', 1500.00, 70, 100),
('GRN002', 'BCH-GRN002-001', 1, '2025-11-01', '2026-11-01', 350.00, 100, 150),
('GRN003', 'BCH-GRN003-001', 1, '2025-11-15', '2026-11-15', 170.00, 120, 180),

-- Frozen Foods (Store Shelf)
('FRZ001', 'BCH-FRZ001-001', 1, '2025-11-01', '2026-05-01', 800.00, 80, 100),
('FRZ002', 'BCH-FRZ002-001', 1, '2025-11-10', '2026-05-10', 370.00, 90, 120),

-- Condiments (Store Shelf)
('CON001', 'BCH-CON001-001', 1, '2025-10-20', '2026-10-20', 310.00, 100, 150),
('CON002', 'BCH-CON002-001', 1, '2025-11-05', '2027-11-05', 350.00, 80, 100),
('CON003', 'BCH-CON003-001', 1, '2025-11-15', '2026-11-15', 300.00, 90, 120),

-- Stationery (Store Shelf)
('STT001', 'BCH-STT001-001', 1, '2025-09-01', NULL, 700.00, 40, 60),
('STT002', 'BCH-STT002-001', 1, '2025-10-01', NULL, 18.00, 250, 350),
('STT003', 'BCH-STT003-001', 1, '2025-10-15', NULL, 95.00, 120, 180);

-- Store Warehouse Batches (Backup stock)
INSERT INTO batch (item_code, batch_number, location_id, received_date, expiry_date, buying_price, quantity, initial_quantity) VALUES
('BEV001', 'BCH-BEV001-003', 2, '2025-12-20', '2026-08-20', 190.00, 300, 300),
('SNK001', 'BCH-SNK001-002', 2, '2025-12-01', '2026-12-01', 135.00, 400, 400),
('CLN001', 'BCH-CLN001-002', 2, '2025-12-05', NULL, 40.00, 500, 500),
('PER001', 'BCH-PER001-002', 2, '2025-11-20', '2027-11-20', 225.00, 300, 300);

-- Online Warehouse Batches (Separate stock for online orders)
INSERT INTO batch (item_code, batch_number, location_id, received_date, expiry_date, buying_price, quantity, initial_quantity) VALUES
('BEV001', 'BCH-BEV001-OL1', 3, '2025-12-15', '2026-07-15', 195.00, 250, 250),
('BEV002', 'BCH-BEV002-OL1', 3, '2025-12-10', '2026-07-10', 195.00, 200, 200),
('DAI001', 'BCH-DAI001-OL1', 3, '2025-12-25', '2026-01-08', 245.00, 150, 150),
('SNK001', 'BCH-SNK001-OL1', 3, '2025-12-01', '2026-12-01', 140.00, 300, 300),
('SNK003', 'BCH-SNK003-OL1', 3, '2025-12-15', '2026-10-15', 148.00, 400, 400),
('CLN002', 'BCH-CLN002-OL1', 3, '2025-12-01', '2027-12-01', 255.00, 200, 200),
('PER002', 'BCH-PER002-OL1', 3, '2025-11-20', '2027-11-20', 315.00, 250, 250),
('GRN001', 'BCH-GRN001-OL1', 3, '2025-11-01', '2026-11-01', 1480.00, 100, 100);

-- ============================================================
-- Sample Bills and Transactions
-- ============================================================

-- Store Bill 1 (Walk-in customer)
INSERT INTO bill (bill_date, bill_type, customer_id, processed_by, subtotal, discount, total_amount, bill_status) VALUES
('2025-12-20 10:30:00', 'STORE', 6, 'emp001', 0, 0, 0, 'OPEN');

SET @bill1 = LAST_INSERT_ID();

INSERT INTO bill_item (bill_serial_no, item_code, batch_id, quantity, unit_price, line_discount, line_total) VALUES
(@bill1, 'BEV001', 1, 2, 250.00, 0, 500.00),
(@bill1, 'SNK001', 14, 3, 180.00, 0, 540.00),
(@bill1, 'DAI001', 6, 1, 310.00, 0, 310.00),
(@bill1, 'BAK001', 11, 2, 120.00, 0, 240.00);

UPDATE bill SET subtotal = 1590.00, total_amount = 1590.00, bill_status = 'PAID' WHERE serial_no = @bill1;

INSERT INTO payment (bill_serial_no, payment_method, amount_tendered, change_amount) VALUES
(@bill1, 'CASH', 2000.00, 410.00);

-- Store Bill 2 (Walk-in customer)
INSERT INTO bill (bill_date, bill_type, customer_id, processed_by, subtotal, discount, total_amount, bill_status) VALUES
('2025-12-21 14:15:00', 'STORE', 6, 'emp002', 0, 0, 0, 'OPEN');

SET @bill2 = LAST_INSERT_ID();

INSERT INTO bill_item (bill_serial_no, item_code, batch_id, quantity, unit_price, line_discount, line_total) VALUES
(@bill2, 'CLN001', 19, 5, 55.00, 0, 275.00),
(@bill2, 'PER003', 25, 3, 95.00, 0, 285.00),
(@bill2, 'GRN003', 29, 2, 210.00, 0, 420.00);

UPDATE bill SET subtotal = 980.00, total_amount = 980.00, bill_status = 'PAID' WHERE serial_no = @bill2;

INSERT INTO payment (bill_serial_no, payment_method, amount_tendered, change_amount) VALUES
(@bill2, 'CASH', 1000.00, 20.00);

-- Online Bill 1
INSERT INTO bill (bill_date, bill_type, customer_id, processed_by, subtotal, discount, total_amount, bill_status) VALUES
('2025-12-22 16:45:00', 'ONLINE', 1, NULL, 0, 0, 0, 'OPEN');

SET @bill3 = LAST_INSERT_ID();

INSERT INTO bill_item (bill_serial_no, item_code, batch_id, quantity, unit_price, line_discount, line_total) VALUES
(@bill3, 'BEV001', 40, 5, 250.00, 25.00, 1225.00),
(@bill3, 'SNK003', 44, 10, 185.00, 50.00, 1800.00),
(@bill3, 'GRN001', 47, 2, 1850.00, 0, 3700.00);

UPDATE bill SET subtotal = 6725.00, discount = 75.00, total_amount = 6650.00, bill_status = 'PAID' WHERE serial_no = @bill3;

INSERT INTO payment (bill_serial_no, payment_method, amount_tendered, change_amount) VALUES
(@bill3, 'ONLINE', 6650.00, 0);

-- Store Bill 3
INSERT INTO bill (bill_date, bill_type, customer_id, processed_by, subtotal, discount, total_amount, bill_status) VALUES
('2025-12-23 11:20:00', 'STORE', 6, 'emp001', 0, 0, 0, 'OPEN');

SET @bill4 = LAST_INSERT_ID();

INSERT INTO bill_item (bill_serial_no, item_code, batch_id, quantity, unit_price, line_discount, line_total) VALUES
(@bill4, 'BEV003', 4, 1, 680.00, 0, 680.00),
(@bill4, 'DAI002', 8, 1, 850.00, 0, 850.00),
(@bill4, 'SNK004', 17, 1, 550.00, 0, 550.00);

UPDATE bill SET subtotal = 2080.00, total_amount = 2080.00, bill_status = 'PAID' WHERE serial_no = @bill4;

INSERT INTO payment (bill_serial_no, payment_method, amount_tendered, change_amount) VALUES
(@bill4, 'CASH', 2100.00, 20.00);

-- Online Bill 2
INSERT INTO bill (bill_date, bill_type, customer_id, processed_by, subtotal, discount, total_amount, bill_status) VALUES
('2025-12-24 09:30:00', 'ONLINE', 2, NULL, 0, 0, 0, 'OPEN');

SET @bill5 = LAST_INSERT_ID();

INSERT INTO bill_item (bill_serial_no, item_code, batch_id, quantity, unit_price, line_discount, line_total) VALUES
(@bill5, 'DAI001', 42, 3, 310.00, 0, 930.00),
(@bill5, 'CLN002', 45, 2, 320.00, 0, 640.00),
(@bill5, 'PER002', 46, 2, 395.00, 0, 790.00);

UPDATE bill SET subtotal = 2360.00, total_amount = 2360.00, bill_status = 'PAID' WHERE serial_no = @bill5;

INSERT INTO payment (bill_serial_no, payment_method, amount_tendered, change_amount) VALUES
(@bill5, 'ONLINE', 2360.00, 0);

-- ============================================================
-- Verification Queries
-- ============================================================

-- Show current stock levels
SELECT * FROM v_current_stock ORDER BY item_code, location_type;

-- Show items to reorder
SELECT * FROM v_items_to_reorder;

-- Show daily sales
SELECT * FROM v_daily_sales ORDER BY sale_date DESC, item_code;

-- Show expiry alerts
SELECT * FROM v_expiry_alert;

-- Show all bills
SELECT 
    b.serial_no,
    b.bill_date,
    b.bill_type,
    c.name AS customer_name,
    b.total_amount,
    b.bill_status
FROM bill b
LEFT JOIN customer c ON b.customer_id = c.id
ORDER BY b.serial_no;
