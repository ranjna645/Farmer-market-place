package com.farmer.model;

import java.io.Serializable;

/**
 * CropItem Model - Represents agricultural crop batches for In-Memory
 * and Session Data Management in Phase 3 & Phase 4.
 */
public class CropItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String cropName;
    private String category;
    private String variety;
    private double quantity;       // Quintals
    private double price;          // ₹ per Quintal
    private double totalValue;     // quantity * price
    private String market;         // APMC Yard
    private String location;       // Origin district/state
    private String farmerEmail;    // Farmer identifier
    private String status;         // Active, Reserved, Sold
    private String createdAt;      // ISO/human timestamp
    private String storageSource;  // "Session Memory" or "Application In-Memory Store"

    public CropItem() {
        this.createdAt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        this.status = "Active";
        this.storageSource = "In-Memory Store";
    }

    public CropItem(String id, String cropName, String category, String variety, 
                    double quantity, double price, String market, String location, String farmerEmail) {
        this();
        this.id = id;
        this.cropName = cropName;
        this.category = category;
        this.variety = variety;
        this.quantity = quantity;
        this.price = price;
        this.totalValue = quantity * price;
        this.market = market;
        this.location = location;
        this.farmerEmail = farmerEmail;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getVariety() { return variety; }
    public void setVariety(String variety) { this.variety = variety; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { 
        this.quantity = quantity; 
        this.totalValue = this.quantity * this.price;
    }

    public double getPrice() { return price; }
    public void setPrice(double price) { 
        this.price = price; 
        this.totalValue = this.quantity * this.price;
    }

    public double getTotalValue() { return totalValue; }
    public void setTotalValue(double totalValue) { this.totalValue = totalValue; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getFarmerEmail() { return farmerEmail; }
    public void setFarmerEmail(String farmerEmail) { this.farmerEmail = farmerEmail; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getStorageSource() { return storageSource; }
    public void setStorageSource(String storageSource) { this.storageSource = storageSource; }

    public String toJson() {
        return "{" +
                "\"id\":\"" + escapeJson(id) + "\"," +
                "\"cropName\":\"" + escapeJson(cropName) + "\"," +
                "\"category\":\"" + escapeJson(category) + "\"," +
                "\"variety\":\"" + escapeJson(variety) + "\"," +
                "\"quantity\":" + quantity + "," +
                "\"price\":" + price + "," +
                "\"totalValue\":" + totalValue + "," +
                "\"market\":\"" + escapeJson(market) + "\"," +
                "\"location\":\"" + escapeJson(location) + "\"," +
                "\"farmerEmail\":\"" + escapeJson(farmerEmail) + "\"," +
                "\"status\":\"" + escapeJson(status) + "\"," +
                "\"createdAt\":\"" + escapeJson(createdAt) + "\"," +
                "\"storageSource\":\"" + escapeJson(storageSource) + "\"" +
                "}";
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
