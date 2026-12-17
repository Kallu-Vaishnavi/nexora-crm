param(
    [string]$JdkHome = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot",
    [string]$TomcatHome = "C:\servers\apache-tomcat-10.1.63",
    [string]$MysqlHome = "C:\Program Files\MySQL\MySQL Server 8.0"
)

$ErrorActionPreference = "Stop"

$ProjectDir = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$WarPath = Join-Path $ProjectDir "target\nexora-crm.war"
$DistRoot = Join-Path $ProjectDir "dist"
$BundleDir = Join-Path $DistRoot "NEXORA-CRM-Portable"
$ZipPath = Join-Path $DistRoot "NEXORA-CRM-Portable-Windows.zip"

if (-not (Test-Path $WarPath)) {
    throw "WAR package not found at $WarPath. Run 'mvn clean package' first."
}

Write-Host "==> Cleaning previous bundle directory..."
if (Test-Path $BundleDir) {
    Remove-Item -Recurse -Force $BundleDir
}
New-Item -ItemType Directory -Path $BundleDir | Out-Null

# ----------------------------------------------------------------------------
# 1. Build self-contained Java 17 Runtime (jlink)
# ----------------------------------------------------------------------------
Write-Host "==> Creating self-contained Java 17 JRE via jlink..."
$JlinkExe = Join-Path $JdkHome "bin\jlink.exe"
$JreDir = Join-Path $BundleDir "jre"
& $JlinkExe `
    --add-modules "java.se,jdk.crypto.ec,jdk.unsupported,jdk.management" `
    --strip-debug `
    --no-man-pages `
    --no-header-files `
    --compress=2 `
    --output $JreDir

if ($LASTEXITCODE -ne 0) {
    throw "jlink failed with exit code $LASTEXITCODE"
}

# Copy Temurin legal notices
$JdkLegal = Join-Path $JdkHome "legal"
if (Test-Path $JdkLegal) {
    Copy-Item -Recurse -Force $JdkLegal (Join-Path $JreDir "legal")
}

# ----------------------------------------------------------------------------
# 2. Bundle Apache Tomcat 10.1 Runtime
# ----------------------------------------------------------------------------
Write-Host "==> Copying Apache Tomcat 10.1 runtime..."
$BundleTomcat = Join-Path $BundleDir "tomcat"
New-Item -ItemType Directory -Path $BundleTomcat | Out-Null

foreach ($sub in @("bin", "conf", "lib")) {
    Copy-Item -Recurse -Force (Join-Path $TomcatHome $sub) (Join-Path $BundleTomcat $sub)
}
foreach ($doc in @("LICENSE", "NOTICE", "RELEASE-NOTES", "RUNNING.txt")) {
    $src = Join-Path $TomcatHome $doc
    if (Test-Path $src) {
        Copy-Item -Force $src (Join-Path $BundleTomcat $doc)
    }
}
foreach ($emptyDir in @("logs", "temp", "work", "webapps", "webapps\ROOT")) {
    New-Item -ItemType Directory -Force -Path (Join-Path $BundleTomcat $emptyDir) | Out-Null
}

# Parameterize server.xml ports via system properties so START-NEXORA.bat can avoid conflicts
$ServerXmlPath = Join-Path $BundleTomcat "conf\server.xml"
$serverXml = Get-Content -Raw -Encoding UTF8 $ServerXmlPath
$serverXml = $serverXml -replace '<Server port="8005"', '<Server port="${nexora.shutdown.port}"'
$serverXml = $serverXml -replace '<Connector port="8080"', '<Connector port="${nexora.http.port}"'
Set-Content -Path $ServerXmlPath -Value $serverXml -Encoding UTF8

# Note: START-NEXORA.bat and STOP-NEXORA.bat pass -Dnexora.http.port and -Dnexora.shutdown.port via JAVA_OPTS.
# Do not hardcode them in catalina.properties, because Tomcat's CatalinaProperties overwrites -D system properties.

