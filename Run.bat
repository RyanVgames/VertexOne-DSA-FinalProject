@echo off
cd /d "%~dp0"
java -jar AgriLink.jar
if errorlevel 1 pause
