@echo off
setlocal
title NEXORA CRM - Stop Local MySQL 8.0 (Port 3307)

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_DIR=%%~fI"

set "MYSQL_DIR=%PROJECT_DIR%\dist\NEXORA-CRM-Portable-Windows\NEXORA-CRM-Portable\mysql"
if not exist "%MYSQL_DIR%\bin\mysqladmin.exe" (
    set "MYSQL_DIR=%PROJECT_DIR%\dist\NEXORA-CRM-Portable\mysql"
)

if not exist "%MYSQL_DIR%\bin\mysqladmin.exe" (
    echo [ERROR] mysqladmin.exe not found.
    exit /b 1
)

echo Stopping MySQL 8.0 on 127.0.0.1:3307...
"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=3307 -u root shutdown >nul 2>&1
echo Shutdown signal sent.
endlocal
