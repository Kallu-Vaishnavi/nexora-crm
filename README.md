# NEXORA CRM

**NEXORA CRM** is a full-stack, dual-portal Enterprise Customer Relationship Management platform featuring an **Administrator Workspace** and a **Customer Self-Service Portal**, engineered with **Java 17**, **Jakarta Servlet 6.0**, **JSP 3.1**, **JSTL 3.0**, **JDBC**, **MySQL 8.0**, and **Apache Tomcat 10.1** in a strict MVC architecture.

> **Project Owner & Copyright:** &copy; 2026 Kallu Vaishnavi. All Rights Reserved.

---

## Table of Contents

- [Architecture & Technology Stack](#architecture--technology-stack)
- [Core Features](#core-features)
- [Project Structure](#project-structure)
- [Prerequisites & Setup](#prerequisites--setup)
- [Configuration](#configuration)
- [Database Schema & Migrations](#database-schema--migrations)
- [Eclipse IDE Deployment](#eclipse-ide-deployment)
- [Portable Windows Distribution](#portable-windows-distribution)
- [Security Architecture](#security-architecture)
- [Testing & Verification](#testing--verification)
- [Troubleshooting](#troubleshooting)
- [Third-Party Licensing & Ownership](#third-party-licensing--ownership)

---

## Architecture & Technology Stack

NEXORA CRM avoids heavyweight third-party frameworks (no Spring Boot, Hibernate/JPA, React, or Node.js) and maintains clean separation of concerns:

| Layer / Component | Technology | Responsibility |
|---|---|---|
| **Runtime & Build** | Java 17, Apache Maven (`war` packaging) | Compilation, dependency management, JUnit test execution, WAR bundling |
| **Web / Servlet Container** | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, Apache Tomcat 10.1 | Front controllers, filter chain (`AuthFilter`, `CsrfFilter`), server-rendered views |
| **Data Access & Database** | Pure JDBC (`mysql-connector-j` 8.4.0), MySQL 8.0 | Parameterized `PreparedStatement` queries, transactions, automatic migrations |
| **Frontend & UI System** | HTML5, CSS3 (Liquid Glass tokens), Vanilla JavaScript | Light & Obsidian Dark themes, `Ctrl+K` Command Palette, responsive mobile/tablet views |

**Application Layers (`com.nexora.crm`):**
- `filter` â€” Server-side route/role isolation (`AuthFilter`) and synchronizer CSRF validation (`CsrfFilter`).
- `controller` â€” Jakarta Servlets mapping Admin, Customer, Automation, Search API, and Settings workflows.
- `service` â€” Business rules, input validation, password hashing, CSV batch processing, and automation triggers.
- `dao` â€” JDBC persistence with `DataAccessException` wrapping and explicit transaction handling.
- `model` â€” Domain POJOs (`AdminUser`, `Customer`, `AutomationRule`, `AutomationRun`, `DashboardStats`, `PagedResult`, etc.).
- `util` â€” Centralized configuration (`ConfigManager`), JDBC factory (`DBConnectionUtil`), schema bootstrap (`DatabaseInitializer`), recurring scheduler (`AutomationSchedulerListener`), cryptography (`PasswordUtil`), and validation (`ValidationUtil`).

---

## Core Features

### Administrator Portal (`/login`, `/dashboard`, `/customers`, `/customers/import`, `/automations`, `/settings`)
- **Operations Dashboard (`/dashboard`)**: Live MySQL KPIs (`Total`, `Active`, `Inactive`, acquisition counts), `7D` / `14D` / `30D` range selector with prior-period delta calculation, interactive daily registration bar chart with tooltips, status retention & portal adoption bars, segment breakdown (`STANDARD`, `SMB`, `ENTERPRISE`, `VIP`), session-tracked **Recently Viewed** profiles, persisted customizable widget visibility (`/dashboard/widgets`), and Recent Activity feed.
- **Customer Directory & Lifecycle (`/customers/*`)**: Full CRUD (`/new`, `/view`, `/edit`, `/save`, `/delete`), live search (`q`), status filters (`ALL`, `ACTIVE`, `INACTIVE`), segment filters, sorting, configurable pagination, bulk checkbox status updates (`/customers/bulk-status`), CSV export (`/customers/export`), and drag-and-drop **CSV Import** (`/customers/import`) with row-level syntax and MySQL duplicate email/mobile preview prior to commit.
- **Intelligent Automations (`/automations`)**: Database-persisted rule engine (`AUTO_SEGMENT_BUSINESS`, `WELCOME_REGISTRATION_AUDIT`, `STATUS_TRANSITION_GUARD`, `INACTIVE_ACCOUNT_SCAN`, `PORTFOLIO_SUMMARY_REPORT`) with live enable/pause toggles, manual execution (`Run Rule Now`), real `automation_runs` audit history, and guarded recurring 24-hour scheduling via `AutomationSchedulerListener`.
- **Global Command Search (`Ctrl+K`)**: Liquid Glass overlay searching customers via role-restricted `/api/search` JSON endpoint alongside keyboard-navigable workspace shortcuts and theme switching.
- **Settings & Diagnostics (`/settings`)**: Administrator profile management (display name & email), password rotation, persisted workspace preferences (`company_name`, `support_email`, `default_page_size`, `allow_customer_registration`), and live MySQL connection diagnostics.

### Customer Self-Service Portal (`/customer/login`, `/register`, `/customer/dashboard`, `/customer/profile`)
- **Registration & Sign In**: Self-registration at `/register` (configurable by Admin) with automatic unique `NX-XXXX` customer code generation, business segmentation, and duplicate email/mobile checks; email/password sign-in at `/customer/login`.
- **Personal Account Workspace**: Read-only status overview (`ACTIVE`/`INACTIVE`), customer code, tier, registration timestamps, personal activity timeline, editable contact profile (`/customer/profile`), and self-service password change (`/customer/password`) with live strength meter.
- **Strict Status & Access Isolation**: Inactive customers are denied login and automatically invalidated mid-session on their next request. Customer sessions are blocked (`403 Forbidden`) from all administrator pages and APIs.

### User Interface & Accessibility
- **Liquid Glass Design System (`nexora.css` / `nexora.js`)**: Multi-layered frosted glass surfaces, specular borders, Light & Obsidian Dark themes (`localStorage`), toast stack, confirmation dialogs, copy-to-clipboard actions, collapsible mobile drawer (`<= 1024px`), tablet 2-column card view, compact mobile bottom dock (`<= 640px`), zero horizontal overflow (`360px`â€“`1920px`), and `@media (prefers-reduced-motion: reduce)` support.

---

## Project Structure

```text
nexora-crm/
â”œâ”€â”€ pom.xml
â”œâ”€â”€ README.md
â”œâ”€â”€ THIRD-PARTY-LICENSES.txt
â”œâ”€â”€ docs/
â”‚   â””â”€â”€ HANDOVER-GUIDE.md
â”œâ”€â”€ sql/
â”‚   â””â”€â”€ nexora_crm.sql
â”œâ”€â”€ scripts/
â”‚   â”œâ”€â”€ build-portable-bundle.ps1
â”‚   â”œâ”€â”€ env.bat.template
â”‚   â”œâ”€â”€ setup-windows.bat
â”‚   â”œâ”€â”€ start-dev-mysql.bat
â”‚   â”œâ”€â”€ stop-dev-mysql.bat
â”‚   â”œâ”€â”€ start-nexora.bat
â”‚   â””â”€â”€ stop-nexora.bat
â””â”€â”€ src/
    â”œâ”€â”€ main/
    â”‚   â”œâ”€â”€ java/com/nexora/crm/
    â”‚   â”‚   â”œâ”€â”€ controller/   (BaseServlet, LoginServlet, LogoutServlet, DashboardServlet, CustomerServlet, AutomationServlet, CommandSearchServlet, SettingsServlet, CustomerAuthServlet, CustomerPortalServlet)
    â”‚   â”‚   â”œâ”€â”€ dao/          (AdminUserDAO*, CustomerDAO*, ActivityLogDAO*, AppSettingsDAO*, AutomationDAO*, DataAccessException)
    â”‚   â”‚   â”œâ”€â”€ filter/       (AuthFilter, CsrfFilter)
    â”‚   â”‚   â”œâ”€â”€ model/        (AdminUser, Customer, CustomerFilter, DashboardStats, ActivityLog, AutomationRule, AutomationRun, CsvImportRow, CsvImportPreview, GrowthPoint, PagedResult)
    â”‚   â”‚   â”œâ”€â”€ service/      (AuthService*, CustomerService*, CustomerPortalService*, AutomationService*, SettingsService*, ServiceException)
    â”‚   â”‚   â””â”€â”€ util/         (ConfigManager, DBConnectionUtil, DatabaseInitializer, AutomationSchedulerListener, PasswordUtil, ValidationUtil)
    â”‚   â”œâ”€â”€ resources/
    â”‚   â”‚   â”œâ”€â”€ db.properties.template
    â”‚   â”‚   â””â”€â”€ db/init.sql
    â”‚   â””â”€â”€ webapp/
    â”‚       â”œâ”€â”€ index.jsp
    â”‚       â”œâ”€â”€ assets/       (css/nexora.css, js/nexora.js, images/nexora-logo.svg)
    â”‚       â””â”€â”€ WEB-INF/
    â”‚           â”œâ”€â”€ web.xml
    â”‚           â””â”€â”€ views/    (auth/login.jsp, dashboard.jsp, automations.jsp, settings.jsp, customers/*, customer/*, layout/*, error/*)
    â””â”€â”€ test/
        â””â”€â”€ java/com/nexora/crm/
            â”œâ”€â”€ service/      (AuthServiceImplTest, AutomationServiceImplTest, CustomerPortalServiceImplTest, CustomerServiceImplTest)
            â””â”€â”€ util/         (PasswordUtilTest, ValidationUtilTest)
```

---

## Prerequisites & Setup

For local source development and building:
- **Java 17** (Eclipse Temurin JDK 17 recommended)
- **Apache Maven 3.8+** (`3.10.3` verified)
- **Apache Tomcat 10.1** (Jakarta EE 10 compatible)
- **MySQL 8.0** (standalone service or local instance via `scripts\start-dev-mysql.bat`)

### Build WAR from Command Line

1. Copy `src/main/resources/db.properties.template` to `src/main/resources/db.properties` and configure your local database credentials.
2. Copy `scripts\env.bat.template` to `scripts\env.bat` and set local `JAVA_HOME`, `MAVEN_HOME`, `TOMCAT_HOME`, and `MYSQL_BIN` paths if deploying via batch scripts.
3. Build and test with Maven:

```cmd
mvn clean package
```

Or run the automated Windows setup script:

```cmd
scripts\setup-windows.bat
```

The deployable archive is generated at `target\nexora-crm.war`.

---

## Configuration

`ConfigManager` resolves settings in the following priority order:
1. Environment variables prefixed with `NEXORA_` (e.g., `NEXORA_DB_HOST`, `NEXORA_DB_PORT`, `NEXORA_DB_NAME`, `NEXORA_DB_USERNAME`, `NEXORA_DB_PASSWORD`, `NEXORA_DB_AUTO_INIT`).
2. JVM system properties prefixed with `-Dnexora.` (or `-Dnexora.config=<external-properties-path>`).
3. Local configuration file `src/main/resources/db.properties` (created from the template; do not commit).

For local development, copy `src/main/resources/db.properties.template` to `src/main/resources/db.properties` and configure your own database host, port, database name, username, and password. Never commit the local `db.properties` file.

---

## Database Schema & Migrations

`DatabaseInitializer` runs automatically during Tomcat startup (`@WebListener`) when `db.auto.init=true`:
1. Creates database `nexora_crm` (`utf8mb4` / `utf8mb4_unicode_ci`) if it does not exist.
2. Executes `src/main/resources/db/init.sql` (`CREATE TABLE IF NOT EXISTS` for `admins`, `customers`, `activity_logs`, `app_settings`, `automation_rules`, and `automation_runs`).
3. Performs non-destructive `INFORMATION_SCHEMA` column and index migrations (`customers.password_hash`, `customers.segment`, `idx_customers_segment`, `customers.last_login_at`, `idx_customers_mobile`) without touching existing data.
4. Seeds default `app_settings` and `automation_rules` (`INSERT IGNORE`), and creates the initial administrator account only when `admins` is empty, using locally configured credentials. **Zero sample or demo customers are created.**

To apply the schema manually to an existing MySQL 8.0 server:

```cmd
mysql -u root -p < sql\nexora_crm.sql
```

---

## Eclipse IDE Deployment

1. **Import Project**: In *Eclipse IDE for Enterprise Java and Web Developers*, choose **File â†’ Import â†’ Maven â†’ Existing Maven Projects** and select this project root folder.
2. **Update Project**: Right-click the project â†’ **Maven â†’ Update Project**.
3. **Start MySQL**: Start the MySQL instance configured in your local database settings. For the bundled development instance, run:
   ```cmd
   scripts\start-dev-mysql.bat
   ```
   To stop it cleanly later:
   ```cmd
   scripts\stop-dev-mysql.bat
   ```
4. **Run on Server**: Configure an **Apache Tomcat v10.1** server runtime using **Java 17**, add `nexora-crm`, right-click the project â†’ **Run As â†’ Run on Server**.
5. **Access Portals**:
   - Admin Sign In: `http://localhost:8080/nexora-crm/login` *(authenticates by exact `username`, not email; change the initial administrator password immediately under **Settings & Profile**)*
   - Customer Sign In: `http://localhost:8080/nexora-crm/customer/login`
   - Customer Self-Registration: `http://localhost:8080/nexora-crm/register`

To launch or stop standalone Tomcat manually via scripts:

```cmd
scripts\start-nexora.bat
scripts\stop-nexora.bat
```

---

## Portable Windows Distribution

The repository includes an automated Windows packager that bundles a stripped **Java 17 JRE (`jlink`)**, **Apache Tomcat 10.1**, **MySQL 8.0 Community Server**, and `nexora-crm.war` so end users need **no pre-installed Java, Maven, Tomcat, or MySQL**.

### Build the Portable ZIP

```powershell
mvn clean package
powershell -ExecutionPolicy Bypass -File scripts\build-portable-bundle.ps1
```

Output archive: `dist\NEXORA-CRM-Portable-Windows.zip` (includes `START-NEXORA.bat`, `STOP-NEXORA.bat`, `README-PORTABLE.txt`, `HANDOVER-GUIDE.md`, `THIRD-PARTY-LICENSES.txt`, and `nexora_crm.sql`).

### Run on Any 64-bit Windows 10/11 Computer

1. Extract `NEXORA-CRM-Portable-Windows.zip` to a writable directory (for example, `C:\NEXORA-CRM`).
2. Double-click `START-NEXORA.bat`.
   - Initializes a clean local MySQL 8.0 data directory on first launch, automatically selects available ports when the default ports are busy, starts Tomcat 10.1, initializes `nexora_crm`, and opens the browser.
3. Double-click `STOP-NEXORA.bat` to stop Tomcat and MySQL cleanly.

---

## Security Architecture

- **Password Hashing**: Salted `PBKDF2WithHmacSHA256` (`65,536` iterations, 16-byte `SecureRandom` salt, 256-bit key) verified in constant time with `MessageDigest.isEqual`.
- **Session Hardening**: Session fixation mitigation via `req.changeSessionId()` on Admin and Customer login; `Cache-Control: no-store, no-cache, must-revalidate, max-age=0`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, and `Referrer-Policy: strict-origin-when-cross-origin`.
- **CSRF Protection**: `CsrfFilter` enforces a cryptographically random 256-bit per-session synchronizer token (`_csrf` parameter or `X-CSRF-Token` header) on all `POST` requests.
- **Role-Based Authorization**: `AuthFilter` strictly separates Admin and Customer sessions (`403 Forbidden` if a Customer requests Admin pages or `/api/search`), and re-verifies `ACTIVE` status in MySQL on every Customer portal request.
- **SQL Injection Prevention**: 100% parameterized `PreparedStatement` queries across all DAOs.

---

## Testing & Verification

### Unit Tests (Maven Surefire / JUnit 4)

Run the unit test suite (`16` tests across `6` test classes covering Auth, Automations & Scheduler concurrency, Customer lifecycle/CSV import/bulk status, Customer Portal isolation, Password hashing, and Validation/CSV/JSON helpers):

```cmd
mvn test
```

Additional functional, security, multi-viewport responsive, and handover details are documented in [docs/HANDOVER-GUIDE.md](docs/HANDOVER-GUIDE.md).

---

## Troubleshooting

- **`Communications link failure` or `Access denied` on localhost**: Confirm MySQL is running and that its host, port, database name, and credentials match your local `db.properties` configuration.
- **Admin login fails with email address**: Admin authentication (`AdminUserDAOImpl.findByUsername`) matches exact `username` (e.g., `admin`), not `email`.
- **Port conflict in portable mode**: `START-NEXORA.bat` automatically detects and records available ports in `config\runtime.env` (`MYSQL_PORT`, `HTTP_PORT`, `SHUTDOWN_PORT`).
- **Database or Tomcat startup diagnostics**: Inspect Tomcat logs under `logs\` (`catalina.*.log`) and MySQL error logs under `mysql\mysql-error.log`.

---

## Third-Party Licensing & Ownership

- **Project Owner & Copyright**: **&copy; 2026 Kallu Vaishnavi. All Rights Reserved.**
- **Third-Party Components**: Bundled runtimes and dependencies (Eclipse Temurin OpenJDK 17 under `GPLv2 + Classpath Exception`, Apache Tomcat 10.1 under `Apache License 2.0`, MySQL 8.0 Community Server & Connector/J under `GNU GPLv2`, JSTL 3.0 under `EPL-2.0 / GPLv2`, and JUnit 4 under `EPL-1.0`) are documented in [THIRD-PARTY-LICENSES.txt](THIRD-PARTY-LICENSES.txt).
