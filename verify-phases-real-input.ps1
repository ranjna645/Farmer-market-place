# ====================================================================
# The Farmer Marketplace - Phase 3 & Phase 4 Real Input Verification
# Tests 1 through 8 directly against running Apache Tomcat Server
# ====================================================================

$ErrorActionPreference = "Stop"

Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "   PHASE 3 & PHASE 4: 8-POINT REAL INPUT VERIFICATION SUITE" -ForegroundColor Yellow
Write-Host "====================================================================" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080"
$sessionJar = New-Object Microsoft.PowerShell.Commands.WebRequestSession

# --------------------------------------------------------------------
# PRE-TEST SETUP: Ensure Clean State
# --------------------------------------------------------------------
Write-Host "`n[PRE-CHECK] Resetting store to clean empty state..." -ForegroundColor White
$clearResp = Invoke-WebRequest -Uri "$baseUrl/Phase3SessionServlet?action=clear_store" -WebSession $sessionJar -UseBasicParsing
$clearSession = Invoke-WebRequest -Uri "$baseUrl/Phase3SessionServlet?action=clear_session" -WebSession $sessionJar -UseBasicParsing
Write-Host "  --> Store cleared. Ready for Real Input Verification." -ForegroundColor Green

# --------------------------------------------------------------------
# TEST 6 (Run first on clean state): Test Empty Data
# Requirement: The application must not crash when dataset is empty.
# --------------------------------------------------------------------
Write-Host "`n[TEST 6] Testing Empty Data Handling (Application must not crash)..." -ForegroundColor White
$p3EmptyHtml = Invoke-WebRequest -Uri "$baseUrl/Phase3SessionServlet" -WebSession $sessionJar -UseBasicParsing
$p3EmptyJson = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing

$p4EmptyHtml = Invoke-WebRequest -Uri "$baseUrl/Phase4AnalyticsServlet" -WebSession $sessionJar -UseBasicParsing
$p4EmptyJson = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing

