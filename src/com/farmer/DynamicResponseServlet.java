package com.farmer;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class DynamicResponseServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response, "GET");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processRequest(request, response, "POST");
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response, String method) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Dynamic Response Engine | Servlet Output</title>");
        out.println("<script src='https://cdn.tailwindcss.com'></script></head>");
        out.println("<body class='bg-slate-900 text-white min-h-screen p-8'>");
        out.println("<div class='max-w-3xl mx-auto bg-slate-800 p-8 rounded-3xl border border-slate-700 shadow-2xl'>");
        out.println("<div class='flex items-center gap-3 mb-6'>");
        out.println("<div class='w-12 h-12 bg-emerald-500/20 text-emerald-400 rounded-2xl flex items-center justify-center text-2xl font-bold'>⚡</div>");
        out.println("<div><h1 class='text-2xl font-bold text-emerald-400'>Client-Server Dynamic Data Engine</h1>");
        out.println("<p class='text-slate-400 text-xs'>Apache Tomcat Servlet Processing & Dynamic Page Generation</p></div>");
        out.println("</div>");

        out.println("<div class='bg-slate-900 p-6 rounded-2xl border border-slate-700 mb-6 space-y-3'>");
        out.println("<h3 class='text-sm font-bold text-amber-300 uppercase tracking-wide'>Request Diagnostic Details</h3>");
        out.println("<div class='grid grid-cols-2 gap-3 text-xs text-slate-300'>");
        out.println("<div><span class='text-slate-400'>HTTP Method:</span> <strong class='text-emerald-400 font-mono'>" + method + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Protocol:</span> <strong class='text-sky-400 font-mono'>" + request.getProtocol() + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Server Name:</span> <strong class='text-slate-200'>" + request.getServerName() + ":" + request.getServerPort() + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Client IP:</span> <strong class='text-slate-200'>" + request.getRemoteAddr() + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Request URI:</span> <strong class='text-amber-300 font-mono'>" + request.getRequestURI() + "</strong></div>");
        out.println("<div><span class='text-slate-400'>Session ID:</span> <strong class='text-slate-300 font-mono text-[10px]'>" + request.getSession().getId() + "</strong></div>");
        out.println("</div></div>");

        out.println("<div class='bg-slate-900 p-6 rounded-2xl border border-slate-700 mb-6'>");
        out.println("<h3 class='text-sm font-bold text-emerald-300 uppercase tracking-wide mb-3'>Submitted Form / URL Parameters</h3>");
        
        Enumeration<String> paramNames = request.getParameterNames();
        if (!paramNames.hasMoreElements()) {
            out.println("<p class='text-xs text-slate-500 italic'>No parameters submitted in this request.</p>");
        } else {
            out.println("<table class='w-full text-left text-xs border-collapse'>");
            out.println("<thead><tr class='border-b border-slate-700 text-slate-400'><th class='py-2'>Parameter Name</th><th class='py-2'>Submitted Value</th></tr></thead><tbody>");
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String[] paramValues = request.getParameterValues(paramName);
                out.println("<tr class='border-b border-slate-800/60'><td class='py-2 font-mono text-amber-300'>" + paramName + "</td>");
                out.println("<td class='py-2 font-semibold text-slate-200'>" + String.join(", ", paramValues) + "</td></tr>");
            }
            out.println("</tbody></table>");
        }
        out.println("</div>");

        out.println("<div class='text-center pt-2'>");
        out.println("<a href='index.html' class='inline-block bg-emerald-600 hover:bg-emerald-500 text-white font-bold py-3 px-6 rounded-xl transition text-xs'>Return to Main Application &rarr;</a>");
        out.println("</div>");

        out.println("</div></body></html>");
    }
}
