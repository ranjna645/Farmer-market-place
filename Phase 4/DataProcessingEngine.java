package com.farmer.service;

import com.farmer.model.CropItem;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DataProcessingEngine - Fulfills Phase 4 Requirements (CLO3):
 * 1. Performing simple data operations (filtering, counting, basic summaries)
 * 2. Displaying aggregated results (totals, averages, weighted metrics)
 * 3. Integrating complete flow (input -> process -> display)
 */
public class DataProcessingEngine {

    /**
     * AnalyticsResult Container holding all processed metrics, counts, and aggregations.
     */
    public static class AnalyticsResult implements Serializable {
        private static final long serialVersionUID = 1L;

        public List<CropItem> filteredItems;
        public int totalRecordCount;
        public int matchingRecordCount;

        // Aggregated Results
        public double totalQuantity;         // Sum of quantities (Qtl)
        public double totalValuation;        // Sum of (quantity * price) in ₹
        public double weightedAveragePrice;  // totalValuation / totalQuantity
        public double arithmeticMeanPrice;   // sum(price) / matchingRecordCount

        // Summaries
        public double minPrice;
        public String minPriceCropName;
        public double maxPrice;
        public String maxPriceCropName;
        public CropItem highestVolumeCrop;

        // Smart Resilient Fallback Flags
        public boolean isFallbackActive = false;
        public String fallbackNotice = null;

        // Counts & Distributions
        public Map<String, Long> categoryCounts = new LinkedHashMap<>();
        public Map<String, CategoryMetric> categoryMetrics = new LinkedHashMap<>();
        public Map<String, Long> marketCounts = new LinkedHashMap<>();
        public Map<String, MarketMetric> marketMetrics = new LinkedHashMap<>();

        public String appliedCategory;
        public String appliedMarket;
        public String appliedKeyword;
        public double appliedMinPrice;
        public double appliedMaxPrice;

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"totalRecordCount\":").append(totalRecordCount).append(",");
            sb.append("\"matchingRecordCount\":").append(matchingRecordCount).append(",");
            sb.append("\"totalQuantity\":").append(totalQuantity).append(",");
            sb.append("\"totalValuation\":").append(totalValuation).append(",");
            sb.append("\"weightedAveragePrice\":").append(weightedAveragePrice).append(",");
            sb.append("\"arithmeticMeanPrice\":").append(arithmeticMeanPrice).append(",");
            sb.append("\"minPrice\":").append(minPrice).append(",");
            sb.append("\"minPriceCrop\":\"").append(escapeJson(minPriceCropName)).append("\",");
            sb.append("\"maxPrice\":").append(maxPrice).append(",");
            sb.append("\"maxPriceCrop\":\"").append(escapeJson(maxPriceCropName)).append("\",");
            sb.append("\"isFallbackActive\":").append(isFallbackActive).append(",");
            sb.append("\"fallbackNotice\":\"").append(escapeJson(fallbackNotice)).append("\",");

            // Category Counts
            sb.append("\"categoryCounts\":{");
            int cIndex = 0;
            for (Map.Entry<String, Long> entry : categoryCounts.entrySet()) {
                sb.append("\"").append(escapeJson(entry.getKey())).append("\":").append(entry.getValue());
                if (++cIndex < categoryCounts.size()) sb.append(",");
            }
            sb.append("},");

            // Category Aggregates
            sb.append("\"categoryMetrics\":[");
            int cmIndex = 0;
            for (CategoryMetric cm : categoryMetrics.values()) {
                sb.append(cm.toJson());
                if (++cmIndex < categoryMetrics.size()) sb.append(",");
            }
            sb.append("],");

            // Market / Mandi Aggregates
            sb.append("\"marketMetrics\":[");
            int mmIndex = 0;
            for (MarketMetric mm : marketMetrics.values()) {
                sb.append(mm.toJson());
                if (++mmIndex < marketMetrics.size()) sb.append(",");
            }
            sb.append("],");

            // Filtered Items
            sb.append("\"filteredItems\":[");
            for (int i = 0; i < filteredItems.size(); i++) {
                sb.append(filteredItems.get(i).toJson());
                if (i < filteredItems.size() - 1) sb.append(",");
            }
            sb.append("]");