if ($p3EmptyHtml.StatusCode -eq 200 -and $p4EmptyHtml.StatusCode -eq 200 -and $p4EmptyJson.analytics.totalRecordCount -eq 0) {
    Write-Host "  --> [PASS] TEST 6: Empty dataset handled gracefully with 0 crashes!" -ForegroundColor Green
    Write-Host "      • Phase 3 In-Memory Records: $($p3EmptyJson.inMemoryStoreCount)" -ForegroundColor DarkCyan
    Write-Host "      • Phase 4 Processed Records: $($p4EmptyJson.analytics.totalRecordCount)" -ForegroundColor DarkCyan
    Write-Host "      • Phase 4 Valuation / Quantity: Rs. $($p4EmptyJson.analytics.totalValuation) / $($p4EmptyJson.analytics.totalQuantity) Qtl" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 6: Empty data handling failed!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 7: Test Invalid Input
# Requirement: Handle gracefully according to validation logic.
# --------------------------------------------------------------------
Write-Host "`n[TEST 7] Testing Invalid Input Handling (Validation & Error handling)..." -ForegroundColor White

# Subtest 7A: Blank crop name in Phase 3
$inv1 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -Method POST -Body @{
    action = "add_store"
    cropName = ""
    quantity = "50"
    price = "3000"
} -WebSession $sessionJar -UseBasicParsing

# Subtest 7B: Negative quantity in Phase 3
$inv2 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -Method POST -Body @{
    action = "add_store"
    cropName = "Invalid Negative Crop"
    quantity = "-20"
    price = "3000"
} -WebSession $sessionJar -UseBasicParsing

# Subtest 7C: Non-numeric price in Phase 4
$inv3 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body @{
    cropName = "Invalid Price Crop"
    quantity = "40"
    price = "abc_invalid"
} -WebSession $sessionJar -UseBasicParsing

if ($inv1.success -eq $false -and $inv2.success -eq $false -and $inv3.success -eq $false) {
    Write-Host "  --> [PASS] TEST 7: All invalid inputs correctly rejected by validation!" -ForegroundColor Green
    Write-Host "      • Subtest 7A Error: $($inv1.error)" -ForegroundColor DarkCyan
    Write-Host "      • Subtest 7B Error: $($inv2.error)" -ForegroundColor DarkCyan
    Write-Host "      • Subtest 7C Error: $($inv3.error)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 7: Invalid input validation failed!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 1: Enter ONE Valid Record. Submit it.
# Requirement: Verify that the record is stored and displayed correctly.
# --------------------------------------------------------------------
Write-Host "`n[TEST 1] Submitting ONE Valid Real Crop Record..." -ForegroundColor White
$record1 = @{
    action = "add_store"
    cropName = "Organic Sona Masoori Rice"
    category = "Grains"
    variety = "Grade A"
    quantity = "50"
    price = "4000"
    market = "Yeshwanthpur APMC"
    location = "Raichur, Karnataka"
}

$p3Post1 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -Method POST -Body $record1 -WebSession $sessionJar -UseBasicParsing

# Verify stored in Phase 3
$p3Check1 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing
# Verify displayed in Phase 4
$p4Check1 = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing

$expectedVal1 = 50.0 * 4000.0 # 200,000.0
if ($p3Check1.inMemoryStoreCount -eq 1 -and $p4Check1.analytics.totalRecordCount -eq 1 -and $p4Check1.analytics.totalValuation -eq $expectedVal1) {
    Write-Host "  --> [PASS] TEST 1: Single record stored and processed dynamically!" -ForegroundColor Green
    Write-Host "      • Stored Batch ID: $($p3Check1.inMemoryCrops[0].id)" -ForegroundColor DarkCyan
    Write-Host "      • Crop Name: $($p3Check1.inMemoryCrops[0].cropName)" -ForegroundColor DarkCyan
    Write-Host "      • Processed Valuation: Rs. $($p3Check1.inMemoryCrops[0].totalValue) (Expected: Rs. $expectedVal1)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 1: Single record verification failed!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 2: Enter MULTIPLE Different Records. Submit them.
# Requirement: Verify that all records are handled correctly.
# --------------------------------------------------------------------
Write-Host "`n[TEST 2] Submitting MULTIPLE Different Records..." -ForegroundColor White

$record2 = @{
    action = "add_store"
    cropName = "Nashik Red Onion"
    category = "Vegetables"
    variety = "Export Grade"
    quantity = "100"
    price = "2000"
    market = "Vashi APMC"
    location = "Nashik, Maharashtra"
}
$null = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -Method POST -Body $record2 -WebSession $sessionJar -UseBasicParsing

$record3 = @{
    cropName = "Alphonso Mango"
    category = "Fruits"
    variety = "Ratnagiri GI"
    quantity = "20"
    price = "10000"
    market = "Vashi APMC"
    location = "Ratnagiri, Maharashtra"
}
# Submit record 3 via Phase 4 end-to-end integrated endpoint
$null = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -Method POST -Body $record3 -WebSession $sessionJar -UseBasicParsing

$p3CheckMulti = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing
$p4CheckMulti = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing

if ($p3CheckMulti.inMemoryStoreCount -eq 3 -and $p4CheckMulti.analytics.totalRecordCount -eq 3) {
    Write-Host "  --> [PASS] TEST 2: Multiple submissions handled correctly across all layers!" -ForegroundColor Green
    foreach ($item in $p3CheckMulti.inMemoryCrops) {
        Write-Host "      • Stored Produce: $($item.cropName) ($($item.category)) - $($item.quantity) Qtl @ Rs.$($item.price)" -ForegroundColor DarkCyan
    }
} else {
    Write-Host "  --> [FAIL] TEST 2: Multiple submissions verification failed!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 3: Use Filtering Functionality
# Requirement: Verify that only matching records are displayed.
# --------------------------------------------------------------------
Write-Host "`n[TEST 3] Testing Filtering Functionality..." -ForegroundColor White

# Filter by Category = "Vegetables"
$filterVeg = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&category=Vegetables" -WebSession $sessionJar -UseBasicParsing
# Filter by Market = "Vashi APMC"
$filterVashi = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&market=Vashi" -WebSession $sessionJar -UseBasicParsing
# Filter by Keyword = "Mango"
$filterMango = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&q=Mango" -WebSession $sessionJar -UseBasicParsing
# Filter by MaxPrice = 3000
$filterPrice = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json&maxPrice=3000" -WebSession $sessionJar -UseBasicParsing

$isVegMatch = ($filterVeg.analytics.matchingRecordCount -eq 1 -and $filterVeg.analytics.filteredItems[0].cropName -eq "Nashik Red Onion")
$isVashiMatch = ($filterVashi.analytics.matchingRecordCount -eq 2)
$isMangoMatch = ($filterMango.analytics.matchingRecordCount -eq 1 -and $filterMango.analytics.filteredItems[0].cropName -eq "Alphonso Mango")
$isPriceMatch = ($filterPrice.analytics.matchingRecordCount -eq 1 -and $filterPrice.analytics.filteredItems[0].cropName -eq "Nashik Red Onion")

if ($isVegMatch -and $isVashiMatch -and $isMangoMatch -and $isPriceMatch) {
    Write-Host "  --> [PASS] TEST 3: Multi-dimensional backend filtering strictly verified!" -ForegroundColor Green
    Write-Host "      • Category=Vegetables: $($filterVeg.analytics.matchingRecordCount) record (Nashik Red Onion)" -ForegroundColor DarkCyan
    Write-Host "      • Market=Vashi: $($filterVashi.analytics.matchingRecordCount) records (Nashik Red Onion, Alphonso Mango)" -ForegroundColor DarkCyan
    Write-Host "      • Query=Mango: $($filterMango.analytics.matchingRecordCount) record (Alphonso Mango)" -ForegroundColor DarkCyan
    Write-Host "      • MaxPrice=3000: $($filterPrice.analytics.matchingRecordCount) record" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 3: Filtering verification failed!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 4: Verify Record Count
# Requirement: Count must match actual submitted data and update automatically.
# --------------------------------------------------------------------
Write-Host "`n[TEST 4] Verifying Record Counts..." -ForegroundColor White
$allData = Invoke-RestMethod -Uri "$baseUrl/Phase4AnalyticsServlet?format=json" -WebSession $sessionJar -UseBasicParsing

$actualTotal = $allData.analytics.totalRecordCount
$actualMatching = $allData.analytics.matchingRecordCount

if ($actualTotal -eq 3 -and $actualMatching -eq 3) {
    Write-Host "  --> [PASS] TEST 4: Total records ($actualTotal) strictly matches 3 submitted records!" -ForegroundColor Green
    Write-Host "      • Category Counts: Grains=$($allData.analytics.categoryCounts.Grains), Vegetables=$($allData.analytics.categoryCounts.Vegetables), Fruits=$($allData.analytics.categoryCounts.Fruits)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 4: Record count does not match!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 5: Verify Totals and Averages
# Requirement: Manually compare calculated result with expected mathematical result.
# --------------------------------------------------------------------
Write-Host "`n[TEST 5] Verifying Mathematical Aggregations & Summaries..." -ForegroundColor White

# Data:
# 1. Rice:   50 Qtl @ 4000 = Rs. 200,000
# 2. Onion: 100 Qtl @ 2000 = Rs. 200,000
# 3. Mango:  20 Qtl @ 10000 = Rs. 200,000

$expectedTotalQty = 50.0 + 100.0 + 20.0        # 170.0
$expectedTotalVal = 200000.0 + 200000.0 + 200000.0 # 600,000.0
$expectedWeightedAvg = 600000.0 / 170.0        # 3529.41176...
$expectedArithmeticMean = (4000.0 + 2000.0 + 10000.0) / 3.0 # 5333.3333...

$calcTotalQty = [double]$allData.analytics.totalQuantity
$calcTotalVal = [double]$allData.analytics.totalValuation
$calcWeightedAvg = [double]$allData.analytics.weightedAveragePrice
$calcArithmeticMean = [double]$allData.analytics.arithmeticMeanPrice

$qtyDiff = [Math]::Abs($calcTotalQty - $expectedTotalQty)
$valDiff = [Math]::Abs($calcTotalVal - $expectedTotalVal)
$avgDiff = [Math]::Abs($calcWeightedAvg - $expectedWeightedAvg)
$meanDiff = [Math]::Abs($calcArithmeticMean - $expectedArithmeticMean)

if ($qtyDiff -lt 0.01 -and $valDiff -lt 0.01 -and $avgDiff -lt 0.01 -and $meanDiff -lt 0.01) {
    Write-Host "  --> [PASS] TEST 5: All aggregated calculations match exact expected results!" -ForegroundColor Green
    Write-Host "      • Total Quantity:   Calc=$calcTotalQty Qtl | Expected=$expectedTotalQty Qtl [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Gross Valuation:  Calc=Rs. $calcTotalVal | Expected=Rs. $expectedTotalVal [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Weighted Avg:     Calc=Rs. $([Math]::Round($calcWeightedAvg, 2)) | Expected=Rs. $([Math]::Round($expectedWeightedAvg, 2)) [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Arithmetic Mean:  Calc=Rs. $([Math]::Round($calcArithmeticMean, 2)) | Expected=Rs. $([Math]::Round($expectedArithmeticMean, 2)) [MATCH]" -ForegroundColor DarkCyan
    Write-Host "      • Minimum Produce:  $($allData.analytics.minPriceCrop) [Expected: Onion @ Rs.2000]" -ForegroundColor DarkCyan
    Write-Host "      • Maximum Produce:  $($allData.analytics.maxPriceCrop) [Expected: Mango @ Rs.10000]" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 5: Aggregated math calculation discrepancy!" -ForegroundColor Red
    exit 1
}

# --------------------------------------------------------------------
# TEST 8: State / Session Management & Persistence Across Requests
# Requirement: Verify intended state/session behavior still works.
# --------------------------------------------------------------------
Write-Host "`n[TEST 8] Verifying State & Session Tracking across requests..." -ForegroundColor White

# Make 3 consecutive requests in the same session
$sess1 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing
$sess2 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing
$sess3 = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing

$sameSessionId = ($sess1.sessionId -eq $sess2.sessionId -and $sess2.sessionId -eq $sess3.sessionId)
$interactionIncremented = ($sess3.interactionCount -gt $sess1.interactionCount)

# Add to session buffer
$sessAdd = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -Method POST -Body @{
    action = "add_session"
    cropName = "Session Buffered Cardamom"
    category = "Spices"
    quantity = "5"
    price = "25000"
    market = "Bodi Mandi"
} -WebSession $sessionJar -UseBasicParsing

# Read back session buffer
$sessCheck = Invoke-RestMethod -Uri "$baseUrl/Phase3SessionServlet?format=json" -WebSession $sessionJar -UseBasicParsing

if ($sameSessionId -and $interactionIncremented -and $sessCheck.sessionItemCount -eq 1) {
    Write-Host "  --> [PASS] TEST 8: Session state, interaction tracking, and memory buffer fully verified!" -ForegroundColor Green
    Write-Host "      • Preserved Session ID: $($sessCheck.sessionId)" -ForegroundColor DarkCyan
    Write-Host "      • Interaction Visits: $($sessCheck.interactionCount)" -ForegroundColor DarkCyan
    Write-Host "      • Session Buffered Items: $($sessCheck.sessionItemCount) ($($sessCheck.sessionCrops[0].cropName))" -ForegroundColor DarkCyan
    Write-Host "      • Global Store Items: $($sessCheck.inMemoryStoreCount)" -ForegroundColor DarkCyan
} else {
    Write-Host "  --> [FAIL] TEST 8: Session management verification failed!" -ForegroundColor Red
    exit 1
}

Write-Host "`n====================================================================" -ForegroundColor Cyan
Write-Host "   ALL 8 REAL INPUT TESTS PASSED WITH 100% SUCCESS!" -ForegroundColor Green
Write-Host "   INPUT -> STORE -> PROCESS -> FILTER/COUNT -> AGGREGATE -> DISPLAY" -ForegroundColor Yellow
Write-Host "====================================================================" -ForegroundColor Cyan
