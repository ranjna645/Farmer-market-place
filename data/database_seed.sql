-- ========================================================
-- The Farmer Marketplace - Master SQL Dataset Dump
-- Database: farmer_marketplace.db / MySQL farmer_db
-- ========================================================

-- 1. Users Table Schema & Dataset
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

INSERT INTO users (fullname, email, phone, password, role, state, district) VALUES 
('Ramesh Gowda', 'farmer@mandi.org', '9845011223', 'farmer123', 'farmer', 'Karnataka', 'Mandya'),
('Bangalore Fresh Foods', 'buyer@freshfoods.com', '9845022334', 'buyer123', 'buyer', 'Karnataka', 'Bengaluru Urban'),
('APMC Admin Board', 'admin@marketplace.gov.in', '9845033445', 'admin123', 'admin', 'Karnataka', 'Bengaluru Urban'),
('Gurdeep Singh', 'gurdeep@farmtech.org', '9814012345', 'farmer123', 'farmer', 'Punjab', 'Amritsar'),
('Suresh Patil', 'suresh@karnatakaagri.org', '9448098765', 'farmer123', 'farmer', 'Karnataka', 'Raichur');

-- 2. Crops Table Schema & Dataset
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

INSERT INTO crops (batch_id, crop_name, category, variety, quantity, price, total_value, market, location, farmer_email) VALUES 
('BATCH-88210', 'Hybrid Tomato', 'Vegetables', 'Shivam Red', 45.0, 3200.0, 144000.0, 'Yeshwanthpur APMC', 'Maddur, Mandya, Karnataka', 'farmer@mandi.org'),
('BATCH-90145', 'Red Onion', 'Vegetables', 'Nashik Quality', 80.0, 2400.0, 192000.0, 'KR Market', 'Challakere, Chitradurga, Karnataka', 'farmer@mandi.org'),
('BATCH-3748', 'Organic Basmati Rice', 'Grains', 'Pusa 1121 Extra Long', 150.0, 5200.0, 780000.0, 'Amritsar Mandi', 'Tarn Taran, Punjab', 'gurdeep@farmtech.org'),
('BATCH-44102', 'Sona Masoori Rice', 'Grains', 'Super Fine Raw', 120.0, 4100.0, 492000.0, 'Raichur APMC Yard', 'Manvi, Raichur, Karnataka', 'suresh@karnatakaagri.org'),
('BATCH-51209', 'Byadgi Dry Chilli', 'Spices', 'Kaddi Grade A', 25.0, 21000.0, 525000.0, 'Byadgi APMC Yard', 'Haveri, Karnataka', 'farmer@mandi.org');

-- 3. Market Prices Table Schema & Dataset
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

INSERT INTO market_prices (crop_name, category, market_name, state, min_price, max_price, modal_price) VALUES 
('Tomato (Hybrid)', 'Vegetables', 'Yeshwanthpur APMC Yard', 'Karnataka', 2800.0, 3600.0, 3250.0),
('Onion (Red Nashik)', 'Vegetables', 'Vashi APMC Market', 'Maharashtra', 2100.0, 2700.0, 2400.0),
('Rice (Sona Masoori)', 'Grains', 'Raichur APMC Yard', 'Karnataka', 3800.0, 4400.0, 4100.0),
('Wheat (Sharbati)', 'Grains', 'Indore APMC Mandi', 'Madhya Pradesh', 2500.0, 3100.0, 2850.0),
('Potato (Jyoti)', 'Vegetables', 'Koyambedu APMC Market', 'Tamil Nadu', 1700.0, 2200.0, 1950.0),
('Organic Basmati Rice', 'Grains', 'Amritsar Grain Mandi', 'Punjab', 4800.0, 5500.0, 5200.0),
('Byadgi Red Chilli', 'Spices', 'Byadgi APMC Yard', 'Karnataka', 18500.0, 23500.0, 21000.0);

-- 4. Transactions Table Schema & Dataset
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

INSERT INTO transactions (tx_ref, crop_name, buyer_email, farmer_email, amount, payment_method, status) VALUES
('TXN-88102', 'Hybrid Tomato (45 Qtl)', 'buyer@freshfoods.com', 'farmer@mandi.org', 144000.0, 'AgriEscrow UPI', 'Completed'),
('TXN-88103', 'Organic Basmati Rice (150 Qtl)', 'buyer@freshfoods.com', 'gurdeep@farmtech.org', 780000.0, 'Bank Transfer NEFT', 'Completed');
