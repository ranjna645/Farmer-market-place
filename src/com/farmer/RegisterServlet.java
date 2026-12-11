package com.farmer;

import com.farmer.db.DatabaseManager;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String state = request.getParameter("state");
        String district = request.getParameter("district");
        String password = request.getParameter("password");
        
        if (role == null || role.trim().isEmpty()) role = "farmer";
        if (state == null || state.trim().isEmpty()) state = "Karnataka";
        if (district == null || district.trim().isEmpty()) district = "Bengaluru Urban";
        if (password == null || password.trim().isEmpty()) password = "password123";
        
        boolean isValid = fullname != null && !fullname.trim().isEmpty() &&
                          email != null && !email.trim().isEmpty();
        
        int rowsInserted = 0;
        if (isValid) {
            rowsInserted = DatabaseManager.executeUpdate(
                    "INSERT INTO users (fullname, email, phone, password, role, state, district) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    fullname.trim(), email.trim(), phone != null ? phone.trim() : "9845000000", password, role, state, district);
        }

        String acceptsJson = request.getHeader("Accept");
        String isXhr = request.getHeader("X-Requested-With");
        
        if ((acceptsJson != null && acceptsJson.contains("application/json")) || "XMLHttpRequest".equals(isXhr)) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            if (isValid && rowsInserted > 0) {
                out.print("{\"success\": true, \"message\": \"User registered into SQL database!\", \"fullname\": \"" + fullname + "\", \"role\": \"" + role + "\", \"redirectUrl\": \"pages/login.html\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"Full name and email are required fields.\"}");
            }
            out.flush();
            return;
        }

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Registration Success | Database Connected</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen flex items-center justify-center p-6'>");
        out.println("<div class='bg-slate-800 p-8 rounded-2xl border border-slate-700 shadow-2xl max-w-lg w-full text-center'>");
        
        if (isValid && rowsInserted > 0) {
            out.println("<div class='w-16 h-16 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center text-3xl mx-auto mb-4'>🎉</div>");
            out.println("<h2 class='text-2xl font-bold text-emerald-400 mb-2'>User Registered in Database!</h2>");
            out.println("<p class='text-slate-300 text-sm mb-4'>Welcome, <span class='font-bold text-amber-300'>" + fullname + "</span>! Your profile has been persisted to the database.</p>");
            out.println("<div class='bg-slate-900/80 p-4 rounded-xl text-left text-xs text-slate-400 space-y-1 mb-6 border border-slate-700'>");
            out.println("<p><strong>SQL Action:</strong> INSERT INTO users VALUES (...)</p>");
            out.println("<p><strong>Email:</strong> " + email + "</p>");
            out.println("<p><strong>Location:</strong> " + district + ", " + state + "</p>");
            out.println("<p><strong>Rows Affected:</strong> " + rowsInserted + " row inserted</p>");
            out.println("</div>");
            out.println("<a href='DatabaseServlet?table=users' class='inline-block bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold py-2.5 px-4 rounded-xl transition text-xs mr-2'>View Database Table</a>");
            out.println("<a href='pages/login.html' class='inline-block bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-2.5 px-5 rounded-xl transition text-xs'>Proceed to Login &rarr;</a>");
        } else {
            out.println("<h2 class='text-2xl font-bold text-rose-400 mb-2'>Registration Failed</h2>");
            out.println("<p class='text-slate-300 text-sm mb-6'>Required fields were missing or duplicate record exists.</p>");
            out.println("<a href='pages/register.html' class='inline-block bg-slate-700 hover:bg-slate-600 text-white font-bold py-3 px-6 rounded-xl transition'>&larr; Back to Form</a>");
        }
        
        out.println("</div></body></html>");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<html><body><h3>RegisterServlet with Database connection. Submit via HTTP POST.</h3></body></html>");
    }
}
