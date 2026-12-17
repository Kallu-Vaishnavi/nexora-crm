# NEXORA CRM â€” Production Handover & Operations Guide

> &copy; 2026 Kallu Vaishnavi. All Rights Reserved.

## 1. Project Overview
NEXORA CRM is a dual-portal Customer Relationship Management system engineered for both **workspace administrators** and **self-service customers**, featuring real-time MySQL 8.0 analytics, customer segmentation, validated CSV batch import, rule-based CRM automations, and an Apple-inspired Liquid Glass Light/Dark web interface.

## 2. Architecture Documentation
The application implements a strict layered **MVC architecture**:
- **Filter Layer (`com.nexora.crm.filter`)**: `AuthFilter` enforces session authentication, static asset bypass, live customer `ACTIVE` checks, and role-based URL isolation; `CsrfFilter` enforces per-session CSRF tokens (`_csrf` / `X-CSRF-Token`) across every `POST` route.
- **Controller Layer (`com.nexora.crm.controller`)**: Thin Jakarta Servlets (`BaseServlet`, `LoginServlet`, `LogoutServlet`, `DashboardServlet`, `CustomerServlet`, `AutomationServlet`, `CommandSearchServlet`, `SettingsServlet`, `CustomerAuthServlet`, `CustomerPortalServlet`) forward cleanly to views under `/WEB-INF/views/` using Post-Redirect-Get flash feedback.
- **Service Layer (`com.nexora.crm.service`)**: Business logic, validation, password hashing delegation, CSV import preview/commit, and automation trigger dispatch (`AuthServiceImpl`, `CustomerServiceImpl`, `CustomerPortalServiceImpl`, `AutomationServiceImpl`, `SettingsServiceImpl`).
- **DAO Layer (`com.nexora.crm.dao`)**: Parameterized JDBC queries (`PreparedStatement`), batch transactions, and row mapping (`AdminUserDAOImpl`, `CustomerDAOImpl`, `ActivityLogDAOImpl`, `AppSettingsDAOImpl`, `AutomationDAOImpl`).
- **Model & Utility Layers (`com.nexora.crm.model`, `com.nexora.crm.util`)**: Plain Java domain objects, configuration loader (`ConfigManager`), connection utility (`DBConnectionUtil`), non-destructive bootstrapper (`DatabaseInitializer`), recurring scheduler (`AutomationSchedulerListener`), PBKDF2 hashing (`PasswordUtil`), and validation (`ValidationUtil`).

## 3. Technology Stack
- **Language & Web APIs**: Java 17, Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0
- **Build & Packaging**: Apache Maven (`maven-war-plugin`), Windows portable bundler (`jlink` + PowerShell)
- **Database**: MySQL 8.0 + `mysql-connector-j` 8.4.0 via pure JDBC
- **Server**: Apache Tomcat 10.1.63
- **Frontend**: Semantic HTML5, modular CSS3 Liquid Glass tokens (`nexora.css`), vanilla ES6 JavaScript (`nexora.js`)
- **Testing**: JUnit 4 (unit/service/utility), Python integration tests, Microsoft Edge CDP visual/console QA

## 4. Feature Documentation
- **Admin Dashboard (`/dashboard`)**: Personalized greeting, `7D`/`14D`/`30D` date-range switching, previous-period delta KPIs, interactive Registration Growth bar chart with hover tooltips, Retention & Portal Adoption bars, Segment cards, Recently Viewed session shortcuts, customizable persisted widget layout (`/dashboard/widgets`), and Recent Activity feed.
- **Customer Lifecycle (`/customers/*`)**: Search (`q`), Status pills (`ALL`/`ACTIVE`/`INACTIVE`), Segment filter (`ENTERPRISE`/`VIP`/`SMB`/`STANDARD`), multi-column sorting, configurable pagination, bulk status selection (`/customers/bulk-status`), CSV export (`/customers/export`), and validated drag-and-drop CSV import with duplicate detection (`/customers/import`).
- **Customer Self-Service Portal (`/customer/*`, `/register`)**: Isolated registration & login, overview metrics, editable contact profile, password security update with live strength meter, and real-time account status lockouts.
- **Global Command Palette (`Ctrl+K`)**: Role-scoped overlay backed by `/api/search` (Admin) and quick navigation + theme switcher across portals.

## 5. Admin Instructions
1. Open `/login` and sign in with the configured administrator credentials.
2. Immediately review **Settings & Profile** (`/settings`) to update your display name, email, password, workspace name, support email, registration toggle, and default table size.
3. Manage customers from `/customers`, categorize accounts by segment, use checkboxes for bulk activation/deactivation, or batch-import validated lists via `/customers/import`.
4. Configure and run workflows under `/automations`.

## 6. Customer Instructions
1. Register at `/register` (if enabled by the administrator) or sign in at `/customer/login` using credentials provisioned by an admin.
2. Review account status, customer code (`NX-XXXX`), and recent account activity on `/customer/dashboard`.
3. Update contact info or change password on `/customer/profile`.

