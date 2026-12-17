@echo off
setlocal
title NEXORA CRM - Start Local MySQL 8.0 (Port 3307 for Eclipse / Workbench)

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_DIR=%%~fI"

set "MYSQL_DIR=%PROJECT_DIR%\dist\NEXORA-CRM-Portable-Windows\NEXORA-CRM-Portable\mysql"
if not exist "%MYSQL_DIR%\bin\mysqld.exe" (
    set "MYSQL_DIR=%PROJECT_DIR%\dist\NEXORA-CRM-Portable\mysql"
)

if not exist "%MYSQL_DIR%\bin\mysqld.exe" (
    echo [ERROR] Portable MySQL 8.0 directory not found under dist\.
    exit /b 1
)

set "MYSQL_DATA=%MYSQL_DIR%\data"

"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=3307 -u root ping >nul 2>&1
if not errorlevel 1 (
    echo MySQL 8.0 is already running on 127.0.0.1:3307.
    exit /b 0
)

if not exist "%MYSQL_DATA%\mysql" (
    echo Initializing MySQL 8.0 data directory in %MYSQL_DATA%...
    if not exist "%MYSQL_DATA%" mkdir "%MYSQL_DATA%"
    "%MYSQL_DIR%\bin\mysqld.exe" --initialize-insecure --basedir="%MYSQL_DIR%" --datadir="%MYSQL_DATA%"
    if errorlevel 1 exit /b 1
)

echo Starting MySQL 8.0 on 127.0.0.1:3307...
start "NEXORA Dev MySQL 8.0 (3307)" /MIN "%MYSQL_DIR%\bin\mysqld.exe" --basedir="%MYSQL_DIR%" --datadir="%MYSQL_DATA%" --port=3307 --bind-address=127.0.0.1 --log-error="%MYSQL_DIR%\mysql-error.log"

set /a TRIES=0
:WAIT_LOOP
"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=3307 -u root ping >nul 2>&1
if not errorlevel 1 (
    echo MySQL 8.0 is ready on 127.0.0.1:3307 for Eclipse and MySQL Workbench.
    exit /b 0
)
set /a TRIES+=1
if %TRIES% GEQ 30 (
    echo [ERROR] MySQL 8.0 did not respond on 127.0.0.1:3307.
    exit /b 1
)
ping -n 2 127.0.0.1 >nul
goto WAIT_LOOP
