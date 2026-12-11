# ====================================================================
# The Farmer Marketplace - PowerShell Tomcat External Terminal Launcher
# ====================================================================

$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:CATALINA_HOME = "C:\xampp\tomcat"

$projectDir = "d:\Msc Data Science\SEM-1\The Farmer Marketplace"
Set-Location $projectDir

# Clean old instance if running
& "$env:CATALINA_HOME\bin\shutdown.bat" 2>$null
Start-Sleep -Seconds 1

# Launch in NEW EXTERNAL TERMINAL WINDOW
Write-Host "Opening Tomcat in a new external terminal window and launching website..." -ForegroundColor Green

Start-Process cmd.exe -ArgumentList "/k cd /d ""$projectDir"" && start-server.bat"
