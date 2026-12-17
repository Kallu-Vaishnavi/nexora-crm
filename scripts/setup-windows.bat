@echo off
setlocal enabledelayedexpansion

echo ============================================================================
echo   NEXORA CRM - Windows Setup ^& Build Script
echo ============================================================================

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_DIR=%%~fI"

if exist "%SCRIPT_DIR%env.bat" (
    call "%SCRIPT_DIR%env.bat"
) else (
    call "%SCRIPT_DIR%env.bat.template"
)

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
)
if defined MAVEN_HOME (
    if exist "%MAVEN_HOME%\bin\mvn.cmd" set "PATH=%MAVEN_HOME%\bin;%PATH%"
)
if defined MYSQL_BIN (
    if exist "%MYSQL_BIN%\mysql.exe" set "PATH=%MYSQL_BIN%;%PATH%"
)

echo [1/5] Checking Java 17...
java -version
if errorlevel 1 (
    echo [ERROR] Java 17 was not found. Update JAVA_HOME in scripts\env.bat.
    exit /b 1
)

echo [2/5] Checking Apache Maven...
where mvn >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven not found. Update MAVEN_HOME in scripts\env.bat.
    exit /b 1
)
call mvn -version

echo [3/5] Checking database configuration...
if not exist "%PROJECT_DIR%\src\main\resources\db.properties" (
    copy "%PROJECT_DIR%\src\main\resources\db.properties.template" "%PROJECT_DIR%\src\main\resources\db.properties" >nul
    echo Created src\main\resources\db.properties from template.
    echo Please verify MySQL username and password in src\main\resources\db.properties.
)

echo [4/5] Building deployable WAR with Maven...
pushd "%PROJECT_DIR%"
call mvn clean package
if errorlevel 1 (
    popd
    echo [ERROR] Maven build failed.
    exit /b 1
)
popd

echo [5/5] Deploying WAR to Apache Tomcat 10.1...
if exist "%TOMCAT_HOME%\webapps" (
    copy /Y "%PROJECT_DIR%\target\nexora-crm.war" "%TOMCAT_HOME%\webapps\nexora-crm.war" >nul
    echo Deployed: %TOMCAT_HOME%\webapps\nexora-crm.war
) else (
    echo [WARN] TOMCAT_HOME not found at "%TOMCAT_HOME%".
    echo        WAR package is ready at: %PROJECT_DIR%\target\nexora-crm.war
)

echo.
echo Setup complete! Run scripts\start-nexora.bat to launch NEXORA CRM.
endlocal