# Root redirect to /nexora-crm/
$RootRedirectJsp = @'
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    response.sendRedirect(request.getContextPath() + "/nexora-crm/");
%>
'@
Set-Content -Path (Join-Path $BundleTomcat "webapps\ROOT\index.jsp") -Value $RootRedirectJsp -Encoding UTF8

# Deploy NEXORA CRM WAR
Copy-Item -Force $WarPath (Join-Path $BundleTomcat "webapps\nexora-crm.war")

# ----------------------------------------------------------------------------
# 3. Bundle Minimal Portable MySQL 8.0 Community Server
# ----------------------------------------------------------------------------
Write-Host "==> Copying portable MySQL 8.0 Community Server runtime..."
$BundleMysql = Join-Path $BundleDir "mysql"
$BundleMysqlBin = Join-Path $BundleMysql "bin"
$BundleMysqlShare = Join-Path $BundleMysql "share"
New-Item -ItemType Directory -Force -Path $BundleMysqlBin, $BundleMysqlShare | Out-Null

$mysqlBinFiles = @(
    "mysqld.exe",
    "mysql.exe",
    "mysqladmin.exe",
    "libssl-3-x64.dll",
    "libcrypto-3-x64.dll",
    "libprotobuf-lite.dll",
    "abseil_dll.dll"
)
foreach ($f in $mysqlBinFiles) {
    Copy-Item -Force (Join-Path $MysqlHome "bin\$f") (Join-Path $BundleMysqlBin $f)
}

# Copy VC++ runtime DLLs from Temurin JDK so mysqld.exe runs on clean Windows PCs without VC++ Redistributable
foreach ($vcDll in @("msvcp140.dll", "vcruntime140.dll", "vcruntime140_1.dll")) {
    $srcDll = Join-Path $JdkHome "bin\$vcDll"
    if (Test-Path $srcDll) {
        Copy-Item -Force $srcDll (Join-Path $BundleMysqlBin $vcDll)
    }
}

foreach ($shareDir in @("english", "charsets")) {
    Copy-Item -Recurse -Force (Join-Path $MysqlHome "share\$shareDir") (Join-Path $BundleMysqlShare $shareDir)
}
foreach ($shareFile in @("messages_to_clients.txt", "messages_to_error_log.txt", "dictionary.txt")) {
    $src = Join-Path $MysqlHome "share\$shareFile"
    if (Test-Path $src) {
        Copy-Item -Force $src (Join-Path $BundleMysqlShare $shareFile)
    }
}
foreach ($doc in @("LICENSE", "README")) {
    $src = Join-Path $MysqlHome $doc
    if (Test-Path $src) {
        Copy-Item -Force $src (Join-Path $BundleMysql $doc)
    }
}

# ----------------------------------------------------------------------------
# 4. Portable Configuration, SQL Backup, Launchers & README
# ----------------------------------------------------------------------------
Write-Host "==> Writing portable configuration and launcher scripts..."
$BundleConfig = Join-Path $BundleDir "config"
New-Item -ItemType Directory -Force -Path $BundleConfig | Out-Null

$PortableDbProps = @'
# NEXORA CRM Portable Database Configuration
# Managed automatically by START-NEXORA.bat (port may be overridden at runtime if 3307 is busy)
db.host=127.0.0.1
db.port=3307
db.name=nexora_crm
db.username=root
db.password=
db.auto.init=true
'@
Set-Content -Path (Join-Path $BundleConfig "db.properties") -Value $PortableDbProps -Encoding ASCII

$StartBat = @'
@echo off
setlocal enabledelayedexpansion
title NEXORA CRM - Portable Launcher

set "APP_HOME=%~dp0"
if "%APP_HOME:~-1%"=="\" set "APP_HOME=%APP_HOME:~0,-1%"

