# Phase 4: Data Processing and Final Integration (CLO3)

## 📌 Course Learning Outcome (CLO3)
> **Competency:** Implement enterprise data processing operations (filtering, counting, summarization), mathematical aggregations (totals, weighted averages), and complete end-to-end integration (input &rarr; process &rarr; display) deployed on a live web server.

---

## 🎯 Syllabus Topics & Implementation Mapping

| Syllabus Topic | File & Code Component | Implementation Details |
|---|---|---|
| **1. Performing simple data operations (filtering, counting, basic summaries)** | `DataProcessingEngine.java`, `Phase4AnalyticsServlet.java` | **Filtering:** By category (`Vegetables`, `Grains`, etc.), APMC mandi yard, and price range.<br>**Counting:** Matching batch count, category count (`Map<String, Long>`), and mandi count.<br>**Basic Summaries:** Minimum price produce, maximum price produce, and highest inventory volume batch. |
| **2. Displaying aggregated results (e.g., totals, averages)** | `DataProcessingEngine.java`, `Phase4AnalyticsServlet.java` | Mathematical aggregations computed in real-time:<br>• **Total Volume:** $\sum \text{quantity}$ (Quintals)<br>• **Gross Valuation:** $\sum (\text{quantity} \times \text{price})$ (₹)<br>• **Weighted Average Rate:** $\frac{\sum \text{totalVal}}{\sum \text{quantity}}$ (₹/Qtl)<br>• **Arithmetic Mean:** $\frac{\sum \text{price}}{N}$<br>• Category-wise volume, value, and % economic share. |
| **3. Integrating complete flow (input &rarr; process &rarr; display)** | `Phase4AnalyticsServlet.java`, `phase4-demo.html` | Unified pipeline: Client submits form data via HTTP POST &rarr; Servlet validates and persists &rarr; Analytics engine computes operations & aggregations &rarr; Dynamic response view renders instant updated metrics. |
| **4. Final testing and execution of the application** | `test-phases.ps1`, `start-server.bat` | Verified running on Apache Tomcat 8080 with automated HTTP status code validation (200 OK), JSON schema verification, and interactive UI testing suite. |

---

## 📂 Files Included in this Phase 4 Directory

- `Phase4AnalyticsServlet.java` — Core HTTP Servlet coordinating the end-to-end pipeline: receives POST input, runs analytics engine, and streams dynamic HTML/JSON output.
- `DataProcessingEngine.java` — Enterprise data processing engine executing stream filtering, frequency counting, summary statistics, and mathematical aggregations.
- `phase4-demo.html` — Interactive analytics dashboard with live KPI metric cards, filter controls, category matrix table, and end-to-end submission form.
- `README.md` — Complete documentation, formulas, architecture, and execution guide.

---

## 🚀 How to Run & Verify

1. **Start Apache Tomcat Web Server**:
   ```powershell
   .\start-server.bat
   ```
2. **Access Live Phase 4 Interactive Dashboard**:
   - Open browser at: `http://localhost:8080/pages/phase4-demo.html`
3. **Access Raw Servlet Pipeline Output**:
   - Open browser at: `http://localhost:8080/Phase4AnalyticsServlet`
4. **Test JSON Stream Endpoint**:
   - `http://localhost:8080/Phase4AnalyticsServlet?format=json`

---

## 🧪 Interactive Testing Workflow
1. **Test Data Operations (Filtering & Counting)**:
   - Select a Category (e.g. `Vegetables`) or enter an APMC Mandi in `phase4-demo.html` and observe the live count and matched records update instantly.
2. **Test Mathematical Aggregations**:
   - Inspect the KPI cards for Total Quantity, Gross Valuation, and Weighted Average Price per Quintal.
3. **Test Complete End-to-End Flow**:
   - Fill in the **End-to-End Integrated Pipeline Submission** form with a new produce batch (e.g. Alphonso Mango, 50 Qtl @ ₹9500) and submit (HTTP POST). Watch the servlet re-calculate all totals, averages, and categories in real-time!
