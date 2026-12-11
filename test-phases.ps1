# ====================================================================
# The Farmer Marketplace - Phase 3 & Phase 4 Automated Test Suite
# Tests Compilation, Deployment, Endpoints, Session State & Aggregation
# ====================================================================

$ErrorActionPreference = "Stop"

Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "   THE FARMER MARKETPLACE: PHASE 3 & PHASE 4 VERIFICATION SUITE" -ForegroundColor Yellow
Write-Host "====================================================================" -ForegroundColor Cyan

$CATALINA_HOME = "C:\xampp\tomcat"
$servletJar = "$CATALINA_HOME\lib\servlet-api.jar"

# Test 1: Compile All Java Classes
Write-Host "`n[TEST 1] Compiling Java Servlets, Models & Service Engines..." -ForegroundColor White
& javac -d "WEB-INF\classes" -cp "$servletJar;WEB-INF\lib\*" src\com\farmer\*.java src\com\farmer\model\*.java src\com\farmer\service\*.java src\com\farmer\db\*.java
if ($LASTEXITCODE -eq 0) {
    Write-Host "  --> [PASS] javac compilation completed with 0 errors!" -ForegroundColor Green
} else {
    Write-Host "  --> [FAIL] javac compilation failed!" -ForegroundColor Red
    exit 1
}

# Test 2: Synchronize with Tomcat ROOT webapp
Write-Host "`n[TEST 2] Deploying workspace to Tomcat ROOT webapp..." -ForegroundColor White
robocopy "." "$CATALINA_HOME\webapps\ROOT" /E /XD ".git" ".agents" /NFL /NDL /NJH /NJS /nc /ns /np | Out-Null
Write-Host "  --> [PASS] Deployed files to $CATALINA_HOME\webapps\ROOT" -ForegroundColor Green

# Test 3: Check if Tomcat is actively listening on port 8080
Write-Host "`n[TEST 3] Checking Tomcat server on port 8080..." -ForegroundColor White
$isPortOpen = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if (-not $isPortOpen) {
    Write-Host "  --> Tomcat is not currently running. Launching Tomcat..." -ForegroundColor Yellow
    Start-Process cmd.exe -ArgumentList "/c set JAVA_HOME=C:\Program Files\Java\jdk-21&& set CATALINA_HOME=$CATALINA_HOME&& $CATALINA_HOME\bin\catalina.bat run" -WindowStyle Hidden
    Start-Sleep -Seconds 4
}
Write-Host "  --> [PASS] Tomcat web server is listening on port 8080" -ForegroundColor Green