## 7. Automation Documentation
Five database-persisted rule definitions are initialized in `automation_rules` (with zero sample customer records):
1. `AUTO_SEGMENT_BUSINESS` (`CUSTOMER_CREATED` / manual batch): Classifies new accounts with company metadata into `ENTERPRISE` or `SMB`.
2. `WELCOME_REGISTRATION_AUDIT` (`CUSTOMER_REGISTERED`): Logs onboarding notification runs on self-registration.
3. `STATUS_TRANSITION_GUARD` (`STATUS_CHANGED`): Records compliance audit runs on individual or bulk status changes.
4. `INACTIVE_ACCOUNT_SCAN` (`MANUAL_SCHEDULED`): Identifies all `INACTIVE` customer accounts and summarizes codes.
5. `PORTFOLIO_SUMMARY_REPORT` (`MANUAL_SCHEDULED`): Computes live active retention %, portal adoption %, and segment counts.

Recurring `MANUAL_SCHEDULED` execution is managed safely by `AutomationSchedulerListener` (24-hour interval, `AtomicBoolean` single-flight guard preventing duplicate runs, and persisted `SUCCESS`/`FAILED`/`SKIPPED` outcomes in `automation_runs`).

## 8. Database Documentation
Schema script: [sql/nexora_crm.sql](sql/nexora_crm.sql) and [src/main/resources/db/init.sql](src/main/resources/db/init.sql).
- `admins`: Administrator credentials and login timestamps.
- `customers`: Unique `customer_code`, contact fields, `segment`, `status` (`ACTIVE`/`INACTIVE`), optional `password_hash`, and timestamps.
- `activity_logs`: Foreign-keyed audit trail for Admin, Customer, and System actions.
- `app_settings`: Persisted workspace, registration, pagination, and dashboard widget settings.
- `automation_rules` & `automation_runs`: Rule definitions and execution audit history.

## 9. Installation Instructions
- **Developer Setup**: Import the Maven project into Eclipse Enterprise Java & Web Developers, ensure MySQL 8.0 is running on the host/port configured in `src/main/resources/db.properties` (`127.0.0.1:3307` for local Eclipse development), run `mvn clean package`, and deploy to Tomcat 10.1.
- **Standalone Portable Setup**: Extract `NEXORA-CRM-Portable-Windows.zip` to a writable directory such as `C:\nexora-crm-portable`.

## 10. Startup & Shutdown Instructions
- **Portable Edition**: Double-click `START-NEXORA.bat` to initialize/start bundled MySQL 8.0 and Tomcat 10.1 and open the browser automatically. Double-click `STOP-NEXORA.bat` to shut down both cleanly.
- **Developer Edition**: Run `scripts\start-nexora.bat` / Eclipse `Run on Server`, and `scripts\stop-nexora.bat` to stop.

## 11. Security Documentation
- `PBKDF2WithHmacSHA256` (65,536 iterations, per-user random salt) for Admin and Customer passwords.
- `AuthFilter` enforces HTTPS/session checks, `Cache-Control: no-store`, session invalidation on login, live DB active check on Customer requests, and `403` isolation between Admin (`/dashboard`, `/customers`, `/automations`, `/api/search`, `/settings`) and Customer routes.
- `CsrfFilter` verifies `_csrf` parameters or `X-CSRF-Token` headers on all `POST` requests.
- 100% parameterized JDBC `PreparedStatement` queries prevent SQL injection.

## 12. Testing Report
- **JUnit 4 Suite (`mvn test`)**: 16 tests passing (Auth, Automation & Scheduler, Customer CRUD/Bulk/CSV Import, Customer Portal isolation, Password hashing, Validation/JSON/CSV helpers).
- **Live Functional & Security Verification**: Full-stack HTTP tests (`40` core checks + `13` new automation/CSV/bulk/search checks + `13` copyright checks + `14` clean fresh-DB portable ZIP checks).
- **Browser Visual & Console QA**: Verified across 8 responsive widths (`1920`, `1440`, `1280`, `1024`, `768`, `430`, `390`, `360px`) in Light and Dark modes with `0` horizontal overflow and `0` JavaScript errors.

## 13. Troubleshooting Guide
- **Access Denied / Connection Refused to MySQL**: Verify `src/main/resources/db.properties` matches your MySQL port/host/user/password (e.g., `127.0.0.1:3307`, `root`). In the portable edition, inspect `mysql\mysql-error.log`.
- **Port 8080 or 3307 Busy**: Portable `START-NEXORA.bat` automatically picks the next free port (`config\runtime.env`) and launches the correct browser URL.
- **Stale UI in Eclipse**: Run Project Clean / Publish in Eclipse or clear Tomcat `work\Catalina\localhost\nexora-crm`.

## 14. Third-Party Licensing Information
See [THIRD-PARTY-LICENSES.txt](THIRD-PARTY-LICENSES.txt) and bundled `mysql\LICENSE` / `jre\legal\` / `tomcat\LICENSE`.

## 15. Copyright Notice
&copy; 2026 Kallu Vaishnavi. All Rights Reserved.
