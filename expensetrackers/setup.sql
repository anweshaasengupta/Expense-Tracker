-- Expense Tracker Database Setup Script
-- Run this in MySQL if automatic creation fails
-- Command: mysql -u root -p < setup.sql

-- Create database
CREATE DATABASE IF NOT EXISTS expense_tracker;

-- Use database
USE expense_tracker;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    job_name VARCHAR(100),
    monthly_income DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create expenses table
CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    category VARCHAR(100) NOT NULL,
    amount DOUBLE NOT NULL,
    date DATE NOT NULL,
    note VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_date (user_id, date)
);

-- Display tables
SHOW TABLES;

-- Describe tables
DESCRIBE users;
DESCRIBE expenses;

-- Sample users for testing
INSERT INTO users VALUES ('testuser', 'Test User', 'test@example.com', '1234567890', 'Tester', 45000, NOW());
INSERT INTO users VALUES ('john123', 'John Doe', 'john@example.com', '9876543210', 'Engineer', 50000, NOW());
INSERT INTO users VALUES ('jane456', 'Jane Smith', 'jane@example.com', '8765432109', 'Designer', 55000, NOW());

-- Sample expenses for first test user
INSERT INTO expenses VALUES (NULL, 'testuser', 'Food', 500, '2025-12-13', 'Lunch at restaurant', NOW());
INSERT INTO expenses VALUES (NULL, 'testuser', 'Transport', 100, '2025-12-13', 'Taxi fare', NOW());
INSERT INTO expenses VALUES (NULL, 'testuser', 'Entertainment', 200, '2025-12-12', 'Movie tickets', NOW());

-- Sample expenses for second test user
INSERT INTO expenses VALUES (NULL, 'john123', 'Food', 600, '2025-12-13', 'Dinner', NOW());
INSERT INTO expenses VALUES (NULL, 'john123', 'Shopping', 1500, '2025-12-12', 'Clothes shopping', NOW());
