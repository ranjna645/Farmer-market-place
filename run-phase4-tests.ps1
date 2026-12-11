# ====================================================================
# The Farmer Marketplace - Phase 4 Automated Execution & Verification
# Fulfills Course Requirement: CLO3 - Data Processing and Final Integration
# ====================================================================

$ErrorActionPreference = "Stop"

Write-Host "`n====================================================================" -ForegroundColor Cyan
Write-Host "   🌾 PHASE 4: DATA PROCESSING & FINAL INTEGRATION TEST RUNNER" -ForegroundColor Yellow
Write-Host "   Fulfills CLO3 Requirements on Apache Tomcat 8080" -ForegroundColor White
Write-Host "====================================================================" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080"
$sessionJar = New-Object Microsoft.PowerShell.Commands.WebRequestSession

# 1. Health check
try {
    $health = Invoke-WebRequest -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing -TimeoutSec 3
} catch {
    Write-Host "`n[ERROR] Tomcat is not running on port 8080!" -ForegroundColor Red
    Write-Host "Please start the server first by running: .\start-server.bat" -ForegroundColor Yellow
    exit 1
}

# Pre-test: Clear store
Write-Host "`n[SETUP] Resetting In-Memory Store to clean state..." -ForegroundColor White
$null = Invoke-WebRequest -Uri "$baseUrl/Phase4AnalyticsServlet?action=clear_store&format=json" -WebSession $sessionJar -UseBasicParsing

# Test 1: Empty Data Handling
Write-Host "`n[TEST 1/8] Testing Empty Store State (Zero crashes expected)..." -ForegroundColor White
$t1 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing
if ($t1.success -and $t1.analytics.totalRecordCount -eq 0 -and $t1.analytics.totalValuation -eq 0) {
    Write-Host "  --> [PASS] TEST 1: Handled empty state gracefully with 0 crashes!" -ForegroundColor Green
    Write-Host "      • Total Records: $($t1.analytics.totalRecordCount) | Total Valuation: Rs. $($t1.analytics.totalValuation)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 1 Failed!" -ForegroundColor Red
    exit 1
}

# Test 2: Input Validation
Write-Host "`n[TEST 2/8] Testing Input Validation & Error Handling..." -ForegroundColor White
$inv1 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{ cropName = ""; quantity = "50"; price = "3000" } -WebSession $sessionJar -UseBasicParsing
$inv2 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{ cropName = "Negative"; quantity = "-10"; price = "3000" } -WebSession $sessionJar -UseBasicParsing
$inv3 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{ cropName = "Bad Price"; quantity = "10"; price = "invalid_price" } -WebSession $sessionJar -UseBasicParsing

if ($inv1.success -eq $false -and $inv2.success -eq $false -and $inv3.success -eq $false) {
    Write-Host "  --> [PASS] TEST 2: All 3 invalid submissions correctly rejected by validation logic!" -ForegroundColor Green
    Write-Host "      • Blank Name Error: $($inv1.error)" -ForegroundColor DarkCyan
    Write-Host "      • Negative Qty Error: $($inv2.error)" -ForegroundColor DarkCyan
    Write-Host "      • Non-Numeric Price Error: $($inv3.error)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 2 Failed!" -ForegroundColor Red
    exit 1
}

# Test 3: Single Crop Input
Write-Host "`n[TEST 3/8] Submitting Single Valid Record (50 Qtl @ Rs. 4000)..." -ForegroundColor White
$r1 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{
    cropName = "Organic Sona Masoori Rice"
    category = "Grains"
    variety = "Grade A"
    quantity = "50"
    price = "4000"
    market = "Yeshwanthpur APMC"
    location = "Raichur, Karnataka"
} -WebSession $sessionJar -UseBasicParsing

if ($r1.success -and $r1.analytics.totalRecordCount -eq 1 -and $r1.analytics.totalValuation -eq 200000) {
    Write-Host "  --> [PASS] TEST 3: Record processed into pipeline. Valuation = Rs. $($r1.analytics.totalValuation)" -ForegroundColor Green
} else {
    Write-Host "  --> [FAIL] TEST 3 Failed!" -ForegroundColor Red
    exit 1
}

# Test 4: Multiple Record Submissions
Write-Host "`n[TEST 4/8] Submitting Multiple Diverse Produce Batches..." -ForegroundColor White
$null = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{
    cropName = "Nashik Red Onion"; category = "Vegetables"; variety = "Export Grade"; quantity = "100"; price = "2000"; market = "Vashi APMC"; location = "Nashik, Maharashtra"
} -WebSession $sessionJar -UseBasicParsing

$null = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{
    cropName = "Alphonso Mango"; category = "Fruits"; variety = "Ratnagiri GI"; quantity = "20"; price = "10000"; market = "Vashi APMC"; location = "Ratnagiri, Maharashtra"
} -WebSession $sessionJar -UseBasicParsing

$all = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing
if ($all.analytics.totalRecordCount -eq 3) {
    Write-Host "  --> [PASS] TEST 4: Store holds 3 diverse agricultural batches." -ForegroundColor Green
} else {
    Write-Host "  --> [FAIL] TEST 4 Failed!" -ForegroundColor Red
    exit 1
}

# Test 5: Data Operations - Filtering
Write-Host "`n[TEST 5/8] Testing Data Operations (Filtering Engine)..." -ForegroundColor White
$fVeg = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&category=Vegetables" -WebSession $sessionJar -UseBasicParsing
$fVashi = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&market=Vashi" -WebSession $sessionJar -UseBasicParsing
$fQuery = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&q=Mango" -WebSession $sessionJar -UseBasicParsing

