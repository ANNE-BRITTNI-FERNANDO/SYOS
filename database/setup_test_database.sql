-- ============================================================
-- SYOS Test Database Setup
-- Creates a separate test database for unit testing
-- ============================================================

DROP DATABASE IF EXISTS syos_test_db;
CREATE DATABASE syos_test_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE syos_test_db;

-- Import the schema (same structure as production)
SOURCE schema_new.sql;

-- Optional: Add minimal test data (you can skip seeding for tests)
-- The tests will create their own data as needed
