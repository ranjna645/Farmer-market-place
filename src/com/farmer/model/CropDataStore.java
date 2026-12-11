package com.farmer.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * CropDataStore - Thread-safe In-Memory Data Store & State Manager.
 * Fulfills Phase 3 Requirement:
 * "Storing and managing submitted data (in-memory or simple structure)"
 */
public class CropDataStore {

    // Thread-safe in-memory collections
    private static final List<CropItem> inMemoryList = new CopyOnWriteArrayList<>();
    private static final Map<String, CropItem> inMemoryIndex = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    static {
        initDefaultStore();
    }

    public static synchronized void initDefaultStore() {
        if (!initialized) {
            // Load realistic agricultural sample dataset on startup
            loadSampleData();
            initialized = true;
        }
    }

    public static synchronized void resetToDefault() {
        clear();
    }

    public static synchronized void loadSampleData() {
        inMemoryList.clear();
        inMemoryIndex.clear();

        // Realistic diverse agricultural dataset covering all categories and APMC mandis
        add(new CropItem("CROP-101", "Sona Masoori Rice", "Grains", "Grade A", 120.0, 4200.0, "Yeshwanthpur APMC", "Raichur, Karnataka", "farmer@mandi.org"));
        add(new CropItem("CROP-102", "Nashik Red Onion", "Vegetables", "Export Quality", 85.0, 2450.0, "Lasalgaon APMC", "Nashik, Maharashtra", "farmer@mandi.org"));
        add(new CropItem("CROP-103", "Hybrid Tomato", "Vegetables", "Shivam 505", 50.0, 3100.0, "Kolar APMC", "Kolar, Karnataka", "farmer@mandi.org"));
        add(new CropItem("CROP-104", "Sharbati Wheat", "Grains", "Golden Grain", 160.0, 2850.0, "Indore Mandi", "Sehore, MP", "farmer@mandi.org"));
        add(new CropItem("CROP-105", "Alphonso Mango", "Fruits", "Ratnagiri GI", 40.0, 11500.0, "Vashi APMC", "Ratnagiri, Maharashtra", "farmer@mandi.org"));
        add(new CropItem("CROP-106", "Jyoti Potato", "Vegetables", "Grade 1", 95.0, 1950.0, "Azadpur APMC", "Hassan, Karnataka", "farmer@mandi.org"));
        add(new CropItem("CROP-107", "Guntur Red Chilli", "Spices", "Teja Dry", 30.0, 18500.0, "Guntur Mirchi Yard", "Guntur, AP", "farmer@mandi.org"));
        add(new CropItem("CROP-108", "Nagpur Orange", "Fruits", "Fresh Mandarin", 65.0, 4800.0, "Nagpur APMC", "Nagpur, Maharashtra", "farmer@mandi.org"));
        add(new CropItem("CROP-109", "Yellow Pigeon Pea (Toor Dal)", "Pulses", "Desi Bold", 75.0, 9200.0, "Kalaburagi APMC", "Kalaburagi, Karnataka", "farmer@mandi.org"));
        add(new CropItem("CROP-110", "Mustard Seed", "Oilseeds", "Pusa Bold", 110.0, 5400.0, "Bharatpur Mandi", "Alwar, Rajasthan", "farmer@mandi.org"));
    }

    public static void add(CropItem item) {
        if (item == null) return;
        if (item.getId() == null || item.getId().trim().isEmpty()) {
            item.setId("BATCH-" + (System.currentTimeMillis() % 100000));
        }
        item.setStorageSource("Application In-Memory Store");
        
        // Remove existing item if updating
        remove(item.getId());

        inMemoryList.add(0, item);
        inMemoryIndex.put(item.getId(), item);
    }

    public static List<CropItem> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(inMemoryList));
    }

    public static CropItem getById(String id) {
        if (id == null) return null;
        return inMemoryIndex.get(id);
    }

    public static boolean remove(String id) {
        if (id == null) return false;
        CropItem removed = inMemoryIndex.remove(id);
        if (removed != null) {
            inMemoryList.removeIf(c -> id.equalsIgnoreCase(c.getId()));
            return true;
        }
        return false;
    }

    public static int size() {
        return inMemoryList.size();
    }

    public static void clear() {
        inMemoryList.clear();
        inMemoryIndex.clear();
    }
}