REM Isolate from any developer-installed Java, Tomcat, or MySQL on host
set "JAVA_HOME=%APP_HOME%\jre"
set "JRE_HOME=%APP_HOME%\jre"
set "CATALINA_HOME=%APP_HOME%\tomcat"
set "CATALINA_BASE=%APP_HOME%\tomcat"
set "MYSQL_DIR=%APP_HOME%\mysql"
set "MYSQL_DATA=%MYSQL_DIR%\data"
set "JAVA_OPTS="
set "CATALINA_OPTS="
set "PATH=%JRE_HOME%\bin;%MYSQL_DIR%\bin;%SystemRoot%\System32;%SystemRoot%;%SystemRoot%\System32\WindowsPowerShell\v1.0"

echo ============================================================================
echo   NEXORA CRM - Portable Windows Edition
echo ============================================================================
echo   Home Directory : %APP_HOME%
echo.

REM Pick free ports (prefer 3307 for portable MySQL, 8080 for Tomcat HTTP, 8005 for Shutdown)
for /f "usebackq tokens=1,2,3 delims=|" %%A in (`powershell -NoProfile -ExecutionPolicy Bypass -Command "$ports = (Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue).LocalPort; function FreePort($s,$e){ for($p=$s;$p -le $e;$p++){ if($ports -notcontains $p){ return $p } }; return $s }; $m = FreePort 3307 3325; $h = FreePort 8080 8099; $sd = FreePort 8005 8025; Write-Output ($m.ToString() + '|' + $h + '|' + $sd)"`) do (
    set "MYSQL_PORT=%%A"
    set "HTTP_PORT=%%B"
    set "SHUTDOWN_PORT=%%C"
)

if not defined MYSQL_PORT set "MYSQL_PORT=3307"
if not defined HTTP_PORT set "HTTP_PORT=8080"
if not defined SHUTDOWN_PORT set "SHUTDOWN_PORT=8005"

(
    echo MYSQL_PORT=%MYSQL_PORT%
    echo HTTP_PORT=%HTTP_PORT%
    echo SHUTDOWN_PORT=%SHUTDOWN_PORT%
) > "%APP_HOME%\config\runtime.env"

REM Initialize portable MySQL 8.0 data directory on first launch
if not exist "%MYSQL_DATA%\mysql" (
    echo [1/4] First run detected - initializing portable MySQL 8.0 data directory...
    if not exist "%MYSQL_DATA%" mkdir "%MYSQL_DATA%"
    "%MYSQL_DIR%\bin\mysqld.exe" --initialize-insecure --basedir="%MYSQL_DIR%" --datadir="%MYSQL_DATA%"
    if errorlevel 1 (
        echo [ERROR] Failed to initialize MySQL 8.0 data directory.
        echo         Check %MYSQL_DIR%\mysql-error.log or run from a writable folder.
        if /I "%~1" NEQ "--no-browser" pause
        exit /b 1
    )
) else (
    echo [1/4] Portable MySQL 8.0 data directory ready.
)

echo [2/4] Starting portable MySQL 8.0 on 127.0.0.1:%MYSQL_PORT%...
start "NEXORA Portable MySQL 8.0" /MIN "%MYSQL_DIR%\bin\mysqld.exe" --basedir="%MYSQL_DIR%" --datadir="%MYSQL_DATA%" --port=%MYSQL_PORT% --bind-address=127.0.0.1 --log-error="%MYSQL_DIR%\mysql-error.log"

set /a MYSQL_TRIES=0
:WAIT_MYSQL
"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=%MYSQL_PORT% -u root ping >nul 2>&1
if not errorlevel 1 goto MYSQL_READY
set /a MYSQL_TRIES+=1
if %MYSQL_TRIES% GEQ 30 (
    echo [ERROR] Portable MySQL 8.0 did not respond within 30 seconds.
    echo         Inspect %MYSQL_DIR%\mysql-error.log for details.
    if /I "%~1" NEQ "--no-browser" pause
    exit /b 1
)
ping -n 2 127.0.0.1 >nul
goto WAIT_MYSQL

:MYSQL_READY
echo       MySQL 8.0 is online.

