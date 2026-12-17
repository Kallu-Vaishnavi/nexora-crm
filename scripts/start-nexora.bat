@echo off
setlocal

echo ============================================================================
echo   Starting NEXORA CRM on Apache Tomcat 10.1
echo ============================================================================

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_DIR=%%~fI"

if exist "%SCRIPT_DIR%env.bat" (
    call "%SCRIPT_DIR%env.bat"
) else (
    call "%SCRIPT_DIR%env.bat.template"
)

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JRE_HOME=%JAVA_HOME%"
)

if not exist "%TOMCAT_HOME%\bin\startup.bat" (
    echo [ERROR] Tomcat 10.1 startup.bat not found at "%TOMCAT_HOME%\bin\startup.bat".
    echo         Copy scripts\env.bat.template to scripts\env.bat and set TOMCAT_HOME.
    exit /b 1
)

if not exist "%TOMCAT_HOME%\webapps\%APP_CONTEXT%.war" (
    if exist "%PROJECT_DIR%\target\%APP_CONTEXT%.war" (
        echo Deploying WAR package to Tomcat...
        copy /Y "%PROJECT_DIR%\target\%APP_CONTEXT%.war" "%TOMCAT_HOME%\webapps\%APP_CONTEXT%.war" >nul
    ) else (
        echo [WARN] WAR not built yet. Running scripts\setup-windows.bat first...
        call "%SCRIPT_DIR%setup-windows.bat"
        if errorlevel 1 exit /b 1
    )
)

echo Starting Tomcat server...
call "%TOMCAT_HOME%\bin\startup.bat"

echo Waiting briefly for Tomcat to initialize...
timeout /t 5 /nobreak >nul
start "" "http://localhost:%APP_PORT%/%APP_CONTEXT%"

echo NEXORA CRM is launching at http://localhost:%APP_PORT%/%APP_CONTEXT%
endlocal
