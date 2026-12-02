@echo off
cd /d "%~dp0"
if not exist build mkdir build
(for %%f in (*.java) do @echo "%%f") > sources.txt
javac --release 11 -d build @sources.txt
if errorlevel 1 exit /b 1
copy /y agrilink-logo.png build\ >nul
jar cfe AgriLink.jar Main -C build .
del sources.txt
