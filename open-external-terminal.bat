@echo off
rem Launcher to open Tomcat in a NEW EXTERNAL TERMINAL WINDOW and open the website
cd /d "d:\Msc Data Science\SEM-1\The Farmer Marketplace"
start "The Farmer Marketplace Tomcat Server" cmd /k "start-server.bat"
