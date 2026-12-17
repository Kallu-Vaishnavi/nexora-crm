package com.nexora.crm.util;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Enumeration;
import java.util.stream.Collectors;

/**
 * Automatically initializes and non-destructively migrates the MySQL database schema,
 * configured administrator account (only if none exist), and application settings on startup.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    public static final String DB_INIT_ERROR_ATTR = "nexoraDbInitError";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        if (!ConfigManager.getBoolean("db.auto.init", true)) {
            return;
        }

        Exception lastError = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                ensureDatabaseExists();
                try (Connection conn = DBConnectionUtil.getConnection()) {
                    executeInitSchema(conn);
                    migrateExistingSchema(conn);
                    initializeConfiguredAdmin(conn);
                    initializeDefaultSettings(conn);
                }
                ctx.removeAttribute(DB_INIT_ERROR_ATTR);
                System.out.println("[NEXORA CRM] Database initialized successfully (" + DBConnectionUtil.getDatabaseName() + ").");
                return;
            } catch (Exception e) {
                lastError = e;
                if (attempt < 3) {
                    try {
                        Thread.sleep(1000L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        String message = "Database initialization warning: " + (lastError != null ? lastError.getMessage() : "Unknown error");
        ctx.setAttribute(DB_INIT_ERROR_ATTR, message);
        System.err.println("[NEXORA CRM] " + message);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == cl) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    System.err.println("[NEXORA CRM] Error deregistering JDBC driver: " + e.getMessage());
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private void ensureDatabaseExists() throws SQLException {
        String dbName = DBConnectionUtil.getDatabaseName().replaceAll("[^A-Za-z0-9_]", "");
        try (Connection serverConn = DBConnectionUtil.getServerConnection();
             Statement stmt = serverConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    private void executeInitSchema(Connection conn) throws IOException, SQLException {
        String sql;
        try (InputStream is = DatabaseInitializer.class.getResourceAsStream("/db/init.sql")) {
            if (is == null) {
                throw new IOException("Classpath resource /db/init.sql not found.");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                sql = reader.lines()
                        .filter(line -> !line.trim().startsWith("--"))
                        .collect(Collectors.joining("\n"));
            }
        }

        for (String statement : sql.split(";")) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    /**
     * Safely upgrades pre-existing databases without altering or deleting existing records.
     */
    private void migrateExistingSchema(Connection conn) throws SQLException {
        String dbName = DBConnectionUtil.getDatabaseName();
        if (!columnExists(conn, dbName, "customers", "password_hash")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE customers ADD COLUMN password_hash VARCHAR(255) NULL AFTER email");
            }
        }
        if (!columnExists(conn, dbName, "customers", "segment")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE customers ADD COLUMN segment VARCHAR(30) NOT NULL DEFAULT 'STANDARD' AFTER company");
            }
        }
        if (!indexExists(conn, dbName, "customers", "idx_customers_segment")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE customers ADD INDEX idx_customers_segment (segment)");
            }
        }
        if (!columnExists(conn, dbName, "customers", "last_login_at")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE customers ADD COLUMN last_login_at TIMESTAMP NULL AFTER notes");
            }
        }
        if (!indexExists(conn, dbName, "customers", "idx_customers_mobile")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE customers ADD INDEX idx_customers_mobile (mobile)");
            }
        }
    }

    private boolean columnExists(Connection conn, String schema, String table, String column) throws SQLException {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schema);
            ps.setString(2, table);
            ps.setString(3, column);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean indexExists(Connection conn, String schema, String table, String indexName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND INDEX_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schema);
            ps.setString(2, table);
            ps.setString(3, indexName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Inserts the initial configured administrator account only when no admin exists yet.
     */
    private void initializeConfiguredAdmin(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM admins";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String username = ConfigManager.get("admin.username", "admin");
        String fullName = ConfigManager.get("admin.full_name", "NEXORA Administrator");
        String email = ConfigManager.get("admin.email", "admin@nexoracrm.com");
        String password = ConfigManager.get("admin.password", "Admin@123");

        String insertSql = "INSERT INTO admins (username, full_name, email, password_hash, role, active) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, PasswordUtil.hashPassword(password));
            ps.setString(5, "ADMIN");
            ps.setBoolean(6, true);
            ps.executeUpdate();
        }
    }

    private void initializeDefaultSettings(Connection conn) throws SQLException {
        String[][] defaults = {
                {"company_name", "NEXORA CRM"},
                {"support_email", "support@nexoracrm.com"},
                {"allow_customer_registration", "true"},
                {"default_page_size", "8"},
                {"dashboard_widgets", "kpis,analytics,segments,recent,activity,viewed"}
        };
        String sql = "INSERT IGNORE INTO app_settings (setting_key, setting_value) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] row : defaults) {
                ps.setString(1, row[0]);
                ps.setString(2, row[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
        initializeDefaultAutomationRules(conn);
    }

    private void initializeDefaultAutomationRules(Connection conn) throws SQLException {
        Object[][] rules = {
                {"AUTO_SEGMENT_BUSINESS", "Auto-Segment Business Accounts",
                        "Categorizes new customers with enterprise or company domain keywords into ENTERPRISE or SMB segments.",
                        "CUSTOMER_CREATED", "company_present AND segment == STANDARD", "AUTO_SEGMENT", 1},
                {"WELCOME_REGISTRATION_AUDIT", "Customer Registration Notification",
                        "Logs an onboarding audit event and compliance trace whenever a customer completes self-registration.",
                        "CUSTOMER_REGISTERED", "portal_enabled == true", "LOG_NOTIFICATION", 1},
                {"STATUS_TRANSITION_GUARD", "Status Transition Compliance Log",
                        "Records automated audit trail entries whenever an account transitions between ACTIVE and INACTIVE.",
                        "STATUS_CHANGED", "status IN (ACTIVE, INACTIVE)", "LOG_NOTIFICATION", 1},
                {"INACTIVE_ACCOUNT_SCAN", "Inactive Account Identification",
                        "Scans directory records for INACTIVE accounts and compiles an actionable re-engagement summary.",
                        "MANUAL_SCHEDULED", "status == INACTIVE", "FLAG_INACTIVE", 1},
                {"PORTFOLIO_SUMMARY_REPORT", "Scheduled Portfolio Health Report",
                        "Computes live database retention, portal adoption, and segment breakdown metrics.",
                        "MANUAL_SCHEDULED", "all_customers", "PORTFOLIO_REPORT", 1}
        };
        String sql = "INSERT IGNORE INTO automation_rules "
                + "(rule_key, name, description, trigger_type, condition_expr, action_type, enabled) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rules) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, (String) r[5]);
                ps.setInt(7, (Integer) r[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
