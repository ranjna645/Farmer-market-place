# Phase 2: Client-Server Data Flow & Servlets

## Overview
Phase 2 implements client-server data flow using HTTP GET and POST methods, processed by compiled Java Servlets running on Apache Tomcat.

## Core Concepts & Implementation
1. **HTTP Form Data Submission (GET / POST):**
   - Interactive Request Dispatcher allowing users to toggle between `HTTP POST` and `HTTP GET`.
2. **Java Servlet Request Processing:**
   - `AddCropServlet`: Extracts submitted parameters, calculates batch valuation, and stores data.
   - `SearchPricesServlet`: Queries APMC market prices with multi-parameter filtering.
   - `DynamicResponseServlet`: Diagnostic engine reflecting request details, HTTP method, and client headers.
   - `LoginServlet`: Handles credentials verification and user role sessions.
3. **Dynamic Response Generation:**
   - Servlets generate dynamic server-rendered HTML pages and REST API JSON streams.
4. **Apache Tomcat Web Server Deployment:**
   - Deployed on port 8080 under `C:\xampp\tomcat\webapps\ROOT`.

## Files
- `servlet-demo.html`: Interactive client-server request studio with live response viewport.
- `AddCropServlet.java`: Crop harvest data ingestion servlet (GET & POST).
- `SearchPricesServlet.java`: Mandi price search servlet (GET & POST).
- `DynamicResponseServlet.java`: Diagnostic and dynamic response generator.
- `LoginServlet.java`: User authentication servlet.

