@echo off
setlocal

echo ============================================================================
echo   Stopping NEXORA CRM (Apache Tomcat 10.1)
echo ============================================================================

set "SCRIPT_DIR=%~dp0"
if exist "%SCRIPT_DIR%env.bat" (
    call "%SCRIPT_DIR%env.bat"
) else (
    call "%SCRIPT_DIR%env.bat.template"
)

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JRE_HOME=%JAVA_HOME%"
)

if not exist "%TOMCAT_HOME%\bin\shutdown.bat" (
    echo [ERROR] Tomcat shutdown.bat not found at "%TOMCAT_HOME%\bin\shutdown.bat".
    exit /b 1
)

call "%TOMCAT_HOME%\bin\shutdown.bat"
echo Tomcat shutdown signal sent.
endlocal
