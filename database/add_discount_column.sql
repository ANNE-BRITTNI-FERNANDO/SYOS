-- Add discount_amount column to Bill table
USE syos_db;

ALTER TABLE Bill 
ADD COLUMN discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 AFTER subtotal;

-- Verify the change
DESCRIBE Bill;
