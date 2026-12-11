package com.farmer;

import com.farmer.db.DatabaseManager;
import com.farmer.model.CropDataStore;
import com.farmer.model.CropItem;
import com.farmer.service.DataProcessingEngine;
import com.farmer.service.DataProcessingEngine.AnalyticsResult;
import com.farmer.service.DataProcessingEngine.CategoryMetric;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Phase 4: Data Processing and Final Integration Servlet
 * Fulfills Course Objectives (CLO3):
 * 1. Performing simple data operations (filtering, counting, basic summaries)
 * 2. Displaying aggregated results (totals, averages)
 * 3. Integrating complete flow (input -> process -> display)
 * 4. Final testing and execution of the application
 */
public class Phase4AnalyticsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processPipeline(request, response, "GET");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processPipeline(request, response, "POST");
    }

    private void processPipeline(HttpServletRequest request, HttpServletResponse response, String httpMethod) 
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        long startTime = System.currentTimeMillis();

        String notificationMessage = null;
        String notificationType = "info";

        // STEP 1: [INPUT] - Action check or incoming harvest data entry into integrated pipeline
        String action = request.getParameter("action");
        if ("clear_store".equalsIgnoreCase(action) || "reset_store".equalsIgnoreCase(action)) {
            CropDataStore.clear();
            notificationMessage = "Application In-Memory Store cleared (0 records).";
            notificationType = "info";
        } else if ("load_samples".equalsIgnoreCase(action) || "seed_samples".equalsIgnoreCase(action)) {
            CropDataStore.loadSampleData();
            notificationMessage = "Sample produce records loaded into Application In-Memory Store.";
            notificationType = "info";
        }

        String formatParam = request.getParameter("format");

        if ("POST".equalsIgnoreCase(httpMethod)) {
            String cropName = request.getParameter("cropName");
            if (cropName == null || cropName.trim().isEmpty()) {
                cropName = request.getParameter("crop_name");
            }
            String quantityStr = request.getParameter("quantity");
            if (quantityStr == null || quantityStr.trim().isEmpty()) {
                quantityStr = request.getParameter("qty");
            }
            String priceStr = request.getParameter("price");
            if (priceStr == null || priceStr.trim().isEmpty()) {
                priceStr = request.getParameter("asking_price");
            }

            if (cropName == null || cropName.trim().isEmpty()) {
                notificationMessage = "Validation Error: Crop name is required and cannot be blank.";
                notificationType = "error";
            } else {
                double quantity = -1;
                double price = -1;
                try {
                    if (quantityStr != null) quantity = Double.parseDouble(quantityStr.trim());
                    if (priceStr != null) price = Double.parseDouble(priceStr.trim());
                } catch (NumberFormatException e) {
                    notificationMessage = "Validation Error: Quantity and Asking Price must be valid numeric values.";
                    notificationType = "error";
                }

                if (!"error".equals(notificationType)) {
                    if (quantity <= 0 || price <= 0) {
                        notificationMessage = "Validation Error: Quantity and Asking Price must be greater than zero.";
                        notificationType = "error";
                    } else {
                        String category = getParam(request, "category", "Vegetables");
                        String variety = getParam(request, "variety", "Premium");
                        String market = getParam(request, "market", "Yeshwanthpur APMC");
                        String location = getParam(request, "location", "Karnataka");
                        String farmerEmail = getParam(request, "farmerEmail", "farmer@mandi.org");

                        String batchId = "BATCH-P4-" + (System.currentTimeMillis() % 100000);
                        CropItem newCrop = new CropItem(batchId, cropName.trim(), category, variety, quantity, price, market, location, farmerEmail);
                        newCrop.setStorageSource("Application In-Memory Store");
                        
                        // Store in Application In-Memory Store
                        CropDataStore.add(newCrop);

                        // Also persist in SQLite database for end-to-end integration
                        try {
                            DatabaseManager.executeUpdate(
                                    "INSERT INTO crops (batch_id, crop_name, category, variety, quantity, price, total_value, market, location, farmer_email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                    batchId, cropName.trim(), category, variety, quantity, price, (quantity * price), market, location, farmerEmail);
                        } catch (Exception ignored) {}

                        notificationMessage = "INPUT STAGE COMPLETE: Added [" + cropName.trim() + "] (" + quantity + " Qtl @ ₹" + price + ") into Data Processing Pipeline!";
                        notificationType = "success";
                    }
                }
            }
        }

        // STEP 2: [PROCESS] - Read filter/operation parameters
        String categoryFilter = getParam(request, "category", "");
        String marketFilter = getParam(request, "market", "");
        String keyword = getParam(request, "q", "");
        String sortBy = getParam(request, "sortBy", "");
        Double minPrice = getNullableDoubleParam(request, "minPrice");
        Double maxPrice = getNullableDoubleParam(request, "maxPrice");

        // Fetch dataset from In-Memory Data Store (seeded + user inputs)
        List<CropItem> currentDataset = CropDataStore.getAll();

        // Run Data Operations & Aggregations Engine
        AnalyticsResult result = DataProcessingEngine.processData(
                currentDataset, categoryFilter, marketFilter, keyword, minPrice, maxPrice, sortBy);

        long processDurationMs = System.currentTimeMillis() - startTime;

        // STEP 3: [DISPLAY] - Route to JSON API or Structured HTML Dynamic Output
        String format = request.getParameter("format");
        String acceptHeader = request.getHeader("Accept");
        if ("json".equalsIgnoreCase(format) || (acceptHeader != null && acceptHeader.contains("application/json"))) {
            sendJsonResponse(response, result, processDurationMs, notificationMessage, notificationType);
            return;
        }

        sendHtmlResponse(request, response, result, processDurationMs, notificationMessage, notificationType, httpMethod);
    }

    private void sendJsonResponse(HttpServletResponse response, AnalyticsResult result, 
                                  long durationMs, String message, String messageType) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        boolean isSuccess = !"error".equals(messageType);
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":").append(isSuccess).append(",");
        sb.append("\"processDurationMs\":").append(durationMs).append(",");
        sb.append("\"pipelineStatus\":\"COMPLETE\",");
        sb.append("\"message\":\"").append(message != null ? escapeJson(message) : "Processed").append("\",");
        if (!isSuccess) {
            sb.append("\"error\":\"").append(message != null ? escapeJson(message) : "Validation failed").append("\",");
        }
        sb.append("\"analytics\":").append(result.toJson());
        sb.append("}");
        out.print(sb.toString());
        out.flush();
    }

    private void sendHtmlResponse(HttpServletRequest request, HttpServletResponse response, 
                                  AnalyticsResult result, long durationMs, 
                                  String message, String messageType, String httpMethod) throws IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Phase 4: Data Processing & Final Integration | Tomcat</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
        out.println("</head>");
        out.println("<body class='bg-slate-950 text-slate-100 min-h-screen p-4 sm:p-8 font-sans'>");
        out.println("<div class='max-w-7xl mx-auto space-y-6'>");

        // Header Banner
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 sm:p-8 shadow-2xl flex flex-col md:flex-row md:items-center justify-between gap-4'>");
        out.println("<div>");
        out.println("<div class='inline-flex items-center gap-2 bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 px-3 py-1 rounded-full text-xs font-bold mb-3'>");
        out.println("<span class='w-2 h-2 rounded-full bg-emerald-400'></span> MARKET ANALYTICS &bull; PHASE 4");
        out.println("</div>");
        out.println("<h1 class='text-2xl sm:text-3xl font-extrabold text-white'>Produce Analytics & Inventory Dashboard 📊</h1>");
        out.println("<p class='text-xs text-slate-400 mt-1'>Live Agricultural Produce Inventory, Category Distributions & Volume-Weighted Analytics</p>");
        out.println("</div>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='pages/phase4-demo.html' class='bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs px-4 py-2.5 rounded-xl transition flex items-center gap-1.5 shadow-md'><i class='fa-solid fa-chart-pie'></i> Interactive Dashboard</a>");
        out.println("<a href='index.html' class='bg-slate-800 hover:bg-slate-700 text-slate-300 font-bold text-xs px-4 py-2.5 rounded-xl transition flex items-center gap-1.5'><i class='fa-solid fa-home'></i> Marketplace Home</a>");
        out.println("</div></div>");

        // Notification if present
        if (message != null) {
            String bg = "bg-emerald-950/80 border-emerald-500/50 text-emerald-300";
            if ("warning".equals(messageType)) bg = "bg-amber-950/80 border-amber-500/50 text-amber-300";
            if ("error".equals(messageType)) bg = "bg-rose-950/80 border-rose-500/50 text-rose-300";
            out.println("<div class='p-4 rounded-2xl border " + bg + " text-xs flex items-center justify-between shadow-lg'>");
            out.println("<div class='flex items-center gap-2'><i class='fa-solid " + ("error".equals(messageType) ? "fa-circle-exclamation" : "fa-circle-check") + " text-base'></i> <span class='font-bold'>" + message + "</span></div>");
            out.println("<span class='text-[10px] opacity-75 font-mono'>Integrated Pipeline Execution</span>");
            out.println("</div>");
        }

        // Smart Resilient Fallback Notice if active
        if (result.isFallbackActive && result.fallbackNotice != null) {
            out.println("<div class='p-4 rounded-2xl border bg-amber-950/90 border-amber-500/60 text-amber-200 text-xs flex flex-col sm:flex-row items-start sm:items-center justify-between shadow-xl gap-3'>");
            out.println("<div class='flex items-center gap-2.5'><i class='fa-solid fa-wand-magic-sparkles text-amber-400 text-lg shrink-0'></i><span>" + result.fallbackNotice + "</span></div>");
            out.println("<a href='Phase4AnalyticsServlet' class='bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold px-3 py-1.5 rounded-xl transition whitespace-nowrap shadow-md'>Reset All Filters</a>");
            out.println("</div>");
        }

        // Section 1: Produce Input Stage Form (HTTP POST) - Placed Prominently at Top
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex flex-col sm:flex-row sm:items-center justify-between border-b border-slate-800 pb-3 gap-2'>");
        out.println("<div>");
        out.println("<h3 class='text-base font-extrabold text-white flex items-center gap-2'><i class='fa-solid fa-cloud-arrow-up text-emerald-400'></i> Register Harvest Produce: Direct Entry</h3>");
        out.println("<p class='text-xs text-slate-400 mt-0.5'>Add new harvest crops to marketplace inventory. Real-time valuation and distributions calculate automatically.</p>");
        out.println("</div>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='Phase4AnalyticsServlet?action=load_samples' class='bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs px-3 py-1.5 rounded-xl font-bold transition flex items-center gap-1'><i class='fa-solid fa-folder-open'></i> Load Samples</a>");
        out.println("<a href='Phase4AnalyticsServlet?action=clear_store' class='bg-rose-500/20 hover:bg-rose-500/30 text-rose-300 text-xs px-3 py-1.5 rounded-xl font-bold transition border border-rose-500/30 flex items-center gap-1'><i class='fa-solid fa-trash'></i> Clear Store</a>");
        out.println("</div></div>");

        // Quick Preset Buttons
        out.println("<div class='bg-slate-950/70 p-3.5 rounded-2xl border border-slate-800 space-y-2'>");
        out.println("<span class='text-[11px] font-bold text-amber-300 block'><i class='fa-solid fa-wand-magic-sparkles mr-1'></i> Quick Fill Presets (Click to auto-populate form):</span>");
        out.println("<div class='flex flex-wrap gap-2 text-xs'>");
        out.println("<button type='button' onclick=\"fillForm('Sona Masoori Rice','Grains','Grade A',120,4200,'Yeshwanthpur APMC','Raichur, Karnataka')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🌾 Rice (120 Qtl @ ₹4,200)</button>");
        out.println("<button type='button' onclick=\"fillForm('Hybrid Tomato','Vegetables','Shivam 505',80,3200,'Kolar APMC','Kolar, Karnataka')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🍅 Tomato (80 Qtl @ ₹3,200)</button>");
        out.println("<button type='button' onclick=\"fillForm('Alphonso Mango','Fruits','Ratnagiri GI',40,12000,'Vashi APMC','Ratnagiri, Maharashtra')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🥭 Mango (40 Qtl @ ₹12,000)</button>");
        out.println("<button type='button' onclick=\"fillForm('Nashik Red Onion','Vegetables','Export Grade',150,2400,'Lasalgaon APMC','Nashik, Maharashtra')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🧅 Onion (150 Qtl @ ₹2,400)</button>");
        out.println("<button type='button' onclick=\"fillForm('Byadgi Red Chilli','Spices','Export Stemless',25,22500,'Byadgi APMC','Haveri, Karnataka')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🌶️ Chilli (25 Qtl @ ₹22,500)</button>");
        out.println("<button type='button' onclick=\"fillForm('Kashmiri Walnut','Fruits','Snow White',30,14000,'Azadpur APMC','Anantnag, J&K')\" class='px-2.5 py-1 bg-slate-900 hover:bg-slate-850 text-slate-200 border border-slate-700 rounded-lg font-medium transition'>🥜 Walnut (30 Qtl @ ₹14,000)</button>");
        out.println("</div></div>");

        out.println("<form id='post-crop-form' action='Phase4AnalyticsServlet' method='POST' class='grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 text-xs'>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Crop Commodity Name *</label><input type='text' id='post-cropName' name='cropName' value='Sona Masoori Rice' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Category</label><select id='post-category' name='category' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'><option value='Grains'>Grains</option><option value='Vegetables'>Vegetables</option><option value='Fruits'>Fruits</option><option value='Spices'>Spices</option><option value='Pulses'>Pulses</option></select></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Harvest Quantity (Quintals) *</label><input type='number' id='post-quantity' name='quantity' value='60' step='0.5' min='0.1' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Asking Price (₹ / Qtl) *</label><input type='number' id='post-price' name='price' value='4500' step='10' min='1' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-emerald-400 font-bold'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>APMC Market Yard</label><input type='text' id='post-market' name='market' value='Yeshwanthpur APMC' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Variety / Grade</label><input type='text' id='post-variety' name='variety' value='Grade A' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Origin Location</label><input type='text' id='post-location' name='location' value='Raichur, Karnataka' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");
        out.println("<div class='flex items-end'><button type='submit' class='w-full bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-2 rounded-xl transition flex items-center justify-center gap-1.5 shadow-md'><i class='fa-solid fa-play'></i> Execute Pipeline (POST & Display)</button></div>");
        out.println("</form></div>");

        // Section 2: Aggregated Results KPI Grid
        out.println("<div class='grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4'>");
        
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-2xl p-5 shadow-lg'>");
        out.println("<div class='flex items-center justify-between text-slate-400 text-xs mb-2'><span>Total Harvest Volume</span><i class='fa-solid fa-weight-hanging text-sky-400'></i></div>");
        out.println("<div class='text-2xl font-extrabold text-white'>" + String.format("%.1f", result.totalQuantity) + " <span class='text-xs font-normal text-slate-400'>Quintals</span></div>");
        out.println("<p class='text-[10px] text-slate-500 mt-1'>Aggregated sum of all matching batches</p>");
        out.println("</div>");

        out.println("<div class='bg-slate-900 border border-slate-800 rounded-2xl p-5 shadow-lg'>");
        out.println("<div class='flex items-center justify-between text-slate-400 text-xs mb-2'><span>Gross Market Valuation</span><i class='fa-solid fa-indian-rupee-sign text-emerald-400'></i></div>");
        out.println("<div class='text-2xl font-extrabold text-emerald-400 font-mono'>₹" + String.format("%,.2f", result.totalValuation) + "</div>");
        out.println("<p class='text-[10px] text-slate-500 mt-1'>Total economic inventory valuation</p>");
        out.println("</div>");

        out.println("<div class='bg-slate-900 border border-slate-800 rounded-2xl p-5 shadow-lg'>");
        out.println("<div class='flex items-center justify-between text-slate-400 text-xs mb-2'><span>Weighted Avg Price</span><i class='fa-solid fa-scale-balanced text-amber-400'></i></div>");
        out.println("<div class='text-2xl font-extrabold text-amber-300 font-mono'>₹" + String.format("%,.2f", result.weightedAveragePrice) + " <span class='text-xs font-normal text-slate-400'>/ Qtl</span></div>");
        out.println("<p class='text-[10px] text-slate-500 mt-1'>Arithmetic mean: ₹" + String.format("%.2f", result.arithmeticMeanPrice) + "/Qtl</p>");
        out.println("</div>");

        out.println("<div class='bg-slate-900 border border-slate-800 rounded-2xl p-5 shadow-lg'>");
        out.println("<div class='flex items-center justify-between text-slate-400 text-xs mb-2'><span>Data Operations Count</span><i class='fa-solid fa-filter text-purple-400'></i></div>");
        out.println("<div class='text-2xl font-extrabold text-purple-300'>" + result.matchingRecordCount + " <span class='text-xs font-normal text-slate-400'>of " + result.totalRecordCount + " batches</span></div>");
        out.println("<p class='text-[10px] text-slate-500 mt-1'>Matching active filter criteria</p>");
        out.println("</div>");

        out.println("</div>");

        // Section 2: Market Extremes & Highlights (Min, Max, Highest Volume)
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-3'>");
        out.println("<h3 class='text-xs font-extrabold text-slate-400 uppercase tracking-wider flex items-center gap-2'><i class='fa-solid fa-chart-line text-emerald-400'></i> Market Price Extremes & Inventory Highlights</h3>");
        out.println("<div class='grid grid-cols-1 md:grid-cols-3 gap-4 text-xs'>");
        out.println("<div class='bg-slate-950/80 p-4 rounded-xl border border-slate-800'><span class='text-slate-500 block text-[10px] uppercase font-bold'>Lowest Rate Commodity (Min)</span><strong class='text-sky-300 text-sm block mt-0.5'>" + result.minPriceCropName + "</strong><span class='text-[10px] text-slate-400'>Minimum asking rate across dataset</span></div>");
        out.println("<div class='bg-slate-950/80 p-4 rounded-xl border border-slate-800'><span class='text-slate-500 block text-[10px] uppercase font-bold'>Highest Rate Commodity (Max)</span><strong class='text-emerald-300 text-sm block mt-0.5'>" + result.maxPriceCropName + "</strong><span class='text-[10px] text-slate-400'>Maximum premium rate produce</span></div>");
        out.println("<div class='bg-slate-950/80 p-4 rounded-xl border border-slate-800'><span class='text-slate-500 block text-[10px] uppercase font-bold'>Highest Volume Batch</span><strong class='text-amber-300 text-sm block mt-0.5'>" + (result.highestVolumeCrop != null ? result.highestVolumeCrop.getCropName() + " (" + result.highestVolumeCrop.getQuantity() + " Qtl)" : "None") + "</strong><span class='text-[10px] text-slate-400'>Largest single bulk inventory</span></div>");
        out.println("</div></div>");

        // Section 3: Interactive Filter Control Toolbar
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-800 pb-3'>");
        out.println("<h3 class='text-sm font-bold text-white flex items-center gap-2'><i class='fa-solid fa-sliders text-sky-400'></i> Interactive Data Operations Filter (HTTP GET)</h3>");
        out.println("<a href='Phase4AnalyticsServlet' class='text-slate-400 hover:text-white text-xs font-bold transition'>Clear Filters</a>");
        out.println("</div>");

        out.println("<form action='Phase4AnalyticsServlet' method='GET' class='grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3 text-xs'>");
        
        // Category
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Category</label><select name='category' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'>");
        out.println("<option value='' " + ("".equals(result.appliedCategory) ? "selected" : "") + ">All Categories</option>");
        out.println("<option value='Vegetables' " + ("Vegetables".equalsIgnoreCase(result.appliedCategory) ? "selected" : "") + ">Vegetables</option>");
        out.println("<option value='Grains' " + ("Grains".equalsIgnoreCase(result.appliedCategory) ? "selected" : "") + ">Grains</option>");
        out.println("<option value='Fruits' " + ("Fruits".equalsIgnoreCase(result.appliedCategory) ? "selected" : "") + ">Fruits</option>");
        out.println("<option value='Spices' " + ("Spices".equalsIgnoreCase(result.appliedCategory) ? "selected" : "") + ">Spices</option>");
        out.println("</select></div>");

        // Market
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>APMC Yard</label><input type='text' name='market' value='" + result.appliedMarket + "' placeholder='Yeshwanthpur, Azadpur...' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");

        // Min Price
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Min Price (₹)</label><input type='number' name='minPrice' value='" + (result.appliedMinPrice > 0 ? String.format("%.0f", result.appliedMinPrice) : "") + "' placeholder='0' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");

        // Keyword
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Search Query</label><input type='text' name='q' value='" + result.appliedKeyword + "' placeholder='Rice, Tomato...' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");

        // Sort By
        out.println("<div><label class='block text-slate-400 text-[10px] font-bold mb-1'>Sort By</label><select name='sortBy' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'>");
        out.println("<option value=''>Default Order</option>");
        out.println("<option value='price-asc'>Price: Low to High</option>");
        out.println("<option value='price-desc'>Price: High to Low</option>");
        out.println("<option value='qty-desc'>Volume: High to Low</option>");
        out.println("<option value='name-asc'>Name: A to Z</option>");
        out.println("</select></div>");

        // Submit
        out.println("<div class='flex items-end'><button type='submit' class='w-full bg-sky-600 hover:bg-sky-500 text-white font-bold py-2 rounded-xl transition flex items-center justify-center gap-1.5 shadow-md'><i class='fa-solid fa-magnifying-glass'></i> Apply Filters</button></div>");

        out.println("</form></div>");

        // Section 4: Category Aggregated Breakdown Table
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-800 pb-3'>");
        out.println("<h3 class='text-sm font-bold text-white flex items-center gap-2'><i class='fa-solid fa-layer-group text-amber-400'></i> Category-Wise Aggregations & Distribution Matrix</h3>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='Phase4AnalyticsServlet?action=clear_store' class='bg-rose-500/20 hover:bg-rose-500/30 text-rose-300 text-xs px-3 py-1.5 rounded-xl font-bold transition border border-rose-500/30'>Clear Store</a>");
        out.println("<a href='Phase4AnalyticsServlet?action=load_samples' class='bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs px-3 py-1.5 rounded-xl font-bold transition'>Load Sample Produce</a>");
        out.println("</div></div>");

        if (result.categoryMetrics.isEmpty()) {
            out.println("<div class='bg-slate-950/60 p-6 rounded-2xl border border-slate-800/80 text-center text-slate-400 text-xs italic'><i class='fa-solid fa-folder-open text-xl mb-1 block text-slate-600'></i>No category breakdown data available (Store is empty or no records match filters).</div>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-800 text-slate-400 text-[11px] uppercase tracking-wider'>");
            out.println("<th class='py-2 px-3'>Category</th>");
            out.println("<th class='py-2 px-3 text-center'>Batches Count</th>");
            out.println("<th class='py-2 px-3 text-right'>Total Volume (Qtl)</th>");
            out.println("<th class='py-2 px-3 text-right'>Total Valuation (₹)</th>");
            out.println("<th class='py-2 px-3 text-right'>Weighted Avg Rate (₹/Qtl)</th>");
            out.println("<th class='py-2 px-3 text-right'>% Share of Value</th>");
            out.println("</tr></thead><tbody>");

            for (CategoryMetric cm : result.categoryMetrics.values()) {
                out.println("<tr class='border-b border-slate-800/60 hover:bg-slate-800/40 transition'>");
                out.println("<td class='py-2.5 px-3 font-bold text-slate-200'>" + cm.category + "</td>");
                out.println("<td class='py-2.5 px-3 text-center font-mono text-purple-300 font-bold'>" + cm.count + " batches</td>");
                out.println("<td class='py-2.5 px-3 text-right font-semibold text-sky-400'>" + String.format("%.1f", cm.totalQty) + " Qtl</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-emerald-400 font-bold'>₹" + String.format("%,.2f", cm.totalVal) + "</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-amber-300 font-bold'>₹" + String.format("%,.2f", cm.avgPrice) + "</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-slate-300'>" + String.format("%.1f%%", cm.percentageOfTotal) + "</td>");
                out.println("</tr>");
            }
            out.println("</tbody></table></div>");
        }
        out.println("</div>");

        // Section 4B: Market/Mandi Aggregated Breakdown Table
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='border-b border-slate-800 pb-3'>");
        out.println("<h3 class='text-sm font-bold text-white flex items-center gap-2'><i class='fa-solid fa-building-wheat text-sky-400'></i> APMC Mandi-Wise Aggregations & Volume Distribution</h3>");
        out.println("</div>");

        if (result.marketMetrics.isEmpty()) {
            out.println("<div class='bg-slate-950/60 p-6 rounded-2xl border border-slate-800/80 text-center text-slate-400 text-xs italic'><i class='fa-solid fa-shop text-xl mb-1 block text-slate-600'></i>No APMC Mandi breakdown data available.</div>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-800 text-slate-400 text-[11px] uppercase tracking-wider'>");
            out.println("<th class='py-2 px-3'>APMC Mandi Yard</th>");
            out.println("<th class='py-2 px-3 text-center'>Batches Count</th>");
            out.println("<th class='py-2 px-3 text-right'>Total Volume (Qtl)</th>");
            out.println("<th class='py-2 px-3 text-right'>Total Valuation (₹)</th>");
            out.println("<th class='py-2 px-3 text-right'>Weighted Avg Rate (₹/Qtl)</th>");
            out.println("<th class='py-2 px-3 text-right'>% Share of Value</th>");
            out.println("</tr></thead><tbody>");

            for (DataProcessingEngine.MarketMetric mm : result.marketMetrics.values()) {
                out.println("<tr class='border-b border-slate-800/60 hover:bg-slate-800/40 transition'>");
                out.println("<td class='py-2.5 px-3 font-bold text-slate-200'>" + mm.market + "</td>");
                out.println("<td class='py-2.5 px-3 text-center font-mono text-purple-300 font-bold'>" + mm.count + " batches</td>");
                out.println("<td class='py-2.5 px-3 text-right font-semibold text-sky-400'>" + String.format("%.1f", mm.totalQty) + " Qtl</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-emerald-400 font-bold'>₹" + String.format("%,.2f", mm.totalVal) + "</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-amber-300 font-bold'>₹" + String.format("%,.2f", mm.avgPrice) + "</td>");
                out.println("<td class='py-2.5 px-3 text-right font-mono text-slate-300'>" + String.format("%.1f%%", mm.percentageOfTotal) + "</td>");
                out.println("</tr>");
            }
            out.println("</tbody></table></div>");
        }
        out.println("</div>");

        // Section 5: Filtered Processed Output Records
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-800 pb-3'>");
        out.println("<h3 class='text-sm font-bold text-white flex items-center gap-2'><i class='fa-solid fa-table text-emerald-400'></i> Processed Output Records (" + result.filteredItems.size() + " Matching Records)</h3>");
        out.println("<a href='Phase4AnalyticsServlet?format=json' target='_blank' class='bg-slate-800 hover:bg-slate-700 text-amber-300 text-xs font-bold px-3 py-1.5 rounded-xl transition flex items-center gap-1 border border-slate-700'><i class='fa-solid fa-code'></i> JSON Output Stream</a>");
        out.println("</div>");

        if (result.filteredItems.isEmpty()) {
            out.println("<div class='bg-slate-950/60 p-8 rounded-2xl border border-slate-800/80 text-center text-slate-400 text-xs italic'>No agricultural batches matched your selected filter criteria. Try broadening your search.</div>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-800 text-slate-400 text-[11px] uppercase tracking-wider'>");
            out.println("<th class='py-3 px-3'>Batch ID</th><th class='py-3 px-3'>Crop Name</th><th class='py-3 px-3'>Category</th><th class='py-3 px-3 text-right'>Quantity (Qtl)</th><th class='py-3 px-3 text-right'>Asking Rate</th><th class='py-3 px-3 text-right'>Valuation</th><th class='py-3 px-3'>APMC Yard</th><th class='py-3 px-3'>Location</th>");
            out.println("</tr></thead><tbody>");

            for (CropItem item : result.filteredItems) {
                out.println("<tr class='border-b border-slate-800/60 hover:bg-slate-800/40 transition'>");
                out.println("<td class='py-3 px-3 font-mono text-amber-300 font-bold'>" + item.getId() + "</td>");
                out.println("<td class='py-3 px-3 font-bold text-white'>" + item.getCropName() + " <span class='text-[10px] text-slate-400 font-normal block'>" + item.getVariety() + "</span></td>");
                out.println("<td class='py-3 px-3'><span class='px-2 py-0.5 rounded-full text-[10px] font-bold bg-slate-800 text-slate-300 border border-slate-700'>" + item.getCategory() + "</span></td>");
                out.println("<td class='py-3 px-3 text-right font-semibold text-slate-200'>" + String.format("%.1f", item.getQuantity()) + "</td>");
                out.println("<td class='py-3 px-3 text-right font-mono text-slate-300'>₹" + String.format("%,.2f", item.getPrice()) + "</td>");
                out.println("<td class='py-3 px-3 text-right font-mono font-bold text-emerald-400'>₹" + String.format("%,.2f", item.getTotalValue()) + "</td>");
                out.println("<td class='py-3 px-3 text-slate-300'>" + item.getMarket() + "</td>");
                out.println("<td class='py-3 px-3 text-slate-400 text-[11px]'>" + item.getLocation() + "</td>");
                out.println("</tr>");
            }

            // Summary Totals Row
            out.println("<tr class='bg-slate-950 font-bold text-slate-200 border-t-2 border-slate-700'>");
            out.println("<td class='py-3 px-3 text-amber-400' colspan='3'>INTEGRATED AGGREGATE TOTAL:</td>");
            out.println("<td class='py-3 px-3 text-right text-sky-400 font-mono'>" + String.format("%.1f", result.totalQuantity) + " Qtl</td>");
            out.println("<td class='py-3 px-3 text-right text-amber-300 font-mono'>Avg ₹" + String.format("%.2f", result.weightedAveragePrice) + "</td>");
            out.println("<td class='py-3 px-3 text-right text-emerald-400 font-mono text-sm'>₹" + String.format("%,.2f", result.totalValuation) + "</td>");
            out.println("<td class='py-3 px-3 text-slate-400' colspan='2'>" + result.matchingRecordCount + " batches aggregated</td>");
            out.println("</tr>");

            out.println("</tbody></table></div>");
        }
        out.println("</div>");

        // JavaScript for quick fill form presets
        out.println("<script>");
        out.println("function fillForm(name, cat, varName, qty, price, mkt, loc) {");
        out.println("  document.getElementById('post-cropName').value = name;");
        out.println("  document.getElementById('post-category').value = cat;");
        out.println("  document.getElementById('post-variety').value = varName;");
        out.println("  document.getElementById('post-quantity').value = qty;");
        out.println("  document.getElementById('post-price').value = price;");
        out.println("  document.getElementById('post-market').value = mkt;");
        out.println("  document.getElementById('post-location').value = loc;");
        out.println("  window.scrollTo({ top: 0, behavior: 'smooth' });");
        out.println("}");
        out.println("</script>");

        // Footer
        out.println("<div class='text-center text-xs text-slate-500 py-4'>");
        out.println("Phase 4 Analytics Pipeline • Real-Time Stream Engine • The Farmer Marketplace");
        out.println("</div>");

        out.println("</div></body></html>");
    }

    private String getParam(HttpServletRequest request, String name, String def) {
        String val = request.getParameter(name);
        return (val != null && !val.trim().isEmpty()) ? val.trim() : def;
    }

    private double getDoubleParam(HttpServletRequest request, String name, double def) {
        try {
            String val = request.getParameter(name);
            if (val != null && !val.trim().isEmpty()) return Double.parseDouble(val.trim());
        } catch (Exception ignored) {}
        return def;
    }

    private Double getNullableDoubleParam(HttpServletRequest request, String name) {
        try {
            String val = request.getParameter(name);
            if (val != null && !val.trim().isEmpty()) return Double.parseDouble(val.trim());
        } catch (Exception ignored) {}
        return null;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
