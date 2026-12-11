package com.farmer;

import com.farmer.model.CropDataStore;
import com.farmer.model.CropItem;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Phase 3: Data Handling and State Management Servlet
 * Fulfills Course Objectives (CLO3):
 * 1. Storing and managing submitted data (in-memory or simple structure)
 * 2. Displaying processed data dynamically to users
 * 3. Managing user interaction flow using sessions (basic usage)
 * 4. Formatting and presenting data in structured form (tables/output view)
 */
public class Phase3SessionServlet extends HttpServlet {

    private static final String SESSION_KEY_ITEMS = "phase3_user_crops";
    private static final String SESSION_KEY_VISITS = "phase3_interaction_count";
    private static final String SESSION_KEY_WIZARD_STEP = "phase3_wizard_step";
    private static final String SESSION_KEY_LAST_ACTION = "phase3_last_action";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @SuppressWarnings("unchecked")
    private void processRequest(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // 1. Session State Management
        HttpSession session = request.getSession(true);
        Integer interactionCount = (Integer) session.getAttribute(SESSION_KEY_VISITS);
        if (interactionCount == null) {
            interactionCount = 1;
        } else {
            interactionCount++;
        }
        session.setAttribute(SESSION_KEY_VISITS, interactionCount);

        List<CropItem> sessionCrops = (List<CropItem>) session.getAttribute(SESSION_KEY_ITEMS);
        if (sessionCrops == null) {
            sessionCrops = new ArrayList<>();
            session.setAttribute(SESSION_KEY_ITEMS, sessionCrops);
        }

        String action = request.getParameter("action");
        if (action == null) action = "view";

        String notificationMessage = null;
        String notificationType = "info";

        // 2. Action Routing & Data Handling
        switch (action) {
            case "add_session":
            case "add_store": {
                // Collect and validate actual user form inputs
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
                    break;
                }

                double quantity = -1;
                double price = -1;
                try {
                    if (quantityStr != null) quantity = Double.parseDouble(quantityStr.trim());
                    if (priceStr != null) price = Double.parseDouble(priceStr.trim());
                } catch (NumberFormatException e) {
                    notificationMessage = "Validation Error: Quantity and Asking Price must be valid numeric values.";
                    notificationType = "error";
                    break;
                }

                if (quantity <= 0 || price <= 0) {
                    notificationMessage = "Validation Error: Quantity and Asking Price must be positive values.";
                    notificationType = "error";
                    break;
                }

                String category = getParam(request, "category", "Produce");
                String variety = getParam(request, "variety", "Standard");
                String market = getParam(request, "market", "APMC Yard");
                String location = getParam(request, "location", "India");
                String farmerEmail = (String) session.getAttribute("user");
                if (farmerEmail == null || farmerEmail.isEmpty()) farmerEmail = "farmer@mandi.org";

                String itemId = "BATCH-" + (System.currentTimeMillis() % 100000);
                CropItem newItem = new CropItem(itemId, cropName.trim(), category, variety, quantity, price, market, location, farmerEmail);

                if ("add_store".equalsIgnoreCase(action)) {
                    newItem.setStorageSource("Application In-Memory Store");
                    CropDataStore.add(newItem);
                    notificationMessage = "Crop [" + cropName.trim() + "] (" + quantity + " Qtl @ ₹" + price + ") stored in Application In-Memory Store!";
                } else {
                    newItem.setStorageSource("Session Memory");
                    sessionCrops.add(0, newItem);
                    notificationMessage = "Crop [" + cropName.trim() + "] (" + quantity + " Qtl @ ₹" + price + ") added to active HttpSession Memory!";
                }
                notificationType = "success";
                session.setAttribute(SESSION_KEY_LAST_ACTION, "Stored " + cropName.trim() + " (" + quantity + " Qtl)");
                break;
            }

            case "commit_session": {
                // Commit session items into Global In-Memory Store
                int count = sessionCrops.size();
                if (count > 0) {
                    for (CropItem item : sessionCrops) {
                        CropItem committedItem = new CropItem(
                                "BATCH-" + (System.currentTimeMillis() % 100000) + "-" + (int)(Math.random()*900+100),
                                item.getCropName(), item.getCategory(), item.getVariety(),
                                item.getQuantity(), item.getPrice(), item.getMarket(),
                                item.getLocation(), item.getFarmerEmail());
                        committedItem.setStorageSource("Application In-Memory Store");
                        CropDataStore.add(committedItem);
                    }
                    sessionCrops.clear();
                    notificationMessage = "Successfully committed " + count + " session item(s) to Application In-Memory Store!";
                    notificationType = "success";
                    session.setAttribute(SESSION_KEY_LAST_ACTION, "Committed " + count + " items from session to application store");
                } else {
                    notificationMessage = "Session is currently empty. Add crops first before committing.";
                    notificationType = "warning";
                }
                break;
            }

            case "remove_session": {
                String idToRemove = request.getParameter("id");
                if (idToRemove != null) {
                    boolean removed = sessionCrops.removeIf(c -> idToRemove.equalsIgnoreCase(c.getId()));
                    if (!removed) {
                        CropDataStore.remove(idToRemove);
                    }
                    notificationMessage = "Item ID [" + idToRemove + "] removed successfully.";
                    notificationType = "info";
                }
                break;
            }

            case "clear_session": {
                sessionCrops.clear();
                notificationMessage = "Active HttpSession crop list cleared.";
                notificationType = "warning";
                session.setAttribute(SESSION_KEY_LAST_ACTION, "Cleared session crops");
                break;
            }

            case "clear_store":
            case "reset_store": {
                CropDataStore.clear();
                notificationMessage = "Application In-Memory Store cleared (0 records).";
                notificationType = "info";
                break;
            }

            case "commit_wizard": {
                // Final confirmation from wizard form: Read parameters or session attributes and commit
                String cName = getParam(request, "cropName", (String) session.getAttribute("wiz_crop"));
                String cCat = getParam(request, "category", (String) session.getAttribute("wiz_category"));
                double cQty = getDoubleParam(request, "quantity", session.getAttribute("wiz_qty") != null ? (Double) session.getAttribute("wiz_qty") : 0);
                double cPrice = getDoubleParam(request, "price", session.getAttribute("wiz_price") != null ? (Double) session.getAttribute("wiz_price") : 0);
                String cMkt = getParam(request, "market", (String) session.getAttribute("wiz_market"));

                if (cName != null && !cName.trim().isEmpty() && cQty > 0 && cPrice > 0) {
                    CropItem wizardItem = new CropItem("WIZ-" + (System.currentTimeMillis() % 100000),
                            cName.trim(), cCat != null ? cCat : "Produce", "Standard", cQty, cPrice,
                            cMkt != null ? cMkt : "APMC", "India", "farmer@mandi.org");
                    CropDataStore.add(wizardItem);
                    notificationMessage = "Wizard Finalized: Multi-step session flow committed [" + cName + "] (" + cQty + " Qtl @ ₹" + cPrice + ") to In-Memory Store!";
                    notificationType = "success";
                }
                session.removeAttribute("wiz_crop");
                session.removeAttribute("wiz_category");
                session.removeAttribute("wiz_qty");
                session.removeAttribute("wiz_price");
                session.removeAttribute("wiz_market");
                session.setAttribute(SESSION_KEY_WIZARD_STEP, 1);
                break;
            }

            case "seed_samples":
            case "load_samples": {
                CropDataStore.loadSampleData();
                notificationMessage = "Sample produce records loaded into Application In-Memory Store.";
                notificationType = "info";
                break;
            }

            case "wizard_step": {
                // Multi-step user interaction flow managed by HttpSession
                String step = request.getParameter("step");
                if ("1".equals(step)) {
                    String cName = request.getParameter("cropName");
                    String qStr = request.getParameter("quantity");
                    if (cName == null || cName.trim().isEmpty()) {
                        notificationMessage = "Validation Error: Crop name is required in Step 1.";
                        notificationType = "error";
                    } else {
                        double qty = -1;
                        try { if (qStr != null) qty = Double.parseDouble(qStr.trim()); } catch (Exception ignored) {}
                        if (qty <= 0) {
                            notificationMessage = "Validation Error: Quantity must be positive in Step 1.";
                            notificationType = "error";
                        } else {
                            session.setAttribute("wiz_crop", cName.trim());
                            session.setAttribute("wiz_qty", qty);
                            session.setAttribute("wiz_category", getParam(request, "category", "Vegetables"));
                            session.setAttribute(SESSION_KEY_WIZARD_STEP, 2);
                            notificationMessage = "Step 1 Completed: Crop specification stored in Session.";
                            notificationType = "info";
                        }
                    }
                } else if ("2".equals(step)) {
                    String pStr = request.getParameter("price");
                    double pr = -1;
                    try { if (pStr != null) pr = Double.parseDouble(pStr.trim()); } catch (Exception ignored) {}
                    if (pr <= 0) {
                        notificationMessage = "Validation Error: Asking price must be positive in Step 2.";
                        notificationType = "error";
                    } else {
                        session.setAttribute("wiz_price", pr);
                        session.setAttribute("wiz_market", getParam(request, "market", "APMC Yard"));
                        session.setAttribute(SESSION_KEY_WIZARD_STEP, 3);
                        notificationMessage = "Step 2 Completed: Market pricing stored in Session.";
                        notificationType = "info";
                    }
                } else if ("3".equals(step)) {
                    // Final confirmation: Assemble and commit to in-memory store
                    String cName = (String) session.getAttribute("wiz_crop");
                    String cCat = (String) session.getAttribute("wiz_category");
                    Double cQty = (Double) session.getAttribute("wiz_qty");
                    Double cPrice = (Double) session.getAttribute("wiz_price");
                    String cMkt = (String) session.getAttribute("wiz_market");

                    if (cName != null && cQty != null && cPrice != null) {
                        CropItem wizardItem = new CropItem("WIZ-" + (System.currentTimeMillis() % 10000),
                                cName, cCat != null ? cCat : "Produce", "Standard", cQty, cPrice,
                                cMkt != null ? cMkt : "APMC", "India", "farmer@mandi.org");
                        CropDataStore.add(wizardItem);
                        notificationMessage = "Step 3 Finalized: Multi-step session flow committed [" + cName + "] to In-Memory Store!";
                        notificationType = "success";
                    }
                    session.removeAttribute("wiz_crop");
                    session.removeAttribute("wiz_category");
                    session.removeAttribute("wiz_qty");
                    session.removeAttribute("wiz_price");
                    session.removeAttribute("wiz_market");
                    session.setAttribute(SESSION_KEY_WIZARD_STEP, 1);
                }
                break;
            }

            case "invalidate_session": {
                session.invalidate();
                // Return fresh session redirect or fresh page
                session = request.getSession(true);
                sessionCrops = new ArrayList<>();
                session.setAttribute(SESSION_KEY_ITEMS, sessionCrops);
                session.setAttribute(SESSION_KEY_VISITS, 1);
                notificationMessage = "HttpSession terminated and renewed! (New Session ID generated)";
                notificationType = "warning";
                break;
            }

            default: {
                // If direct post without specific action, handle as crop addition if cropName provided
                String cropName = request.getParameter("cropName");
                if (cropName != null && !cropName.trim().isEmpty()) {
                    double qty = getDoubleParam(request, "quantity", 0);
                    double pr = getDoubleParam(request, "price", 0);
                    if (qty > 0 && pr > 0) {
                        CropItem directItem = new CropItem("BATCH-" + (System.currentTimeMillis() % 100000),
                                cropName.trim(), getParam(request, "category", "Produce"), "Standard", qty, pr,
                                getParam(request, "market", "APMC Yard"), "India", "farmer@mandi.org");
                        CropDataStore.add(directItem);
                        notificationMessage = "Crop [" + cropName.trim() + "] stored in Application In-Memory Store!";
                        notificationType = "success";
                    }
                }
                break;
            }
        }

