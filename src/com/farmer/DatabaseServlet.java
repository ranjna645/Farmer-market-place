package com.farmer;

import com.farmer.db.DatabaseManager;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class DatabaseServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String selectedTable = request.getParameter("table");
        if (selectedTable == null || selectedTable.trim().isEmpty()) {
            selectedTable = "crops";
        }

        List<Map<String, String>> users = DatabaseManager.executeQuery("SELECT id, fullname, email, phone, role, state, created_at FROM users ORDER BY id DESC");
        List<Map<String, String>> crops = DatabaseManager.executeQuery("SELECT id, batch_id, crop_name, category, quantity, price, total_value, market, status, created_at FROM crops ORDER BY id DESC");
        List<Map<String, String>> prices = DatabaseManager.executeQuery("SELECT id, crop_name, category, market_name, min_price, max_price, modal_price FROM market_prices ORDER BY id ASC");
        List<Map<String, String>> txs = DatabaseManager.executeQuery("SELECT id, tx_ref, crop_name, buyer_email, farmer_email, amount, status FROM transactions ORDER BY id DESC");

        String dbPath = DatabaseManager.getDbPath();

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Real Database Inspector | Farmer Marketplace</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen p-6 sm:p-10'>");
        out.println("<div class='max-w-6xl mx-auto space-y-8'>");
        
        // Header Banner
        out.println("<div class='bg-slate-800 p-8 rounded-3xl border border-slate-700 shadow-2xl flex flex-col md:flex-row items-start md:items-center justify-between gap-4'>");
        out.println("<div>");
        out.println("<div class='inline-flex items-center gap-2 bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 px-3 py-1 rounded-full text-xs font-bold mb-2'>");
        out.println("<span class='w-2 h-2 rounded-full bg-emerald-400 animate-pulse'></span> REAL DATABASE CONNECTED");
        out.println("</div>");
        out.println("<h1 class='text-3xl font-extrabold text-amber-400'>JDBC Database Inspector & Live Backend</h1>");
        out.println("<p class='text-slate-400 text-xs mt-1'>SQLite/MySQL Persistent Database Engine connected to Java Servlets</p>");
        out.println("</div>");
        out.println("<a href='index.html' class='bg-slate-700 hover:bg-slate-600 text-white text-xs font-bold px-5 py-3 rounded-xl transition'>&larr; Main App</a>");
        out.println("</div>");

        // DB Metrics Grid
        out.println("<div class='grid grid-cols-1 md:grid-cols-4 gap-4 text-xs'>");
        out.println("<div class='bg-slate-800 p-5 rounded-2xl border border-slate-700'>");
        out.println("<span class='text-slate-400 block mb-1'>Database File Location</span>");
        out.println("<strong class='text-amber-300 font-mono text-[11px] break-all'>" + dbPath + "</strong>");
        out.println("</div>");
        out.println("<div class='bg-slate-800 p-5 rounded-2xl border border-slate-700'>");
        out.println("<span class='text-slate-400 block mb-1'>Registered Users</span>");
        out.println("<strong class='text-emerald-400 text-xl font-extrabold'>" + users.size() + " Records</strong>");
        out.println("</div>");
        out.println("<div class='bg-slate-800 p-5 rounded-2xl border border-slate-700'>");
        out.println("<span class='text-slate-400 block mb-1'>Crop Harvest Listings</span>");
        out.println("<strong class='text-sky-400 text-xl font-extrabold'>" + crops.size() + " Records</strong>");
        out.println("</div>");
        out.println("<div class='bg-slate-800 p-5 rounded-2xl border border-slate-700'>");
        out.println("<span class='text-slate-400 block mb-1'>APMC Market Rates</span>");
        out.println("<strong class='text-purple-400 text-xl font-extrabold'>" + prices.size() + " Mandis</strong>");
        out.println("</div>");
        out.println("</div>");

        // Table Selection Tabs
        out.println("<div class='flex gap-2 border-b border-slate-700 pb-3'>");
        out.println("<a href='DatabaseServlet?table=crops' class='px-4 py-2 text-xs font-bold rounded-xl transition " + ("crops".equals(selectedTable) ? "bg-emerald-600 text-white" : "bg-slate-800 text-slate-400 hover:text-white") + "'>🌾 Crops Table (" + crops.size() + ")</a>");
        out.println("<a href='DatabaseServlet?table=users' class='px-4 py-2 text-xs font-bold rounded-xl transition " + ("users".equals(selectedTable) ? "bg-emerald-600 text-white" : "bg-slate-800 text-slate-400 hover:text-white") + "'>👤 Users Table (" + users.size() + ")</a>");
        out.println("<a href='DatabaseServlet?table=prices' class='px-4 py-2 text-xs font-bold rounded-xl transition " + ("prices".equals(selectedTable) ? "bg-emerald-600 text-white" : "bg-slate-800 text-slate-400 hover:text-white") + "'>📊 APMC Market Prices (" + prices.size() + ")</a>");
        out.println("<a href='DatabaseServlet?table=transactions' class='px-4 py-2 text-xs font-bold rounded-xl transition " + ("transactions".equals(selectedTable) ? "bg-emerald-600 text-white" : "bg-slate-800 text-slate-400 hover:text-white") + "'>💳 Transactions (" + txs.size() + ")</a>");
        out.println("</div>");

        // Table Content
        out.println("<div class='bg-slate-800 rounded-3xl border border-slate-700 overflow-hidden shadow-2xl p-6'>");
        
        List<Map<String, String>> targetList = crops;
        if ("users".equals(selectedTable)) targetList = users;
        else if ("prices".equals(selectedTable)) targetList = prices;
        else if ("transactions".equals(selectedTable)) targetList = txs;

        if (targetList.isEmpty()) {
            out.println("<p class='text-slate-400 text-xs italic py-4 text-center'>No records found in database for " + selectedTable + ".</p>");
        } else {
            out.println("<div class='overflow-x-auto'><table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-700 text-amber-400 uppercase tracking-wider'>");
            
            Map<String, String> firstRow = targetList.get(0);
            for (String key : firstRow.keySet()) {
                out.println("<th class='py-3 px-3 font-extrabold'>" + key + "</th>");
            }
            out.println("</tr></thead><tbody>");

            for (Map<String, String> row : targetList) {
                out.println("<tr class='border-b border-slate-700/60 hover:bg-slate-750 transition'>");
                for (String val : row.values()) {
                    out.println("<td class='py-3 px-3 text-slate-300 font-mono text-[11px]'>" + val + "</td>");
                }
                out.println("</tr>");
            }
            out.println("</tbody></table></div>");
        }

        out.println("</div>");

        out.println("<div class='text-center text-xs text-slate-500 pt-4 border-t border-slate-800'>");
        out.println("Real Database Engine: JDBC SQLite/MySQL Driver • Processed by com.farmer.DatabaseServlet");
        out.println("</div></div></body></html>");
    }
}