echo [3/4] Starting Apache Tomcat 10.1 on http://localhost:%HTTP_PORT%/nexora-crm ...
set "NEXORA_DB_HOST=127.0.0.1"
set "NEXORA_DB_PORT=%MYSQL_PORT%"
set "NEXORA_DB_NAME=nexora_crm"
set "NEXORA_DB_USERNAME=root"
set "NEXORA_DB_PASSWORD="
set "NEXORA_DB_AUTO_INIT=true"
set "JAVA_OPTS=-Dnexora.http.port=%HTTP_PORT% -Dnexora.shutdown.port=%SHUTDOWN_PORT%"
set "CATALINA_OPTS=-Xms128m -Xmx512m"
call "%CATALINA_HOME%\bin\startup.bat"

echo [4/4] Waiting for NEXORA CRM web application to initialize...
set /a HTTP_TRIES=0
:WAIT_HTTP
powershell -NoProfile -ExecutionPolicy Bypass -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://127.0.0.1:%HTTP_PORT%/nexora-crm/login' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>&1
if not errorlevel 1 goto APP_READY
set /a HTTP_TRIES+=1
if %HTTP_TRIES% GEQ 60 (
    echo [WARN] Tomcat is still starting or encountered a startup issue.
    echo        Check %CATALINA_HOME%\logs\catalina.*.log for details.
    goto OPEN_BROWSER
)
ping -n 2 127.0.0.1 >nul
goto WAIT_HTTP

:APP_READY
echo       NEXORA CRM is ready!

:OPEN_BROWSER
if /I "%~1" NEQ "--no-browser" start "" "http://localhost:%HTTP_PORT%/nexora-crm"
echo.
echo ============================================================================
echo   NEXORA CRM is running at: http://localhost:%HTTP_PORT%/nexora-crm
echo   To stop cleanly, run    : STOP-NEXORA.bat
echo ============================================================================
endlocal
'@
Set-Content -Path (Join-Path $BundleDir "START-NEXORA.bat") -Value $StartBat -Encoding ASCII

$StopBat = @'
@echo off
setlocal
title NEXORA CRM - Shutdown

set "APP_HOME=%~dp0"
if "%APP_HOME:~-1%"=="\" set "APP_HOME=%APP_HOME:~0,-1%"

set "MYSQL_PORT=3307"
set "HTTP_PORT=8080"
set "SHUTDOWN_PORT=8005"

if exist "%APP_HOME%\config\runtime.env" (
    for /f "usebackq tokens=1,2 delims==" %%A in ("%APP_HOME%\config\runtime.env") do (
        set "%%A=%%B"
    )
)

set "JAVA_HOME=%APP_HOME%\jre"
set "JRE_HOME=%APP_HOME%\jre"
set "CATALINA_HOME=%APP_HOME%\tomcat"
set "CATALINA_BASE=%APP_HOME%\tomcat"
set "MYSQL_DIR=%APP_HOME%\mysql"
set "JAVA_OPTS=-Dnexora.http.port=%HTTP_PORT% -Dnexora.shutdown.port=%SHUTDOWN_PORT%"
set "CATALINA_OPTS="
set "PATH=%JRE_HOME%\bin;%MYSQL_DIR%\bin;%SystemRoot%\System32;%SystemRoot%;%SystemRoot%\System32\WindowsPowerShell\v1.0"

echo [1/2] Stopping Apache Tomcat 10.1 (shutdown port %SHUTDOWN_PORT%)...
call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
ping -n 5 127.0.0.1 >nul

echo [2/2] Stopping portable MySQL 8.0 (port %MYSQL_PORT%)...
"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=%MYSQL_PORT% -u root shutdown >nul 2>&1

set /a STOP_TRIES=0
:WAIT_MYSQL_STOP
"%MYSQL_DIR%\bin\mysqladmin.exe" --host=127.0.0.1 --port=%MYSQL_PORT% -u root ping >nul 2>&1
if errorlevel 1 goto MYSQL_STOPPED
set /a STOP_TRIES+=1
if %STOP_TRIES% GEQ 15 goto MYSQL_STOPPED
ping -n 2 127.0.0.1 >nul
goto WAIT_MYSQL_STOP

