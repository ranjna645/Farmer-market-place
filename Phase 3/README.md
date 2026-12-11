# Phase 3: Data Handling and State Management (CLO3)

## 📌 Course Learning Outcome (CLO3)
> **Competency:** Manage data handling, state lifecycle, and interactive user flows in enterprise web applications using Java Servlets, `HttpSession`, in-memory thread-safe structures, and structured tabular presentation.

---

## 🎯 Syllabus Topics & Implementation Mapping

| Syllabus Topic | File & Code Component | Implementation Details |
|---|---|---|
| **1. Storing and managing submitted data (in-memory or simple structure)** | `CropDataStore.java`, `CropItem.java` | Implemented using thread-safe collections: `CopyOnWriteArrayList<CropItem>` and `ConcurrentHashMap<String, CropItem>` to store, retrieve, index, and manage crop inventory batches in-memory. |
| **2. Displaying processed data dynamically to users** | `Phase3SessionServlet.java` | Real-time dynamic HTML and JSON response generation on every request with dynamic batch IDs, calculated revenue valuations, and visual status alerts. |
| **3. Managing user interaction flow using sessions (basic usage)** | `Phase3SessionServlet.java`, `HttpSession` | Full session lifecycle management: `session.getId()`, visit count tracking (`session.getAttribute("interactionCount")`), session-buffered crops (`phase3_user_crops`), and a 3-step listing wizard. |
| **4. Formatting and presenting data in structured form (tables/output view)** | `Phase3SessionServlet.java`, `phase3-demo.html` | Clean, responsive HTML tables formatted with Indian Rupee (`₹XX,XXX.00`), quintal units, alternating row striping, status badges, and aggregate summary footer rows. |

---

## 📂 Files Included in this Phase 3 Directory

- `Phase3SessionServlet.java` — Core HTTP Servlet handling GET/POST requests, session state, wizard workflow, and dynamic tabular rendering.
- `CropDataStore.java` — Thread-safe In-Memory Data Store utilizing `CopyOnWriteArrayList` and `ConcurrentHashMap`.
- `CropItem.java` — Java Serializable Model representing crop produce batches with valuation math and JSON serialization.
- `phase3-demo.html` — Interactive web interface with live session monitor, 3-step session wizard, and structured output view.

---

## 🚀 How to Run & Verify

1. **Start Apache Tomcat Web Server**:
   ```powershell
   .\start-server.bat
   ```
2. **Access Live Phase 3 Interactive UI**:
   - Open browser at: `http://localhost:8080/pages/phase3-demo.html`
3. **Access Raw Servlet Output**:
   - Open browser at: `http://localhost:8080/Phase3SessionServlet`
4. **Test JSON API Feed**:
   - `http://localhost:8080/Phase3SessionServlet?format=json`

---

## 🧪 Test Actions in Demo UI
1. **Test Session Storage**: Fill in crop details in the submission form and click **Add to Session Memory** (HTTP POST).
2. **Test Session Wizard**: Walk through Step 1 &rarr; Step 2 &rarr; Step 3 to experience session state preservation across multiple HTTP requests.
3. **Test Commit to Global Store**: Click **Commit All to Store** to transfer session items into the application's shared in-memory store.
4. **Test Session Invalidation**: Click **Invalidate Session** to observe container session destruction and generation of a fresh Session ID.
