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

public class DatasetServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String datasetType = request.getParameter("type");
        if (datasetType == null || datasetType.trim().isEmpty()) {
            datasetType = "crops";
        }

        List<Map<String, String>> data;
        if ("prices".equalsIgnoreCase(datasetType)) {
            data = DatabaseManager.executeQuery("SELECT * FROM market_prices ORDER BY modal_price DESC");
        } else if ("users".equalsIgnoreCase(datasetType)) {
            data = DatabaseManager.executeQuery("SELECT id, fullname, email, phone, role, state, district, created_at FROM users ORDER BY id DESC");
        } else if ("transactions".equalsIgnoreCase(datasetType)) {
            data = DatabaseManager.executeQuery("SELECT * FROM transactions ORDER BY id DESC");
        } else {
            data = DatabaseManager.executeQuery("SELECT * FROM crops ORDER BY id DESC");
        }

        PrintWriter out = response.getWriter();
        out.print(toJson(data));
        out.flush();
    }

    private String toJson(List<Map<String, String>> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, String> map = list.get(i);
            sb.append("{");
            int count = 0;
            for (Map.Entry<String, String> entry : map.entrySet()) {
                sb.append("\"").append(entry.getKey()).append("\":\"")
                  .append(escapeJson(entry.getValue())).append("\"");
                count++;
                if (count < map.size()) sb.append(",");
            }
            sb.append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
