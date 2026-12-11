@echo off
TITLE The Farmer Marketplace - Phase 4 Automated Test Suite
echo ====================================================================
echo Running Phase 4 Verification Suite on Apache Tomcat 8080...
echo ====================================================================
powershell -ExecutionPolicy Bypass -File .\run-phase4-tests.ps1
echo.
pause

