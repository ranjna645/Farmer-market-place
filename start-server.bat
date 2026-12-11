@echo off
TITLE The Farmer Marketplace - Apache Tomcat Server Launcher
echo ====================================================================
echo Stopping any existing Tomcat server instances to free ports...
echo ====================================================================

set JAVA_HOME=C:\Program Files\Java\jdk-21
set CATALINA_HOME=C:\xampp\tomcat

cd /d "d:\Msc Data Science\SEM-1\The Farmer Marketplace"

call "%CATALINA_HOME%\bin\shutdown.bat" 2>NUL
ping 127.0.0.1 -n 2 > nul

:: Clean up any orphaned process still holding port 8080 or 8005
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8080 ^| findstr LISTENING') do taskkill /F /PID %%a 2>NUL
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8005 ^| findstr LISTENING') do taskkill /F /PID %%a 2>NUL
ping 127.0.0.1 -n 2 > nul

echo ====================================================================
echo Starting Apache Tomcat Server for The Farmer Marketplace...
echo ====================================================================

echo [1/3] Compiling Java Servlets, Models, Processing Engines, and JDBC Classes...
if not exist "WEB-INF\classes" mkdir "WEB-INF\classes"
javac -d "WEB-INF\classes" -cp "%CATALINA_HOME%\lib\servlet-api.jar;WEB-INF\lib\*" src\com\farmer\*.java src\com\farmer\model\*.java src\com\farmer\service\*.java src\com\farmer\db\*.java

echo [2/3] Deploying workspace to Tomcat ROOT webapp...
xcopy /E /Y /I "." "%CATALINA_HOME%\webapps\ROOT" > NUL

echo [3/3] Opening Apache Tomcat in BRAND NEW EXTERNAL TERMINAL WINDOW...
start "The Farmer Marketplace - Tomcat Server" "%CATALINA_HOME%\bin\catalina.bat" run

echo [4/4] Opening Website in Web Browser...
ping 127.0.0.1 -n 4 > nul
start "" "http://localhost:8080/index.html"

echo ====================================================================
echo SUCCESS: Tomcat launched and website opened in single tab!
echo Apache Tomcat Web Server Active on http://localhost:8080/
echo ====================================================================
