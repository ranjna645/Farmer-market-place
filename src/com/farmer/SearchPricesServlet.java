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

public class SearchPricesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        String query = request.getParameter("query");
        String category = request.getParameter("category");
        String market = request.getParameter("market");
        
        if (query == null) query = "";
        if (category == null || category.equalsIgnoreCase("All")) category = "";
        if (market == null || market.equalsIgnoreCase("All Mandis")) market = "";

        // Query Database
        String sql = "SELECT * FROM market_prices WHERE crop_name LIKE ? AND category LIKE ? AND market_name LIKE ? ORDER BY modal_price DESC";
        List<Map<String, String>> dbResults = DatabaseManager.executeQuery(sql, "%" + query + "%", "%" + category + "%", "%" + market + "%");

        String acceptsJson = request.getHeader("Accept");
        String isXhr = request.getHeader("X-Requested-With");
        
        if ((acceptsJson != null && acceptsJson.contains("application/json")) || "XMLHttpRequest".equals(isXhr)) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("{\"success\": true, \"query\": \"" + query + "\", \"resultsCount\": " + dbResults.size() + "}");
            out.flush();
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Market Price Search | SQL Database Results</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen p-8'>");
        out.println("<div class='max-w-4xl mx-auto bg-slate-800 p-8 rounded-2xl border border-slate-700 shadow-2xl'>");
        out.println("<div class='flex items-center justify-between border-b border-slate-700 pb-4 mb-6'>");
        out.println("<div><h1 class='text-2xl font-bold text-amber-400'>Dynamic APMC Market Rates (Database Query)</h1>");
        out.println("<p class='text-slate-400 text-xs mt-1'>Queried live from SQL table 'market_prices' via SearchPricesServlet</p></div>");
        out.println("<a href='pages/prices.html' class='bg-slate-700 hover:bg-slate-600 text-xs px-4 py-2 rounded-lg transition'>&larr; Back to Prices</a>");
        out.println("</div>");

        out.println("<div class='grid grid-cols-3 gap-4 mb-6 text-xs bg-slate-900 p-4 rounded-xl border border-slate-700'>");
        out.println("<div><span class='text-slate-400'>Query Filter:</span> <strong class='text-amber-300 block'>" + (query.isEmpty() ? "(All Crops)" : query) + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Category:</span> <strong class='text-emerald-300 block'>" + (category.isEmpty() ? "All" : category) + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Database Records Found:</span> <strong class='text-sky-300 block'>" + dbResults.size() + " Mandi Records</strong></div>");
        out.println("</div>");

        out.println("<div class='space-y-3'>");
        out.println("<h3 class='text-sm font-bold text-slate-300 uppercase tracking-wider mb-2'>Live SQL Query Results (`SELECT * FROM market_prices...`)</h3>");
        
        if (dbResults.isEmpty()) {
            out.println("<div class='bg-slate-900/60 p-6 rounded-xl border border-slate-700 text-center text-slate-400 text-xs italic'>No database records matched your search criteria.</div>");
        } else {
            for (Map<String, String> row : dbResults) {
                out.println("<div class='bg-slate-900/60 p-4 rounded-xl border border-slate-700/80 flex justify-between items-center'>");
                out.println("<div><h4 class='font-bold text-emerald-400 text-base'>" + row.get("crop_name") + "</h4>");
                out.println("<span class='text-slate-400 text-xs'>" + row.get("market_name") + " (" + row.get("state") + ")</span></div>");
                out.println("<div class='text-right'><div class='text-amber-400 font-extrabold text-lg'>₹" + row.get("modal_price") + " / Qtl</div>");
                out.println("<span class='text-[10px] text-emerald-400 bg-emerald-950 px-2 py-0.5 rounded-full border border-emerald-800'>SQL DATABASE RECORD</span></div>");
                out.println("</div>");
            }
        }
        out.println("</div>");

        out.println("<div class='mt-6 pt-4 border-t border-slate-700 flex justify-between items-center text-xs text-slate-400'>");
        out.println("<span>Database Query Execution Time: " + new java.util.Date() + "</span>");
        out.println("<a href='DatabaseServlet?table=prices' class='text-amber-400 font-bold hover:underline'>Inspect Market Prices SQL Table &rarr;</a>");
        out.println("</div></div></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}