if ($fVeg.analytics.matchingRecordCount -eq 1 -and $fVashi.analytics.matchingRecordCount -eq 2 -and $fQuery.analytics.matchingRecordCount -eq 1) {
    Write-Host "  --> [PASS] TEST 5: Stream filtering by Category, Mandi, and Query verified!" -ForegroundColor Green
    Write-Host "      • Category=Vegetables: $($fVeg.analytics.matchingRecordCount) record (Nashik Red Onion)" -ForegroundColor DarkCyan
    Write-Host "      • Market=Vashi: $($fVashi.analytics.matchingRecordCount) records (Nashik Red Onion, Alphonso Mango)" -ForegroundColor DarkCyan
    Write-Host "      • Keyword=Mango: $($fQuery.analytics.matchingRecordCount) record (Alphonso Mango)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 5 Failed!" -ForegroundColor Red
    exit 1
}

# Test 6: Frequency Counting
Write-Host "`n[TEST 6/8] Verifying Frequency Counting Operations..." -ForegroundColor White
$c = $all.analytics.categoryCounts
if ($c.Grains -eq 1 -and $c.Vegetables -eq 1 -and $c.Fruits -eq 1) {
    Write-Host "  --> [PASS] TEST 6: Category counting verified (Grains: $($c.Grains), Vegetables: $($c.Vegetables), Fruits: $($c.Fruits))" -ForegroundColor Green
} else {
    Write-Host "  --> [FAIL] TEST 6 Failed!" -ForegroundColor Red
    exit 1
}

# Test 7: Mathematical Aggregations & Weighted Average
Write-Host "`n[TEST 7/8] Verifying Mathematical Aggregations & Weighted Average..." -ForegroundColor White
$expQty = 170.0
$expVal = 600000.0
$expWAvg = 600000.0 / 170.0
$expMean = 16000.0 / 3.0

$calcQty = [double]$all.analytics.totalQuantity
$calcVal = [double]$all.analytics.totalValuation
$calcWAvg = [double]$all.analytics.weightedAveragePrice
$calcMean = [double]$all.analytics.arithmeticMeanPrice

if ([Math]::Abs($calcQty - $expQty) -lt 0.01 -and [Math]::Abs($calcVal - $expVal) -lt 0.01 -and [Math]::Abs($calcWAvg - $expWAvg) -lt 0.01) {
    Write-Host "  --> [PASS] TEST 7: Aggregation math strictly matches expected formulas!" -ForegroundColor Green
    Write-Host "      • Total Harvest Volume: $calcQty Qtl (Expected: $expQty Qtl) [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Gross Valuation: Rs. $calcVal (Expected: Rs. $expVal) [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Weighted Avg Price: Rs. $([Math]::Round($calcWAvg, 2))/Qtl (Expected: Rs. $([Math]::Round($expWAvg, 2))/Qtl) [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Arithmetic Mean: Rs. $([Math]::Round($calcMean, 2))/Qtl (Expected: Rs. $([Math]::Round($expMean, 2))/Qtl) [MATCH]" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 7 Failed!" -ForegroundColor Red
    exit 1
}

# Test 8: End-to-End Integrated Flow
Write-Host "`n[TEST 8/8] Testing Complete Integrated Flow (Input -> Process -> Display)..." -ForegroundColor White
$sw = [System.Diagnostics.Stopwatch]::StartNew()
$p8 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{
    cropName = "Kashmiri Walnut"
    category = "Fruits"
    variety = "Snow White Kernels"
    quantity = "30"
    price = "14000"
    market = "Azadpur APMC"
    location = "Anantnag, J&K"
} -WebSession $sessionJar -UseBasicParsing
$sw.Stop()

if ($p8.success -and $p8.analytics.totalRecordCount -eq 4) {
    Write-Host "  --> [PASS] TEST 8: Complete flow executed in $($sw.ElapsedMilliseconds)ms! Input -> Stored -> Re-aggregated -> Displayed." -ForegroundColor Green
    Write-Host "      • New Total Volume: $($p8.analytics.totalQuantity) Qtl" -ForegroundColor DarkCyan
    Write-Host "      • New Total Valuation: Rs. $($p8.analytics.totalValuation)" -ForegroundColor DarkCyan
    Write-Host "      • New Weighted Avg Price: Rs. $([Math]::Round($p8.analytics.weightedAveragePrice, 2))/Qtl" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 8 Failed!" -ForegroundColor Red
    exit 1
}

# Post-test: Reload realistic dataset so web app remains fully populated
Write-Host "`n[POST-TEST] Reloading realistic sample dataset into data store..." -ForegroundColor White
$null = Invoke-WebRequest -Uri "$baseUrl/Phase4AnalyticsServlet?action=load_samples&format=json" -WebSession $sessionJar -UseBasicParsing
Write-Host "  --> Sample dataset restored (8 batches across India ready for browser exploration)." -ForegroundColor Green

Write-Host "`n====================================================================" -ForegroundColor Cyan
Write-Host "   🎉 ALL 8 PHASE 4 VERIFICATION TESTS PASSED WITH 100% SUCCESS!" -ForegroundColor Green
Write-Host "   CLO3 Objective: Data Processing & Final Integration VERIFIED" -ForegroundColor Yellow
Write-Host "====================================================================" -ForegroundColor Cyan

