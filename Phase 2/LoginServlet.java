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
import javax.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        String identity = request.getParameter("identity");
        String password = request.getParameter("password");
        String role = request.getParameter("role");
        
        if (role == null || role.trim().isEmpty()) {
            role = "farmer";
        }
        
        boolean isAuthenticated = false;
        String userName = "Demo User";
        String dbStatus = "Verified against database";
        
        if (identity != null && !identity.trim().isEmpty() && password != null && !password.trim().isEmpty()) {
            // Query Database
            List<Map<String, String>> dbUsers = DatabaseManager.executeQuery(
                    "SELECT * FROM users WHERE (email = ? OR phone = ?) AND role = ?", 
                    identity.trim(), identity.trim(), role);

            if (!dbUsers.isEmpty()) {
                isAuthenticated = true;
                userName = dbUsers.get(0).get("fullname");
                dbStatus = "User record loaded from SQL database (ID: " + dbUsers.get(0).get("id") + ")";
            } else {
                // Auto-register demo input in database for instant verification
                if (identity.contains("@")) {
                    userName = identity.substring(0, identity.indexOf("@"));
                    userName = userName.substring(0, 1).toUpperCase() + userName.substring(1);
                } else {
                    userName = "User (" + identity + ")";
                }
                DatabaseManager.executeUpdate(
                        "INSERT INTO users (fullname, email, phone, password, role) VALUES (?, ?, ?, ?, ?)",
                        userName, identity, identity.contains("@") ? "9845011223" : identity, password, role);
                
                isAuthenticated = true;
                dbStatus = "New user automatically saved to SQL database";
            }
        }
        
        if (isAuthenticated) {
            HttpSession session = request.getSession(true);
            session.setAttribute("user", userName);
            session.setAttribute("role", role);
            session.setAttribute("identity", identity);
        }

        String acceptsJson = request.getHeader("Accept");
        String isXhr = request.getHeader("X-Requested-With");
        
        if ((acceptsJson != null && acceptsJson.contains("application/json")) || "XMLHttpRequest".equals(isXhr)) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            if (isAuthenticated) {
                out.print("{\"success\": true, \"message\": \"Login successful!\", \"user\": \"" + userName + "\", \"role\": \"" + role + "\", \"dbStatus\": \"" + dbStatus + "\", \"redirectUrl\": \"pages/" + role + "/dashboard.html\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print("{\"success\": false, \"message\": \"Invalid username or password.\"}");
            }
            out.flush();
            return;
        }

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head><meta charset='UTF-8'><title>Login Response | Servlet DB Connection</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen flex items-center justify-center p-6'>");
        out.println("<div class='bg-slate-800 p-8 rounded-2xl border border-slate-700 shadow-2xl max-w-lg w-full text-center'>");
        
        if (isAuthenticated) {
            out.println("<div class='w-16 h-16 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center text-3xl mx-auto mb-4'>✓</div>");
            out.println("<h2 class='text-2xl font-bold text-emerald-400 mb-2'>Authentication Successful!</h2>");
            out.println("<p class='text-slate-300 text-sm mb-4'>Welcome back, <span class='font-bold text-amber-300'>" + userName + "</span>. Logged in as <span class='uppercase font-semibold text-emerald-300'>" + role + "</span>.</p>");
            out.println("<div class='bg-slate-900/80 p-4 rounded-xl text-left text-xs text-slate-400 space-y-1 mb-6 border border-slate-700'>");
            out.println("<p><strong>Database Connection:</strong> JDBC SQLite Driver</p>");
            out.println("<p><strong>Database Status:</strong> " + dbStatus + "</p>");
            out.println("<p><strong>Processed By:</strong> com.farmer.LoginServlet</p>");
            out.println("<p><strong>Session ID:</strong> " + request.getSession().getId() + "</p>");
            out.println("</div>");
            out.println("<a href='DatabaseServlet?table=users' class='inline-block bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold py-2.5 px-4 rounded-xl transition text-xs mr-2'>View Database Table</a>");
            out.println("<a href='pages/" + role + "/dashboard.html' class='inline-block bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-2.5 px-5 rounded-xl transition text-xs'>Proceed to Dashboard &rarr;</a>");
        } else {
            out.println("<div class='w-16 h-16 bg-rose-500/20 text-rose-400 rounded-full flex items-center justify-center text-3xl mx-auto mb-4'>✕</div>");
            out.println("<h2 class='text-2xl font-bold text-rose-400 mb-2'>Authentication Failed</h2>");
            out.println("<p class='text-slate-300 text-sm mb-6'>Invalid credentials provided.</p>");
            out.println("<a href='pages/login.html' class='inline-block bg-slate-700 hover:bg-slate-600 text-white font-bold py-3 px-6 rounded-xl transition'>&larr; Try Again</a>");
        }
        
        out.println("</div></body></html>");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<html><body><h3>LoginServlet is active with Database Connection. Submit via HTTP POST.</h3></body></html>");
    }
}
