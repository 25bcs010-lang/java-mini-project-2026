@echo off
:: ============================================================
::  Digital Student ID System – Compile Script (Windows)
:: ============================================================

echo ======================================
echo   Compiling Digital Student ID System
echo ======================================

if not exist out mkdir out

dir /s /B src\*.java > sources.txt

"C:\Program Files\Java\jdk-21.0.10\bin\javac.exe" -encoding UTF-8 -d out @sources.txt

:: Copy resources (images, etc) to the output directory
xcopy src\*.png out /S /Y /Q >nul 2>&1
xcopy src\*.jpg out /S /Y /Q >nul 2>&1


if %errorlevel% == 0 (
    echo.
    echo [OK]  Compilation successful!
    echo ---------------------------------------
    echo   Run the application:
    echo   run.bat
    echo ======================================
) else (
    echo.
    echo [ERROR]  Compilation failed. See errors above.
)

del sources.txt