:MYSQL_STOPPED
ping -n 2 127.0.0.1 >nul
echo NEXORA CRM has been shut down cleanly.
endlocal
'@
Set-Content -Path (Join-Path $BundleDir "STOP-NEXORA.bat") -Value $StopBat -Encoding ASCII

$PortableReadme = @'
NEXORA CRM - Portable Windows Distribution
==========================================

Quick Start
-----------
1. Extract this entire ZIP folder to any writable location (for example: C:\nexora-crm-portable).
   Do NOT run directly from inside a ZIP preview window or a read-only folder like C:\Program Files.
2. Double-click START-NEXORA.bat.
   - On first launch, MySQL 8.0 initializes its local database folder (mysql\data) automatically.
   - NEXORA CRM creates the nexora_crm schema, tables, application settings, and initial configured administrator account (with no pre-populated customer records).
   - Your default browser opens automatically to http://localhost:8080/nexora-crm (or next free port).
3. Access portals:
   - Admin Portal    : http://localhost:8080/nexora-crm/login
   - Customer Portal : http://localhost:8080/nexora-crm/customer/login
   - Registration    : http://localhost:8080/nexora-crm/register
4. When finished, double-click STOP-NEXORA.bat to cleanly stop Tomcat and MySQL.

What Is Bundled
---------------
- jre\      : Self-contained Java 17 runtime (Eclipse Temurin OpenJDK 17, GPLv2 + Classpath Exception)
- tomcat\   : Apache Tomcat 10.1.63 (Apache License 2.0) with nexora-crm.war pre-deployed
- mysql\    : MySQL 8.0.46 Community Server runtime (GNU GPLv2; see mysql\LICENSE and mysql\README)
- config\   : db.properties preconfigured for the portable MySQL instance

Using an External MySQL 8.0 Server (Optional)
---------------------------------------------
If you prefer connecting to an existing MySQL 8.0 service instead of the portable database:
1. Edit config\db.properties (host, port, username, password).
2. Start Tomcat directly or import sql\nexora_crm.sql from the source repository.

Troubleshooting
---------------
- Port 8080 or 3307 already in use:
  START-NEXORA.bat automatically selects the next available port and opens the correct URL.
- Windows SmartScreen / Firewall prompt:
  Click "More info" -> "Run anyway" for START-NEXORA.bat, and allow local loopback connections if prompted.
- MySQL fails to start:
  Check mysql\mysql-error.log. Ensure the folder is extracted to a writable path without non-ASCII characters if issues occur.
- Tomcat logs:
  Check tomcat\logs\catalina.*.log for servlet/JSP or JDBC diagnostics.
'@
Set-Content -Path (Join-Path $BundleDir "README-PORTABLE.txt") -Value $PortableReadme -Encoding ASCII

foreach ($bundleDoc in @("THIRD-PARTY-LICENSES.txt", "README.md", "docs\HANDOVER-GUIDE.md", "sql\nexora_crm.sql")) {
    $srcDoc = Join-Path $ProjectDir $bundleDoc
    if (Test-Path $srcDoc) {
        Copy-Item -Force $srcDoc (Join-Path $BundleDir (Split-Path $bundleDoc -Leaf))
    }
}

Write-Host "==> Creating portable ZIP archive: $ZipPath..."
if (Test-Path $ZipPath) {
    Remove-Item -Force $ZipPath
}
Compress-Archive -Path $BundleDir -DestinationPath $ZipPath -CompressionLevel Optimal

$zipSizeMb = [math]::Round((Get-Item $ZipPath).Length / 1MB, 2)
Write-Host "==> Portable bundle assembled at: $BundleDir"
Write-Host "==> Portable ZIP created at    : $ZipPath ($zipSizeMb MB)"