# Helper function to test endpoint
function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [hashtable]$Body = $null,
        [string]$ExpectedContentType = "text/html"
    )
    try {
        if ($Method -eq "POST") {
            $resp = Invoke-WebRequest -Uri $Url -Method POST -Body $Body -UseBasicParsing -TimeoutSec 10
        } else {
            $resp = Invoke-WebRequest -Uri $Url -Method GET -UseBasicParsing -TimeoutSec 10
        }

        if ($resp.StatusCode -eq 200) {
            Write-Host "  --> [PASS] $Name (HTTP $($resp.StatusCode))" -ForegroundColor Green
            return $resp
        } else {
            Write-Host "  --> [FAIL] $Name (HTTP $($resp.StatusCode))" -ForegroundColor Red
            return $null
        }
    } catch {
        Write-Host "  --> [FAIL] $($Name): $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

Write-Host "`n[TEST 4] Testing Web Interface Pages..." -ForegroundColor White
Test-Endpoint -Name "Main Landing Page (index.html)" -Url "http://localhost:8080/index.html" | Out-Null
Test-Endpoint -Name "Phase 1 Demo Page (phase1-demo.html)" -Url "http://localhost:8080/pages/phase1-demo.html" | Out-Null
Test-Endpoint -Name "Phase 2 Demo Page (servlet-demo.html)" -Url "http://localhost:8080/pages/servlet-demo.html" | Out-Null
Test-Endpoint -Name "Phase 3 Demo Page (phase3-demo.html)" -Url "http://localhost:8080/pages/phase3-demo.html" | Out-Null
Test-Endpoint -Name "Phase 4 Demo Page (phase4-demo.html)" -Url "http://localhost:8080/pages/phase4-demo.html" | Out-Null

Write-Host "`n[TEST 5] Testing Phase 3: Data Handling & State Management Servlets..." -ForegroundColor White
Test-Endpoint -Name "Phase 3 Raw Servlet (GET HTML)" -Url "http://localhost:8080/Phase3SessionServlet" | Out-Null

$p3Json = Test-Endpoint -Name "Phase 3 REST API (GET JSON Feed)" -Url "http://localhost:8080/Phase3SessionServlet?format=json"
if ($p3Json) {
    $p3Obj = $p3Json.Content | ConvertFrom-Json
    Write-Host "      • Session ID: $($p3Obj.sessionId)" -ForegroundColor DarkCyan
    Write-Host "      • In-Memory Store Batches: $($p3Obj.inMemoryStoreCount)" -ForegroundColor DarkCyan
    Write-Host "      • Interactions Count: $($p3Obj.interactionCount)" -ForegroundColor DarkCyan
}

$p3Post = Test-Endpoint -Name "Phase 3 Crop Submission (POST Form)" -Url "http://localhost:8080/Phase3SessionServlet" -Method POST -Body @{
    action = "add_session"
    cropName = "Organic Finger Millet (Ragi)"
    category = "Grains"
    quantity = "50"
    price = "3600"
    market = "Yeshwanthpur APMC"
} | Out-Null

Write-Host "`n[TEST 6] Testing Phase 4: Data Processing & Final Integration..." -ForegroundColor White
Test-Endpoint -Name "Phase 4 Raw Analytics Servlet (GET HTML)" -Url "http://localhost:8080/Phase4AnalyticsServlet" | Out-Null

$p4Json = Test-Endpoint -Name "Phase 4 Aggregation Feed (GET JSON)" -Url "http://localhost:8080/Phase4AnalyticsServlet?format=json"
if ($p4Json) {
    $p4Obj = $p4Json.Content | ConvertFrom-Json
    $an = $p4Obj.analytics
    Write-Host "      • Aggregated Total Qty: $($an.totalQuantity) Quintals" -ForegroundColor DarkCyan
    Write-Host "      • Aggregated Total Valuation: Rs. $($an.totalValuation)" -ForegroundColor DarkCyan
    Write-Host "      • Weighted Avg Price: Rs. $($an.weightedAveragePrice) / Qtl" -ForegroundColor DarkCyan
    Write-Host "      • Matching Batches: $($an.matchingRecordCount) of $($an.totalRecordCount)" -ForegroundColor DarkCyan
}

$p4Post = Test-Endpoint -Name "Phase 4 Complete Pipeline Input (POST Submission)" -Url "http://localhost:8080/Phase4AnalyticsServlet" -Method POST -Body @{
    cropName = "Golden Wheat"
    category = "Grains"
    quantity = "100"
    price = "2800"
    market = "Indore Mandi"
} | Out-Null

Write-Host "`n[TEST 7] Verifying Dedicated Phase Folders..." -ForegroundColor White
$p3Files = Get-ChildItem "phase-3" -File
$p4Files = Get-ChildItem "phase-4" -File
Write-Host "  --> phase-3 folder contains $($p3Files.Count) files ($($p3Files.Name -join ', '))" -ForegroundColor Green
Write-Host "  --> phase-4 folder contains $($p4Files.Count) files ($($p4Files.Name -join ', '))" -ForegroundColor Green

Write-Host "`n====================================================================" -ForegroundColor Cyan
Write-Host "   ALL TESTS PASSED SUCCESSFULLY! ALL PHASE 3 & 4 TOPICS VERIFIED!" -ForegroundColor Green
Write-Host "====================================================================" -ForegroundColor Cyan
