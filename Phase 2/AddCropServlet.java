package com.farmer;

import com.farmer.db.DatabaseManager;
import com.farmer.model.CropDataStore;
import com.farmer.model.CropItem;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AddCropServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        String cropName = request.getParameter("cropName");
        String category = request.getParameter("category");
        String variety = request.getParameter("variety");
        String quantityStr = request.getParameter("quantity");
        String priceStr = request.getParameter("price");
        String market = request.getParameter("market");
        String location = request.getParameter("location");
        String farmerEmail = request.getParameter("farmerEmail");

        String acceptsJson = request.getHeader("Accept");
        String isXhr = request.getHeader("X-Requested-With");
        boolean wantsJson = (acceptsJson != null && acceptsJson.contains("application/json")) || "XMLHttpRequest".equals(isXhr);

        // Validation
        if (cropName == null || cropName.trim().isEmpty()) {
            sendError(response, wantsJson, "Validation Error: Crop name is required and cannot be empty.");
            return;
        }

        double quantity = -1;
        double price = -1;
        try {
            if (quantityStr != null) quantity = Double.parseDouble(quantityStr.trim());
            if (priceStr != null) price = Double.parseDouble(priceStr.trim());
        } catch (NumberFormatException e) {
            sendError(response, wantsJson, "Validation Error: Quantity and price must be valid numeric values.");
            return;
        }

        if (quantity <= 0 || price <= 0) {
            sendError(response, wantsJson, "Validation Error: Quantity and price must be greater than zero.");
            return;
        }

        if (category == null || category.trim().isEmpty()) category = "Vegetables";
        if (variety == null || variety.trim().isEmpty()) variety = "Standard";
        if (market == null || market.trim().isEmpty()) market = "Yeshwanthpur APMC";
        if (location == null || location.trim().isEmpty()) location = "Mandya, Karnataka";
        if (farmerEmail == null || farmerEmail.trim().isEmpty()) farmerEmail = "farmer@mandi.org";
        
        double totalRevenue = quantity * price;
        String batchId = "BATCH-" + (System.currentTimeMillis() % 100000);
        
        // 1. Store in Application In-Memory Store (Phase 3 & Phase 4 shared store)
        CropItem newCrop = new CropItem(batchId, cropName.trim(), category, variety, quantity, price, market, location, farmerEmail);
        newCrop.setStorageSource("Application In-Memory Store");
        CropDataStore.add(newCrop);

        // 2. Store in User Session State
        HttpSession session = request.getSession(true);
        @SuppressWarnings("unchecked")
        List<CropItem> sessionCrops = (List<CropItem>) session.getAttribute("phase3_user_crops");
        if (sessionCrops == null) {
            sessionCrops = new ArrayList<>();
            session.setAttribute("phase3_user_crops", sessionCrops);
        }
        sessionCrops.add(0, newCrop);
        Integer visits = (Integer) session.getAttribute("phase3_interaction_count");
        session.setAttribute("phase3_interaction_count", visits == null ? 1 : visits + 1);

        // 3. Persist in SQL Database
        int rowsInserted = 0;
        try {
            rowsInserted = DatabaseManager.executeUpdate(
                    "INSERT INTO crops (batch_id, crop_name, category, variety, quantity, price, total_value, market, location, farmer_email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    batchId, cropName.trim(), category, variety, quantity, price, totalRevenue, market, location, farmerEmail);
        } catch (Exception ignored) {}
        
        if (wantsJson) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("{\"success\": true, \"message\": \"Crop listing saved and processed!\", \"batchId\": \"" + batchId + "\", \"cropName\": \"" + cropName.trim() + "\", \"totalRevenue\": " + totalRevenue + ", \"rowsInserted\": " + rowsInserted + ", \"inMemoryStoreCount\": " + CropDataStore.size() + "}");
            out.flush();
            return;
        }

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Crop Harvest Recorded | Store & Database Connected</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen flex items-center justify-center p-6'>");
        out.println("<div class='bg-slate-800 p-8 rounded-2xl border border-slate-700 shadow-2xl max-w-lg w-full text-center'>");
        out.println("<div class='w-16 h-16 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center text-3xl mx-auto mb-4'>🌾</div>");
        out.println("<h2 class='text-2xl font-bold text-emerald-400 mb-2'>Crop Harvest Stored & Processed!</h2>");
        out.println("<p class='text-slate-300 text-sm mb-4'>Batch Reference ID: <span class='font-mono font-bold text-amber-300'>" + batchId + "</span></p>");
        out.println("<div class='bg-slate-900/80 p-4 rounded-xl text-left text-xs text-slate-300 space-y-1.5 mb-6 border border-slate-700'>");
        out.println("<p><strong>Crop Name:</strong> " + cropName.trim() + " (" + variety + ")</p>");
        out.println("<p><strong>Category:</strong> " + category + "</p>");
        out.println("<p><strong>Quantity & Price:</strong> " + quantity + " Qtl @ ₹" + price + "/Qtl</p>");
        out.println("<p><strong>Processed Total Value:</strong> <span class='text-emerald-400 font-bold'>₹" + String.format("%.2f", totalRevenue) + "</span></p>");
        out.println("<p><strong>Target APMC Market:</strong> " + market + "</p>");
        out.println("<p><strong>State & Memory Persistence:</strong> Stored in Application In-Memory Store (" + CropDataStore.size() + " total) & Session</p>");
        out.println("</div>");
        out.println("<div class='flex flex-wrap gap-2 justify-center'>");
        out.println("<a href='Phase3SessionServlet' class='bg-sky-600 hover:bg-sky-500 text-white font-bold py-2.5 px-3 rounded-xl transition text-xs'>Phase 3 Session View</a>");
        out.println("<a href='Phase4AnalyticsServlet' class='bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold py-2.5 px-3 rounded-xl transition text-xs'>Phase 4 Analytics View</a>");
        out.println("<a href='pages/farmer/my-crops.html' class='bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-2.5 px-3 rounded-xl transition text-xs'>My Crops &rarr;</a>");
        out.println("</div>");
        out.println("</div></body></html>");
    }

    private void sendError(HttpServletResponse response, boolean wantsJson, String errorMsg) throws IOException {
        if (wantsJson) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"error\": \"" + errorMsg + "\"}");
            out.flush();
            return;
        }
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'><title>Submission Error</title><script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen flex items-center justify-center p-6'>");
        out.println("<div class='bg-slate-800 p-8 rounded-2xl border border-rose-700 shadow-2xl max-w-md w-full text-center'>");
        out.println("<h2 class='text-xl font-bold text-rose-400 mb-2'>Form Validation Failed</h2>");
        out.println("<p class='text-slate-300 text-xs mb-4'>" + errorMsg + "</p>");
        out.println("<a href='javascript:history.back()' class='bg-slate-700 hover:bg-slate-600 text-white text-xs font-bold py-2 px-4 rounded-xl'>Go Back & Correct</a>");
        out.println("</div></body></html>");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String cropName = request.getParameter("cropName");
        if (cropName != null && !cropName.trim().isEmpty()) {
            doPost(request, response);
            return;
        }
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><script src='https://cdn.tailwindcss.com'></script></head><body class='bg-slate-900 text-white p-8'><div class='max-w-md mx-auto bg-slate-800 p-6 rounded-2xl border border-slate-700 text-center'><h3 class='text-emerald-400 font-bold mb-2'>AddCropServlet Active</h3><p class='text-xs text-slate-300 mb-4'>Submit crop inventory via HTTP POST or GET with parameters.</p><a href='pages/servlet-demo.html' class='bg-emerald-600 text-white text-xs px-4 py-2 rounded-xl font-bold'>Open Phase 2 Studio</a></div></body></html>");
    }
}
