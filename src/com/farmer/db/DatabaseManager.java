package com.farmer.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseManager {

    private static String dbPath = null;
    private static boolean initialized = false;

    public static synchronized Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found on classpath: " + e.getMessage());
        }

        if (dbPath == null) {
            String appDir = System.getProperty("catalina.base");
            if (appDir == null) {
                appDir = System.getProperty("user.dir");
            }
            File dbFile = new File(appDir, "farmer_marketplace.db");
            dbPath = dbFile.getAbsolutePath();
            System.out.println("[DatabaseManager] Database file location: " + dbPath);
        }

        String jdbcUrl = "jdbc:sqlite:" + dbPath;
        Connection conn = DriverManager.getConnection(jdbcUrl);
        
        if (!initialized) {
            initializeDatabase(conn);
            initialized = true;
        }

        return conn;
    }

    private static void initializeDatabase(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Create Users Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "fullname TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "phone TEXT NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL DEFAULT 'farmer', " +
                    "state TEXT DEFAULT 'Karnataka', " +
                    "district TEXT DEFAULT 'Bengaluru Urban', " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Create Crops Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS crops (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "batch_id TEXT NOT NULL UNIQUE, " +
                    "crop_name TEXT NOT NULL, " +
                    "category TEXT NOT NULL, " +
                    "variety TEXT, " +
                    "quantity REAL NOT NULL, " +
                    "price REAL NOT NULL, " +
                    "total_value REAL NOT NULL, " +
                    "market TEXT NOT NULL, " +
                    "location TEXT, " +
                    "farmer_email TEXT, " +
                    "status TEXT DEFAULT 'Active', " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Create Market Prices Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS market_prices (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "crop_name TEXT NOT NULL, " +
                    "category TEXT NOT NULL, " +
                    "market_name TEXT NOT NULL, " +
                    "state TEXT NOT NULL, " +
                    "min_price REAL NOT NULL, " +
                    "max_price REAL NOT NULL, " +
                    "modal_price REAL NOT NULL, " +
                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Create Transactions Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "tx_ref TEXT NOT NULL UNIQUE, " +
                    "crop_name TEXT NOT NULL, " +
                    "buyer_email TEXT NOT NULL, " +
                    "farmer_email TEXT NOT NULL, " +
                    "amount REAL NOT NULL, " +
                    "payment_method TEXT DEFAULT 'UPI', " +
                    "status TEXT DEFAULT 'Completed', " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Seed Initial Users if empty
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO users (fullname, email, phone, password, role, state, district) VALUES " +
                            "('Ramesh Gowda', 'farmer@mandi.org', '9845011223', 'farmer123', 'farmer', 'Karnataka', 'Mandya'), " +
                            "('Bangalore Fresh Foods', 'buyer@freshfoods.com', '9845022334', 'buyer123', 'buyer', 'Karnataka', 'Bengaluru Urban'), " +
                            "('APMC Admin Board', 'admin@marketplace.gov.in', '9845033445', 'admin123', 'admin', 'Karnataka', 'Bengaluru Urban')");
                }
            }

            // Seed Initial Market Prices if empty
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM market_prices")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO market_prices (crop_name, category, market_name, state, min_price, max_price, modal_price) VALUES " +
                            "('Tomato (Hybrid)', 'Vegetables', 'Azadpur APMC, Delhi', 'Delhi', 2800, 3600, 3250), " +
                            "('Onion (Red Nashik)', 'Vegetables', 'Vashi APMC, Mumbai', 'Maharashtra', 2100, 2700, 2400), " +
                            "('Rice (Sona Masoori)', 'Grains', 'Yeshwanthpur APMC, Bengaluru', 'Karnataka', 3800, 4400, 4100), " +
                            "('Wheat (Sharbati)', 'Grains', 'Indore Mandi', 'Madhya Pradesh', 2500, 3100, 2850), " +
                            "('Potato (Jyoti)', 'Vegetables', 'Koyambedu APMC, Chennai', 'Tamil Nadu', 1700, 2200, 1950)");
                }
            }

            // Seed Initial Crops if empty
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM crops")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO crops (batch_id, crop_name, category, variety, quantity, price, total_value, market, location, farmer_email) VALUES " +
                            "('BATCH-88210', 'Hybrid Tomato', 'Vegetables', 'Shivam', 45, 3200, 144000, 'Yeshwanthpur APMC', 'Maddur, Mandya', 'farmer@mandi.org'), " +
                            "('BATCH-90145', 'Red Onion', 'Vegetables', 'Nashik Quality', 80, 2400, 192000, 'KR Market', 'Challakere, Chitradurga', 'farmer@mandi.org')");
                }
            }

            System.out.println("[DatabaseManager] Database initialized successfully with seed tables and records.");

        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error initializing database tables: " + e.getMessage());
        }
    }

    public static List<Map<String, String>> executeQuery(String sql, Object... params) {
        List<Map<String, String>> resultList = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String colName = metaData.getColumnName(i);
                        String value = rs.getString(i);
                        row.put(colName, value != null ? value : "");
                    }
                    resultList.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Query Error: " + e.getMessage());
        }
        return resultList;
    }

    public static int executeUpdate(String sql, Object... params) {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Update Error: " + e.getMessage());
            return -1;
        }
    }

    public static String getDbPath() {
        if (dbPath == null) {
            try (Connection conn = getConnection()) {} catch (Exception e) {}
        }
        return dbPath;
    }
}
