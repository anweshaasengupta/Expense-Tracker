-- QUICK FIX: Manual Database Setup with Test Users
-- Run this if automatic setup fails

-- Drop and recreate database
DROP DATABASE IF EXISTS expense_tracker;
CREATE DATABASE expense_tracker;
USE expense_tracker;

-- Create users table
CREATE TABLE users (
    user_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    job_name VARCHAR(100),
    monthly_income DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create expenses table
CREATE TABLE expenses (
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

-- Insert test users
INSERT INTO users (user_id, name, email, phone_number, job_name, monthly_income) VALUES
('testuser', 'Test User', 'test@example.com', '1234567890', 'Tester', 45000),
('john123', 'John Doe', 'john@example.com', '9876543210', 'Engineer', 50000),
('jane456', 'Jane Smith', 'jane@example.com', '8765432109', 'Designer', 55000);

-- Insert sample expenses
INSERT INTO expenses (user_id, category, amount, date, note) VALUES
('testuser', 'Food', 500, '2025-12-13', 'Lunch'),
('testuser', 'Transport', 100, '2025-12-13', 'Taxi fare'),
('testuser', 'Entertainment', 200, '2025-12-12', 'Movie tickets'),
('john123', 'Food', 600, '2025-12-13', 'Dinner'),
('john123', 'Shopping', 1500, '2025-12-12', 'Clothes shopping');

-- Verify
SELECT COUNT(*) as total_users FROM users;
SELECT * FROM users;

-- Ready to login with:
-- User ID: testuser
-- Email: test@example.com