        // 3. Check for JSON format request
        String format = request.getParameter("format");
        String acceptHeader = request.getHeader("Accept");
        if ("json".equalsIgnoreCase(format) || (acceptHeader != null && acceptHeader.contains("application/json"))) {
            sendJsonResponse(response, session, sessionCrops, notificationMessage, notificationType);
            return;
        }

        // 4. Structured Output View Presentation (Dynamic HTML)
        sendHtmlResponse(request, response, session, sessionCrops, notificationMessage, notificationType);
    }

    private void sendJsonResponse(HttpServletResponse response, HttpSession session, 
                                  List<CropItem> sessionCrops, String message, String messageType) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        boolean isSuccess = !"error".equals(messageType);
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":").append(isSuccess).append(",");
        sb.append("\"sessionId\":\"").append(session.getId()).append("\",");
        sb.append("\"interactionCount\":").append(session.getAttribute(SESSION_KEY_VISITS)).append(",");
        sb.append("\"message\":\"").append(message != null ? escapeJson(message) : "OK").append("\",");
        if (!isSuccess) {
            sb.append("\"error\":\"").append(message != null ? escapeJson(message) : "Validation failed").append("\",");
        }
        sb.append("\"sessionItemCount\":").append(sessionCrops.size()).append(",");
        sb.append("\"inMemoryStoreCount\":").append(CropDataStore.size()).append(",");

        sb.append("\"sessionCrops\":[");
        for (int i = 0; i < sessionCrops.size(); i++) {
            sb.append(sessionCrops.get(i).toJson());
            if (i < sessionCrops.size() - 1) sb.append(",");
        }
        sb.append("],");

        List<CropItem> storeItems = CropDataStore.getAll();
        sb.append("\"inMemoryCrops\":[");
        for (int i = 0; i < storeItems.size(); i++) {
            sb.append(storeItems.get(i).toJson());
            if (i < storeItems.size() - 1) sb.append(",");
        }
        sb.append("]");

        sb.append("}");
        out.print(sb.toString());
        out.flush();
    }

    private void sendHtmlResponse(HttpServletRequest request, HttpServletResponse response, 
                                  HttpSession session, List<CropItem> sessionCrops, 
                                  String message, String messageType) throws IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String creationTime = sdf.format(new Date(session.getCreationTime()));
        String lastAccessed = sdf.format(new Date(session.getLastAccessedTime()));
        int maxInactive = session.getMaxInactiveInterval();
        Integer visits = (Integer) session.getAttribute(SESSION_KEY_VISITS);
        Integer wizardStep = (Integer) session.getAttribute(SESSION_KEY_WIZARD_STEP);
        if (wizardStep == null) wizardStep = 1;

        List<CropItem> appStoreItems = CropDataStore.getAll();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Phase 3: Data Handling & State Management | Tomcat</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
        out.println("</head>");
        out.println("<body class='bg-slate-950 text-slate-100 min-h-screen p-4 sm:p-8 font-sans'>");
        out.println("<div class='max-w-6xl mx-auto space-y-6'>");

        // Header
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 sm:p-8 shadow-2xl flex flex-col md:flex-row md:items-center justify-between gap-4'>");
        out.println("<div>");
        out.println("<div class='inline-flex items-center gap-2 bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 px-3 py-1 rounded-full text-xs font-bold mb-3'>");
        out.println("<span class='w-2 h-2 rounded-full bg-emerald-400 animate-pulse'></span> PHASE 3: DATA HANDLING & STATE MANAGEMENT");
        out.println("</div>");
        out.println("<h1 class='text-2xl sm:text-3xl font-extrabold text-white'>In-Memory Store & Session State Engine 📦</h1>");
        out.println("<p class='text-xs text-slate-400 mt-1'>Java HttpSession tracking • In-Memory collections (CopyOnWriteArrayList & ConcurrentHashMap) • Structured dynamic output view</p>");
        out.println("</div>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='pages/phase3-demo.html' class='bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs px-4 py-2.5 rounded-xl transition flex items-center gap-1.5'><i class='fa-solid fa-desktop'></i> Interactive UI Demo</a>");
        out.println("<a href='index.html' class='bg-slate-800 hover:bg-slate-700 text-slate-300 font-bold text-xs px-4 py-2.5 rounded-xl transition flex items-center gap-1.5'><i class='fa-solid fa-home'></i> Main App</a>");
        out.println("</div></div>");

        // Flash message if present
        if (message != null) {
            String bg = "bg-emerald-950/80 border-emerald-500/50 text-emerald-300";
            if ("warning".equals(messageType)) bg = "bg-amber-950/80 border-amber-500/50 text-amber-300";
            if ("error".equals(messageType)) bg = "bg-rose-950/80 border-rose-500/50 text-rose-300";
            out.println("<div class='p-4 rounded-2xl border " + bg + " text-xs flex items-center justify-between shadow-lg'>");
            out.println("<div class='flex items-center gap-2'><i class='fa-solid " + ("error".equals(messageType) ? "fa-circle-exclamation" : "fa-circle-check") + " text-base'></i> <span class='font-bold'>" + message + "</span></div>");
            out.println("<span class='text-[10px] opacity-75 font-mono'>Processed by Phase3SessionServlet</span>");
            out.println("</div>");
        }

        // Section 1: Session State Diagnostics
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-800 pb-3'>");
        out.println("<h2 class='text-base font-bold text-amber-400 flex items-center gap-2'><i class='fa-solid fa-id-badge'></i> HttpSession State Inspector & Interaction Flow</h2>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='Phase3SessionServlet?action=clear_session' class='bg-amber-500/20 hover:bg-amber-500/30 text-amber-300 text-[11px] font-bold px-3 py-1.5 rounded-lg border border-amber-500/30 transition'>Clear Session Items</a>");
        out.println("<a href='Phase3SessionServlet?action=invalidate_session' class='bg-rose-500/20 hover:bg-rose-500/30 text-rose-300 text-[11px] font-bold px-3 py-1.5 rounded-lg border border-rose-500/30 transition' onclick='return confirm(\"Terminate and renew HttpSession?\")'>Invalidate Session</a>");
        out.println("</div></div>");

        out.println("<div class='grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs'>");
        out.println("<div class='bg-slate-950/80 p-3.5 rounded-xl border border-slate-800'><span class='text-slate-400 block text-[10px]'>Session ID</span><strong class='font-mono text-emerald-400 text-[11px] break-all'>" + session.getId() + "</strong></div>");
        out.println("<div class='bg-slate-950/80 p-3.5 rounded-xl border border-slate-800'><span class='text-slate-400 block text-[10px]'>Interaction Count (Visits)</span><strong class='text-amber-300 text-base'>" + visits + " Interactions</strong></div>");
        out.println("<div class='bg-slate-950/80 p-3.5 rounded-xl border border-slate-800'><span class='text-slate-400 block text-[10px]'>Session Created At</span><strong class='text-slate-200 text-[11px] font-mono'>" + creationTime + "</strong></div>");
        out.println("<div class='bg-slate-950/80 p-3.5 rounded-xl border border-slate-800'><span class='text-slate-400 block text-[10px]'>Timeout / Last Active</span><strong class='text-slate-200 text-[11px] font-mono'>" + maxInactive + "s / " + lastAccessed + "</strong></div>");
        out.println("</div></div>");

        // Section 2: Active HttpSession Crops vs Application In-Memory Store
        out.println("<div class='grid grid-cols-1 lg:grid-cols-2 gap-6'>");

        // Left Card: Current Session Buffer
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-800 pb-3'>");
        out.println("<div>");
        out.println("<h3 class='font-bold text-white text-sm flex items-center gap-2'><i class='fa-solid fa-cart-flatbed text-sky-400'></i> User Session Buffer (In-Memory)</h3>");
        out.println("<p class='text-[11px] text-slate-400'>Scoped only to current user's session: " + sessionCrops.size() + " batch(es)</p>");
        out.println("</div>");
        if (!sessionCrops.isEmpty()) {
            out.println("<a href='Phase3SessionServlet?action=commit_session' class='bg-sky-600 hover:bg-sky-500 text-white font-bold text-xs px-3 py-1.5 rounded-xl transition'>Commit to Global Store &rarr;</a>");
        }
        out.println("</div>");

        if (sessionCrops.isEmpty()) {
            out.println("<div class='bg-slate-950/60 p-6 rounded-2xl border border-slate-800/80 text-center text-xs text-slate-500 italic'>No crops currently stored in this user's HttpSession. Use the form below or demo page to add crops!</div>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-800 text-slate-400 text-[11px]'><th class='py-2 px-2'>Batch ID</th><th class='py-2 px-2'>Crop & Category</th><th class='py-2 px-2'>Quantity</th><th class='py-2 px-2'>Value</th><th class='py-2 px-2'>Action</th></tr></thead><tbody>");
            for (CropItem item : sessionCrops) {
                out.println("<tr class='border-b border-slate-800/50 hover:bg-slate-800/30 transition'>");
                out.println("<td class='py-2 px-2 font-mono text-amber-300 text-[11px]'>" + item.getId() + "</td>");
                out.println("<td class='py-2 px-2 font-bold text-slate-200'>" + item.getCropName() + " <span class='text-[10px] text-slate-400 block font-normal'>" + item.getCategory() + "</span></td>");
                out.println("<td class='py-2 px-2 text-slate-300 font-semibold'>" + item.getQuantity() + " Qtl</td>");
                out.println("<td class='py-2 px-2 text-emerald-400 font-bold'>₹" + String.format("%,.2f", item.getTotalValue()) + "</td>");
                out.println("<td class='py-2 px-2'><a href='Phase3SessionServlet?action=remove_session&id=" + item.getId() + "' class='text-rose-400 hover:text-rose-300 text-[11px]'><i class='fa-solid fa-trash'></i></a></td>");
                out.println("</tr>");
            }
            out.println("</tbody></table></div>");
        }
        out.println("</div>");

        // Right Card: Quick Input Form (POST)
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='border-b border-slate-800 pb-3'>");
        out.println("<h3 class='font-bold text-white text-sm flex items-center gap-2'><i class='fa-solid fa-plus-circle text-emerald-400'></i> Submit Data to Session Memory (HTTP POST)</h3>");
        out.println("<p class='text-[11px] text-slate-400'>Stores submitted data into session in-memory structure</p>");
        out.println("</div>");

        out.println("<form action='Phase3SessionServlet' method='POST' class='space-y-3 text-xs'>");
        out.println("<input type='hidden' name='action' value='add_session'>");
        out.println("<div class='grid grid-cols-2 gap-3'>");
        out.println("<div><label class='block text-slate-400 text-[10px] mb-1 font-bold'>Crop Name</label><input type='text' name='cropName' value='Basmati Rice' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium focus:outline-none focus:border-emerald-500'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] mb-1 font-bold'>Category</label><select name='category' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'><option value='Grains'>Grains</option><option value='Vegetables'>Vegetables</option><option value='Fruits'>Fruits</option><option value='Spices'>Spices</option></select></div>");
        out.println("</div>");

        out.println("<div class='grid grid-cols-2 gap-3'>");
        out.println("<div><label class='block text-slate-400 text-[10px] mb-1 font-bold'>Quantity (Quintals)</label><input type='number' name='quantity' value='75' step='0.5' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium focus:outline-none focus:border-emerald-500'></div>");
        out.println("<div><label class='block text-slate-400 text-[10px] mb-1 font-bold'>Asking Price (₹ / Qtl)</label><input type='number' name='price' value='4500' step='10' required class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-emerald-400 font-bold focus:outline-none focus:border-emerald-500'></div>");
        out.println("</div>");

        out.println("<div><label class='block text-slate-400 text-[10px] mb-1 font-bold'>Target APMC Yard</label><input type='text' name='market' value='Yeshwanthpur APMC' class='w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-white font-medium'></div>");

        out.println("<button type='submit' class='w-full bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-2.5 rounded-xl transition shadow-md flex items-center justify-center gap-1.5'><i class='fa-solid fa-cloud-arrow-up'></i> Store in User Session</button>");
        out.println("</form></div>");

        out.println("</div>");

        // Section 3: Structured Presentation Table (Application In-Memory Store)
        out.println("<div class='bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4'>");
        out.println("<div class='flex flex-col sm:flex-row sm:items-center justify-between border-b border-slate-800 pb-3 gap-2'>");
        out.println("<div>");
        out.println("<h3 class='font-bold text-white text-base flex items-center gap-2'><i class='fa-solid fa-table-list text-amber-400'></i> Structured In-Memory Output View</h3>");
        out.println("<p class='text-xs text-slate-400'>Application In-Memory Store (`CopyOnWriteArrayList` & `ConcurrentHashMap`): " + appStoreItems.size() + " total records</p>");
        out.println("</div>");
        out.println("<div class='flex gap-2'>");
        out.println("<a href='Phase3SessionServlet?action=clear_store' class='bg-rose-500/20 hover:bg-rose-500/30 text-rose-300 text-xs px-3 py-1.5 rounded-xl font-bold transition border border-rose-500/30'>Clear Global Store</a>");
        out.println("<a href='Phase3SessionServlet?action=load_samples' class='bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs px-3 py-1.5 rounded-xl font-bold transition'>Load Sample Produce</a>");
        out.println("<a href='Phase3SessionServlet?format=json' target='_blank' class='bg-sky-600/20 hover:bg-sky-600/30 text-sky-300 border border-sky-500/30 text-xs px-3 py-1.5 rounded-xl font-bold transition flex items-center gap-1'><i class='fa-solid fa-code'></i> View JSON API</a>");
        out.println("</div></div>");

        if (appStoreItems.isEmpty()) {
            out.println("<div class='bg-slate-950/60 p-8 rounded-2xl border border-slate-800/80 text-center text-slate-400 text-xs italic'><i class='fa-solid fa-inbox text-2xl mb-2 text-slate-600 block'></i>No crops currently in Application In-Memory Store. Enter and submit data above, or commit from session memory!</div>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-800 text-slate-400 text-[11px] uppercase tracking-wider'>");
            out.println("<th class='py-3 px-3'>Batch ID</th>");
            out.println("<th class='py-3 px-3'>Crop Name & Variety</th>");
            out.println("<th class='py-3 px-3'>Category</th>");
            out.println("<th class='py-3 px-3 text-right'>Quantity (Qtl)</th>");
            out.println("<th class='py-3 px-3 text-right'>Rate (₹/Qtl)</th>");
            out.println("<th class='py-3 px-3 text-right'>Total Valuation</th>");
            out.println("<th class='py-3 px-3'>APMC Market</th>");
            out.println("<th class='py-3 px-3'>Store Source</th>");
            out.println("<th class='py-3 px-3 text-center'>Action</th>");
            out.println("</tr></thead><tbody>");

            double grandTotalValue = 0;
            double grandTotalQty = 0;

            for (CropItem item : appStoreItems) {
                grandTotalValue += item.getTotalValue();
                grandTotalQty += item.getQuantity();

                out.println("<tr class='border-b border-slate-800/60 hover:bg-slate-800/40 transition'>");
                out.println("<td class='py-3 px-3 font-mono text-amber-300 font-bold'>" + item.getId() + "</td>");
                out.println("<td class='py-3 px-3 font-bold text-white'>" + item.getCropName() + " <span class='text-[10px] text-slate-400 font-normal block'>" + item.getVariety() + "</span></td>");
                out.println("<td class='py-3 px-3'><span class='px-2 py-0.5 rounded-full text-[10px] font-bold bg-slate-800 text-slate-300 border border-slate-700'>" + item.getCategory() + "</span></td>");
                out.println("<td class='py-3 px-3 text-right font-semibold text-slate-200'>" + String.format("%.1f", item.getQuantity()) + "</td>");
                out.println("<td class='py-3 px-3 text-right font-mono text-slate-300'>₹" + String.format("%,.2f", item.getPrice()) + "</td>");
                out.println("<td class='py-3 px-3 text-right font-mono font-bold text-emerald-400'>₹" + String.format("%,.2f", item.getTotalValue()) + "</td>");
                out.println("<td class='py-3 px-3 text-slate-300'>" + item.getMarket() + "</td>");
                out.println("<td class='py-3 px-3'><span class='text-[10px] px-2 py-0.5 rounded-full bg-emerald-950 text-emerald-400 border border-emerald-800'>" + item.getStorageSource() + "</span></td>");
                out.println("<td class='py-3 px-3 text-center'><a href='Phase3SessionServlet?action=remove_session&id=" + item.getId() + "' class='text-rose-400 hover:text-rose-300 transition text-xs' title='Remove record'><i class='fa-solid fa-trash'></i></a></td>");
                out.println("</tr>");
            }

            // Summary footer row
            out.println("<tr class='bg-slate-950/80 font-bold text-slate-200 border-t-2 border-slate-700'>");
            out.println("<td class='py-3 px-3 text-amber-400' colspan='3'>STRUCTURED AGGREGATE SUMMARY:</td>");
            out.println("<td class='py-3 px-3 text-right text-sky-400 font-mono'>" + String.format("%.1f", grandTotalQty) + " Qtl</td>");
            out.println("<td class='py-3 px-3 text-right text-slate-400'>—</td>");
            out.println("<td class='py-3 px-3 text-right text-emerald-400 font-mono text-sm'>₹" + String.format("%,.2f", grandTotalValue) + "</td>");
            out.println("<td class='py-3 px-3 text-slate-400' colspan='3'>" + appStoreItems.size() + " active crop records in memory</td>");
            out.println("</tr>");

            out.println("</tbody></table></div>");
        }
        out.println("</div>");

        // Footer
        out.println("<div class='text-center text-xs text-slate-500 py-4'>");
        out.println("Apache Tomcat Servlet Container • In-Memory & Session State • The Farmer Marketplace");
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

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