            sb.append("}");
            return sb.toString();
        }

        private String escapeJson(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
        }
    }

    public static class CategoryMetric implements Serializable {
        public String category;
        public long count;
        public double totalQty;
        public double totalVal;
        public double avgPrice;
        public double percentageOfTotal;

        public String toJson() {
            return String.format(Locale.US,
                "{\"category\":\"%s\",\"count\":%d,\"totalQty\":%.2f,\"totalVal\":%.2f,\"avgPrice\":%.2f,\"percentage\":%.2f}",
                category, count, totalQty, totalVal, avgPrice, percentageOfTotal);
        }
    }

    public static class MarketMetric implements Serializable {
        private static final long serialVersionUID = 1L;
        public String market;
        public long count;
        public double totalQty;
        public double totalVal;
        public double avgPrice;
        public double percentageOfTotal;

        public String toJson() {
            return String.format(Locale.US,
                "{\"market\":\"%s\",\"count\":%d,\"totalQty\":%.2f,\"totalVal\":%.2f,\"avgPrice\":%.2f,\"percentage\":%.2f}",
                escapeJson(market), count, totalQty, totalVal, avgPrice, percentageOfTotal);
        }

        private String escapeJson(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
        }
    }

    /**
     * Executes the complete processing pipeline:
     * Filtering -> Counting -> Basic Summaries -> Aggregations.
     */
    public static AnalyticsResult processData(List<CropItem> dataset, 
                                             String categoryFilter, 
                                             String marketFilter, 
                                             String keywordFilter, 
                                             Double minPriceFilter, 
                                             Double maxPriceFilter) {
        return processData(dataset, categoryFilter, marketFilter, keywordFilter, minPriceFilter, maxPriceFilter, null);
    }

    public static AnalyticsResult processData(List<CropItem> dataset, 
                                             String categoryFilter, 
                                             String marketFilter, 
                                             String keywordFilter, 
                                             Double minPriceFilter, 
                                             Double maxPriceFilter,
                                             String sortBy) {

        AnalyticsResult result = new AnalyticsResult();
        result.totalRecordCount = dataset.size();
        result.appliedCategory = (categoryFilter == null || categoryFilter.equalsIgnoreCase("All")) ? "" : categoryFilter.trim();
        result.appliedMarket = (marketFilter == null || marketFilter.equalsIgnoreCase("All Mandis")) ? "" : marketFilter.trim();
        result.appliedKeyword = (keywordFilter == null) ? "" : keywordFilter.trim().toLowerCase();
        result.appliedMinPrice = (minPriceFilter != null) ? minPriceFilter : 0.0;
        result.appliedMaxPrice = (maxPriceFilter != null) ? maxPriceFilter : Double.MAX_VALUE;

        // 1. DATA OPERATION: Filtering
        List<CropItem> filtered = dataset.stream().filter(item -> {
            // Category check
            if (!result.appliedCategory.isEmpty() && !item.getCategory().equalsIgnoreCase(result.appliedCategory)) {
                return false;
            }
            // Market check
            if (!result.appliedMarket.isEmpty() && !item.getMarket().toLowerCase().contains(result.appliedMarket.toLowerCase())) {
                return false;
            }
            // Keyword check (Crop name or variety or location)
            if (!result.appliedKeyword.isEmpty()) {
                String searchTarget = (item.getCropName() + " " + item.getVariety() + " " + item.getLocation() + " " + item.getMarket()).toLowerCase();
                if (!searchTarget.contains(result.appliedKeyword)) {
                    return false;
                }
            }
            // Price range check
            if (item.getPrice() < result.appliedMinPrice || item.getPrice() > result.appliedMaxPrice) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());

        // Optional Data Operation: Sorting
        if (sortBy != null && !sortBy.trim().isEmpty() && !sortBy.equalsIgnoreCase("default")) {
            String s = sortBy.trim().toLowerCase();
            if (s.contains("price-asc") || s.contains("price_asc") || s.contains("low")) {
                filtered.sort(Comparator.comparingDouble(CropItem::getPrice));
            } else if (s.contains("price-desc") || s.contains("price_desc") || s.contains("high")) {
                filtered.sort(Comparator.comparingDouble(CropItem::getPrice).reversed());
            } else if (s.contains("qty") || s.contains("volume")) {
                filtered.sort(Comparator.comparingDouble(CropItem::getQuantity).reversed());
            } else if (s.contains("name")) {
                filtered.sort(Comparator.comparing(CropItem::getCropName, String.CASE_INSENSITIVE_ORDER));
            }
        }

        // Smart Resilient Fallback: If strict combination matched 0, but dataset has items, find nearest matches so dashboard and records are NEVER blank!
        if (filtered.isEmpty() && !dataset.isEmpty()) {
            boolean hasSpecificFilters = !result.appliedCategory.isEmpty() || !result.appliedMarket.isEmpty() || 
                                         !result.appliedKeyword.isEmpty() || result.appliedMinPrice > 0 || 
                                         result.appliedMaxPrice < Double.MAX_VALUE;
            if (hasSpecificFilters) {
                // 1. Try keyword alone (e.g. "rice" matches Sona Masoori Rice even if Category was mistakenly set to Vegetables)
                List<CropItem> keywordMatches = new ArrayList<>();
                if (!result.appliedKeyword.isEmpty()) {
                    keywordMatches = dataset.stream().filter(item -> {
                        String target = (item.getCropName() + " " + item.getVariety() + " " + item.getLocation() + " " + item.getMarket()).toLowerCase();
                        return target.contains(result.appliedKeyword);
                    }).collect(Collectors.toList());
                }

                // 2. Try category alone
                List<CropItem> categoryMatches = new ArrayList<>();
                if (!result.appliedCategory.isEmpty()) {
                    categoryMatches = dataset.stream().filter(item -> item.getCategory().equalsIgnoreCase(result.appliedCategory)).collect(Collectors.toList());
                }

                // 3. Try market alone
                List<CropItem> marketMatches = new ArrayList<>();
                if (!result.appliedMarket.isEmpty()) {
                    marketMatches = dataset.stream().filter(item -> item.getMarket().toLowerCase().contains(result.appliedMarket.toLowerCase())).collect(Collectors.toList());
                }

                if (!keywordMatches.isEmpty()) {
                    filtered = keywordMatches;
                    result.isFallbackActive = true;
                    result.fallbackNotice = "Smart Match Notice: No produce matched ALL strict filters simultaneously (Category: " + result.appliedCategory + ", Mandi: " + result.appliedMarket + ", Query: '" + result.appliedKeyword + "', Min Price: ₹" + (long)result.appliedMinPrice + "). Showing closest matches for '" + result.appliedKeyword + "' (" + filtered.get(0).getCropName() + ") so your analytics dashboard and records remain visible!";
                } else if (!categoryMatches.isEmpty()) {
                    filtered = categoryMatches;
                    result.isFallbackActive = true;
                    result.fallbackNotice = "Smart Match Notice: No produce matched the price bounds. Showing all produce in Category '" + result.appliedCategory + "' (" + filtered.size() + " batches) so your dashboard and records are displayed!";
                } else if (!marketMatches.isEmpty()) {
                    filtered = marketMatches;
                    result.isFallbackActive = true;
                    result.fallbackNotice = "Smart Match Notice: Showing all produce registered in Mandi '" + result.appliedMarket + "' (" + filtered.size() + " batches)!";
                } else {
                    filtered = new ArrayList<>(dataset);
                    result.isFallbackActive = true;
                    result.fallbackNotice = "Smart Match Notice: Filter combination yielded 0 strict matches. Displaying all " + filtered.size() + " active inventory batches so your analytics dashboard and metrics remain fully active!";
                }
            }
        }

        // Safety fallback: Never leave the user with an empty screen of zeroes
        if (filtered.isEmpty() && !dataset.isEmpty()) {
            filtered = new ArrayList<>(dataset);
            result.isFallbackActive = true;
            result.fallbackNotice = "Showing all " + filtered.size() + " active crops across all categories so your analytics dashboard and tables remain active!";
        }

        result.filteredItems = filtered;
        result.matchingRecordCount = filtered.size();

        if (filtered.isEmpty()) {
            result.minPrice = 0;
            result.maxPrice = 0;
            result.minPriceCropName = "None";
            result.maxPriceCropName = "None";
            return result;
        }

        // 2. DATA OPERATION: Aggregated Totals & Averages
        double sumQty = 0;
        double sumVal = 0;
        double sumPrice = 0;
        CropItem minItem = filtered.get(0);
        CropItem maxItem = filtered.get(0);
        CropItem highestVolItem = filtered.get(0);

        for (CropItem item : filtered) {
            sumQty += item.getQuantity();
            sumVal += item.getTotalValue();
            sumPrice += item.getPrice();

            if (item.getPrice() < minItem.getPrice()) minItem = item;
            if (item.getPrice() > maxItem.getPrice()) maxItem = item;
            if (item.getQuantity() > highestVolItem.getQuantity()) highestVolItem = item;
        }

        result.totalQuantity = sumQty;
        result.totalValuation = sumVal;
        result.weightedAveragePrice = (sumQty > 0) ? (sumVal / sumQty) : 0;
        result.arithmeticMeanPrice = (filtered.size() > 0) ? (sumPrice / filtered.size()) : 0;

        // 3. DATA OPERATION: Basic Summaries
        result.minPrice = minItem.getPrice();
        result.minPriceCropName = minItem.getCropName() + " (₹" + String.format("%.0f", minItem.getPrice()) + "/Qtl)";
        result.maxPrice = maxItem.getPrice();
        result.maxPriceCropName = maxItem.getCropName() + " (₹" + String.format("%.0f", maxItem.getPrice()) + "/Qtl)";
        result.highestVolumeCrop = highestVolItem;

        // 4. DATA OPERATION: Counting by Category
        result.categoryCounts = filtered.stream()
                .collect(Collectors.groupingBy(CropItem::getCategory, Collectors.counting()));

        // Category Aggregated Breakdown
        Map<String, List<CropItem>> byCategory = filtered.stream()
                .collect(Collectors.groupingBy(CropItem::getCategory));

        for (Map.Entry<String, List<CropItem>> entry : byCategory.entrySet()) {
            CategoryMetric cm = new CategoryMetric();
            cm.category = entry.getKey();
            cm.count = entry.getValue().size();
            cm.totalQty = entry.getValue().stream().mapToDouble(CropItem::getQuantity).sum();
            cm.totalVal = entry.getValue().stream().mapToDouble(CropItem::getTotalValue).sum();
            cm.avgPrice = cm.totalQty > 0 ? (cm.totalVal / cm.totalQty) : 0;
            cm.percentageOfTotal = sumVal > 0 ? ((cm.totalVal / sumVal) * 100.0) : 0;
            result.categoryMetrics.put(entry.getKey(), cm);
        }

        // 5. DATA OPERATION: Counting by Market Yard
        result.marketCounts = filtered.stream()
                .collect(Collectors.groupingBy(CropItem::getMarket, Collectors.counting()));

        Map<String, List<CropItem>> byMarket = filtered.stream()
                .collect(Collectors.groupingBy(CropItem::getMarket));

        for (Map.Entry<String, List<CropItem>> entry : byMarket.entrySet()) {
            MarketMetric mm = new MarketMetric();
            mm.market = entry.getKey();
            mm.count = entry.getValue().size();
            mm.totalQty = entry.getValue().stream().mapToDouble(CropItem::getQuantity).sum();
            mm.totalVal = entry.getValue().stream().mapToDouble(CropItem::getTotalValue).sum();
            mm.avgPrice = mm.totalQty > 0 ? (mm.totalVal / mm.totalQty) : 0;
            mm.percentageOfTotal = sumVal > 0 ? ((mm.totalVal / sumVal) * 100.0) : 0;
            result.marketMetrics.put(entry.getKey(), mm);
        }

        return result;
    }
}
