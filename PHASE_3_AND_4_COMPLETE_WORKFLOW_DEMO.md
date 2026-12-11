# 🌾 The Farmer Marketplace: Complete Phase 3 & Phase 4 Workflow Manual

> **Course Learning Outcome (CLO3):**
> Manage data handling, state persistence, interactive user flows, statistical data processing operations, mathematical aggregations, and complete end-to-end integration (Input → Process → Display) in enterprise Java Servlet web applications.

---

## 📑 Table of Contents
1. [Project Overview](#1-project-overview)
2. [Phase 3: Data Handling & State Management](#2-phase-3-data-handling--state-management)
   - [Phase 3 Workflow Architecture](#phase-3-workflow-architecture)
   - [Step 1: Storing & Managing Submitted Data In-Memory](#phase-3-step-1-storing--managing-submitted-data-in-memory)
   - [Step 2: Displaying Processed Data Dynamically](#phase-3-step-2-displaying-processed-data-dynamically)
   - [Step 3: Managing User Interaction Flow Using Sessions](#phase-3-step-3-managing-user-interaction-flow-using-sessions)
   - [Step 4: Formatting & Presenting Structured Output](#phase-3-step-4-formatting--presenting-structured-output)
3. [Phase 4: Data Processing & Final Integration](#3-phase-4-data-processing--final-integration)
   - [Phase 4 Pipeline Architecture](#phase-4-pipeline-architecture)
   - [Step 1: Simple Data Operations (Filter, Count, Summaries)](#phase-4-step-1-simple-data-operations-filter-count-summaries)
   - [Step 2: Mathematical Aggregations (Totals, Weighted Averages)](#phase-4-step-2-mathematical-aggregations-totals-weighted-averages)
   - [Step 3: Integrating Complete Flow (Input → Process → Display)](#phase-4-step-3-integrating-complete-flow-input--process--display)
   - [Step 4: Final Testing & Tomcat Deployment Execution](#phase-4-step-4-final-testing--tomcat-deployment-execution)
4. [File & Component Directory](#4-file--component-directory)
5. [Live Execution & Work Demo Instructions](#5-live-execution--work-demo-instructions)

---

## 1. Project Overview

**The Farmer Marketplace** is a full-stack Java Servlet and modern web application developed for MSc Data Science (Semester 1). It connects agricultural producers (farmers) directly with wholesale buyers and APMC Mandi yards across India.

- **Frontend:** Responsive HTML5, Vanilla CSS + Tailwind CSS, FontAwesome icons, asynchronous JavaScript fetch APIs.
- **Backend:** Java Servlets (Java EE / Jakarta Servlet API) deployed on **Apache Tomcat 8080**.
- **Data Layer:** Thread-safe In-Memory collections (`CopyOnWriteArrayList`, `ConcurrentHashMap`) and session state management via `HttpSession`.
- **Analytics Engine:** Java Stream-powered aggregation engine computing weighted averages, totals, and category metrics in real time.

---

## 2. Phase 3: Data Handling & State Management

### Phase 3 Workflow Architecture

```mermaid
sequenceDiagram
    autonumber
    actor Farmer as Farmer / User
    participant Browser as Web Browser (phase3-demo.html)
    participant Servlet as Phase3SessionServlet
    participant Session as HttpSession Container
    participant Store as CropDataStore (In-Memory)

    Farmer->>Browser: Enters crop batch details in Step 1
    Browser->>Servlet: HTTP POST (action="wizard_step", step=1)
    Servlet->>Session: session.setAttribute("phase3_draft_crop", item)
    Servlet->>Session: session.setAttribute("phase3_interaction_count", count++)
    Servlet-->>Browser: Preserves state; Advances to Step 2

    Farmer->>Browser: Enters pricing & APMC market in Step 2
    Browser->>Servlet: HTTP POST (action="wizard_step", step=2)
    Servlet->>Session: Updates draft produce with price & market
    Servlet-->>Browser: Preserves state; Advances to Step 3 (Review)

    Farmer->>Browser: Confirms details & Clicks 'Commit to Store'
    Browser->>Servlet: HTTP POST (action="wizard_step", step=3)
    Servlet->>Store: CropDataStore.add(draftCrop)
    Servlet->>Session: Clears draft item
    Servlet-->>Browser: Renders Dynamic HTML Table & Updated Store View
```

---

### Phase 3 Step 1: Storing & Managing Submitted Data In-Memory

#### 🔍 How it Works:
Traditional servlet examples use unsafe static `ArrayList` instances that crash under concurrent user requests. To achieve enterprise reliability, [`CropDataStore.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/model/CropDataStore.java) uses thread-safe collections:
1. **`CopyOnWriteArrayList<CropItem>`**: Safely supports concurrent reads and modifications without `ConcurrentModificationException`.
2. **`ConcurrentHashMap<String, CropItem>`**: Provides $O(1)$ fast lookups by crop batch ID (e.g. `CROP-101`, `CROP-102`).

#### 💻 Key Code Implementation:
```java
// Thread-safe in-memory collections
private static final List<CropItem> inMemoryList = new CopyOnWriteArrayList<>();
private static final Map<String, CropItem> inMemoryIndex = new ConcurrentHashMap<>();

public static void add(CropItem item) {
    if (item.getId() == null || item.getId().isEmpty()) {
        item.setId("BATCH-" + (System.currentTimeMillis() % 100000));
    }
    item.setStorageSource("Application In-Memory Store");
    remove(item.getId()); // Avoid duplicates
    inMemoryList.add(0, item);
    inMemoryIndex.put(item.getId(), item);
}
```

---

### Phase 3 Step 2: Displaying Processed Data Dynamically

#### 🔍 How it Works:
When users submit crop data or query the server, [`Phase3SessionServlet.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/Phase3SessionServlet.java) inspects the requested format:
- **`format=json`**: Returns a clean JSON representation of session ID, visit counter, session items, and in-memory store records for asynchronous client updates.
- **Standard Request (HTML)**: Dynamically generates an HTML page via `PrintWriter` complete with real-time status banners, session diagnostic cards, and responsive tables.

#### 💻 Key Code Implementation:
```java
if ("json".equalsIgnoreCase(request.getParameter("format"))) {
    response.setContentType("application/json;charset=UTF-8");
    PrintWriter out = response.getWriter();
    out.println("{");
    out.println("  \"sessionId\": \"" + session.getId() + "\",");
    out.println("  \"interactionCount\": " + interactionCount + ",");
    out.println("  \"inMemoryStoreCount\": " + CropDataStore.size());
    out.println("}");
    return;
}
```

---

### Phase 3 Step 3: Managing User Interaction Flow Using Sessions

#### 🔍 How it Works:
HTTP is a stateless protocol. Session tracking maintains user context across sequential page visits:
1. **Session Lifecycle Initialization:**
   `HttpSession session = request.getSession(true);` creates or retrieves the user's active session.
2. **Visit / Interaction Counting:**
   Tracks how many requests the user makes during their browsing session:
   ```java
   Integer count = (Integer) session.getAttribute("phase3_interaction_count");
   count = (count == null) ? 1 : count + 1;
   session.setAttribute("phase3_interaction_count", count);
   ```
3. **Session-Buffered Produce List (`phase3_user_crops`):**
   Farmers can add items to their private session memory before permanently committing them to the global marketplace store.
4. **Multi-Step 3-Stage Listing Wizard:**
   - **Step 1:** Crop Name, Category, Quantity $\rightarrow$ Saved to session.
   - **Step 2:** Asking Price, APMC Mandi, Farmer Location $\rightarrow$ Appended to session draft.
   - **Step 3:** Confirmation & Review $\rightarrow$ Committed from `HttpSession` into `CropDataStore`.

---

### Phase 3 Step 4: Formatting & Presenting Structured Output

#### 🔍 How it Works:
Data must be presented cleanly and professionally:
- Currency values are formatted with Indian Rupee symbol: `₹4,200.00 / Qtl`.
- Quantitative produce volumes specify metric units (`Quintals` / `Qtl`).
- Alternating row zebra striping, category color badges (`Grains` = Green, `Vegetables` = Amber, `Fruits` = Purple, `Spices` = Red).
- Computed total valuation columns: $\text{Valuation} = \text{Quantity} \times \text{Price}$.
- Table summary footer row showing total active batches and total cumulative value.

---

## 3. Phase 4: Data Processing & Final Integration

### Phase 4 Pipeline Architecture

```mermaid
graph LR
    subgraph 1. Form Input Stage
        A[Farmer / Buyer Input Form] -->|HTTP POST Parameters| B(Phase4AnalyticsServlet)
    end

    subgraph 2. Servlet & Engine Processing
        B --> C[Parameter Validation]
        C --> D[Update In-Memory Store]
        D --> E[DataProcessingEngine.runAnalytics]
        E --> F[Filter Produce by Category/Mandi]
        E --> G[Count Matching Batches]
        E --> H[Compute Sum Qty, Sum Val]
        E --> I[Calculate Weighted Avg Price]
    end

    subgraph 3. Presentation Output Stage
        F & G & H & I --> J[AnalyticsResult Container]
        J --> K[Live KPI Cards]
        J --> L[Category Share Matrix]
        J --> M[Filtered Produce Data Grid]
    end
```

---

### Phase 4 Step 1: Simple Data Operations (Filter, Count, Summaries)

#### 🔍 How it Works:
In [`DataProcessingEngine.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/service/DataProcessingEngine.java), Java Streams execute data operations over produce records:
1. **Filtering:**
   ```java
   List<CropItem> filtered = allItems.stream()
       .filter(c -> category.equals("ALL") || c.getCategory().equalsIgnoreCase(category))
       .filter(c -> market.equals("ALL") || c.getMarket().equalsIgnoreCase(market))
       .filter(c -> c.getPrice() >= minPrice && c.getPrice() <= maxPrice)
       .collect(Collectors.toList());
   ```
2. **Frequency Counting:**
   ```java
   Map<String, Long> categoryCounts = filtered.stream()
       .collect(Collectors.groupingBy(CropItem::getCategory, LinkedHashMap::new, Collectors.counting()));
   ```
3. **Basic Summaries (Min / Max / Extremes):**
   ```java
   Optional<CropItem> minProduce = filtered.stream().min(Comparator.comparingDouble(CropItem::getPrice));
   Optional<CropItem> maxProduce = filtered.stream().max(Comparator.comparingDouble(CropItem::getPrice));
   Optional<CropItem> maxVolume = filtered.stream().max(Comparator.comparingDouble(CropItem::getQuantity));
   ```

---

### Phase 4 Step 2: Mathematical Aggregations (Totals, Weighted Averages)

#### 🔍 How it Works:
Simple arithmetic averages ($\frac{\sum P}{N}$) misrepresent agricultural economic reality because a 100-quintal batch of wheat impacts the market significantly more than a 1-quintal sample of saffron. 

Phase 4 implements **Weighted Average Pricing**:

$$\text{Total Quantity} = \sum_{i=1}^n Q_i \quad (\text{Quintals})$$

$$\text{Gross Market Valuation} = \sum_{i=1}^n (Q_i \times P_i) \quad (₹)$$

$$\text{Weighted Average Price} = \frac{\sum_{i=1}^n (Q_i \times P_i)}{\sum_{i=1}^n Q_i} = \frac{\text{Gross Valuation}}{\text{Total Quantity}} \quad (₹ / \text{Qtl})$$

#### 💻 Key Code Implementation:
```java
double totalQty = 0.0;
double totalValuation = 0.0;

for (CropItem item : filtered) {
    totalQty += item.getQuantity();
    totalValuation += (item.getQuantity() * item.getPrice());
}

double weightedAveragePrice = (totalQty > 0) ? (totalValuation / totalQty) : 0.0;
double arithmeticMeanPrice = (filtered.size() > 0) ? (sumOfPrices / filtered.size()) : 0.0;
```

---

### Phase 4 Step 3: Integrating Complete Flow (Input → Process → Display)

#### 🔍 How it Works:
Phase 4 connects all individual subsystems into a cohesive, non-stop enterprise pipeline:
1. **Input:** Client submits harvest listing via HTTP POST (`cropName`, `category`, `quantity`, `price`, `market`).
2. **Process:**
   - [`Phase4AnalyticsServlet.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/Phase4AnalyticsServlet.java) extracts and sanitizes inputs.
   - Instantiates a new `CropItem` and persists it into [`CropDataStore`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/model/CropDataStore.java).
   - Automatically executes [`DataProcessingEngine.runAnalytics()`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/src/com/farmer/service/DataProcessingEngine.java) over the updated dataset.
3. **Display:** Instantly streams the newly calculated KPI cards, category breakdown shares, and data table to the user.

---

### Phase 4 Step 4: Final Testing & Tomcat Deployment Execution

#### 🔍 How it Works:
The application is deployed on Apache Tomcat at `C:\xampp\tomcat\webapps\ROOT`.
Execution and testing are fully automated through [`test-phases.ps1`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/test-phases.ps1) and [`run-phase3-phase4-demo.ps1`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/run-phase3-phase4-demo.ps1).

---

## 4. File & Component Directory

| File Path | Description |
|---|---|
| [`Phase 3/Phase3SessionServlet.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/Phase%203/Phase3SessionServlet.java) | Core Phase 3 Servlet: Session tracking, wizard routing, tabular HTML. |
| [`Phase 3/CropDataStore.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/Phase%203/CropDataStore.java) | Thread-safe in-memory store utilizing `CopyOnWriteArrayList` and `ConcurrentHashMap`. |
| [`Phase 3/CropItem.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/Phase%203/CropItem.java) | Produce model with economic valuation logic and JSON serialization. |
| [`pages/phase3-demo.html`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/pages/phase3-demo.html) | Phase 3 Interactive Web Demo: Session monitor, 3-step wizard, table viewer. |
| [`Phase 4/DataProcessingEngine.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/Phase%204/DataProcessingEngine.java) | Phase 4 Analytics Engine: Filtering, counting, summaries, and mathematical aggregations. |
| [`Phase 4/Phase4AnalyticsServlet.java`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/Phase%204/Phase4AnalyticsServlet.java) | Core Phase 4 Servlet: Coordinates complete Input → Process → Display pipeline. |
| [`pages/phase4-demo.html`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/pages/phase4-demo.html) | Phase 4 Interactive Analytics Dashboard: KPI cards, filters, and pipeline submit form. |
| [`run-phase3-phase4-demo.ps1`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/run-phase3-phase4-demo.ps1) | Executable live demonstration script executing every step sequentially. |
| [`run-phase3-phase4-demo.bat`](file:///d:/Msc%20Data%20Science/SEM-1/The%20Farmer%20Marketplace/run-phase3-phase4-demo.bat) | 1-Click launcher to run the complete demonstration on Windows. |

---

## 5. Live Execution & Work Demo Instructions

### 1-Click Launch:
Run the demonstration script from PowerShell:
```powershell
.\run-phase3-phase4-demo.ps1
```
Or double-click:
```cmd
.\run-phase3-phase4-demo.bat
```

### Live Browser Endpoints:
- **Phase 3 Interactive UI:** [http://localhost:8080/pages/phase3-demo.html](http://localhost:8080/pages/phase3-demo.html)
- **Phase 4 Interactive Dashboard:** [http://localhost:8080/pages/phase4-demo.html](http://localhost:8080/pages/phase4-demo.html)
- **Phase 3 Servlet Direct Feed:** [http://localhost:8080/Phase3SessionServlet](http://localhost:8080/Phase3SessionServlet)
- **Phase 4 Analytics Servlet Direct Feed:** [http://localhost:8080/Phase4AnalyticsServlet](http://localhost:8080/Phase4AnalyticsServlet)
