-- The Farmer Marketplace Database Schema
-- Supports SQLite and MySQL JDBC database engines

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fullname VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'farmer',
    state VARCHAR(50) DEFAULT 'Karnataka',
    district VARCHAR(50) DEFAULT 'Bengaluru Urban',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS crops (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    batch_id VARCHAR(50) NOT NULL UNIQUE,
    crop_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    variety VARCHAR(50),
    quantity DOUBLE NOT NULL,
    price DOUBLE NOT NULL,
    total_value DOUBLE NOT NULL,
    market VARCHAR(100) NOT NULL,
    location VARCHAR(100),
    farmer_email VARCHAR(100),
    status VARCHAR(30) DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS market_prices (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    crop_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    market_name VARCHAR(100) NOT NULL,
    state VARCHAR(50) NOT NULL,
    min_price DOUBLE NOT NULL,
    max_price DOUBLE NOT NULL,
    modal_price DOUBLE NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tx_ref VARCHAR(50) NOT NULL UNIQUE,
    crop_name VARCHAR(100) NOT NULL,
    buyer_email VARCHAR(100) NOT NULL,
    farmer_email VARCHAR(100) NOT NULL,
    amount DOUBLE NOT NULL,
    payment_method VARCHAR(50) DEFAULT 'UPI',
    status VARCHAR(30) DEFAULT 'Completed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
