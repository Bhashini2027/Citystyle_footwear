-- Database Creation
CREATE DATABASE IF NOT EXISTS citystyle_db;
USE citystyle_db;

-- ==========================================
-- Table Structure
-- ==========================================

-- Users Table
CREATE TABLE users (
    user_id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Categories Table
CREATE TABLE categories (
    category_id VARCHAR(50) PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL
);

-- Shoes Table
CREATE TABLE shoes (
    shoe_id VARCHAR(50) PRIMARY KEY,
    model VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL,
    category_id VARCHAR(50),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

-- Orders Table
CREATE TABLE orders (
    order_id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50),
    total_amount DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    payment_method VARCHAR(50),
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Order Items Table (Details of each order)
CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(50),
    shoe_id VARCHAR(50),
    quantity INT NOT NULL,
    price_at_purchase DECIMAL(10, 2) NOT NULL, -- Store price at time of order in case it changes later
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (shoe_id) REFERENCES shoes(shoe_id)
);

-- ==========================================
-- Initial Data Seeding
-- ==========================================

-- Insert Users
INSERT INTO users (user_id, username, password, role) VALUES
('U001', 'bhashini', 'bhashini2027', 'Admin'),
('U002', 'chathu', 'chathu2027', 'Customer');

-- Insert Categories
INSERT INTO categories (category_id, category_name) VALUES
('C1', 'Sports'),
('C2', 'Formal'),
('C3', 'Casual');

-- Insert Inventory (Shoes)
INSERT INTO shoes (shoe_id, model, price, stock_quantity, category_id) VALUES
('S1', 'Air Max', 120.00, 20, 'C1'),
('S2', 'Oxford Brown', 85.00, 15, 'C2'),
('S3', 'Classic Runner', 95.00, 25, 'C3');
