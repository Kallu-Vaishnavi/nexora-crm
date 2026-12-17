package com.nexora.crm.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection factory for MySQL 8.0.
 */
public final class DBConnectionUtil {

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found on classpath: " + DRIVER_CLASS, e);
        }
    }

    private DBConnectionUtil() {
    }

    public static String getHost() {
        return ConfigManager.get("db.host", "localhost");
    }

    public static String getPort() {
        return ConfigManager.get("db.port", "3306");
    }

    public static String getDatabaseName() {
        return ConfigManager.get("db.name", "nexora_crm");
    }

    public static String getUsername() {
        return ConfigManager.get("db.username", "root");
    }

    public static String getPassword() {
        return ConfigManager.get("db.password", "");
    }

    public static String getJdbcUrl() {
        String explicitUrl = ConfigManager.get("db.url", null);
        if (explicitUrl != null && !explicitUrl.isBlank()) {
            return explicitUrl;
        }
        return String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8",
                getHost(), getPort(), getDatabaseName()
        );
    }

    public static String getServerJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8",
                getHost(), getPort()
        );
    }

    /**
     * Opens a new JDBC connection to the configured nexora_crm database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), getUsername(), getPassword());
    }

    /**
     * Opens a connection to the MySQL server without selecting a schema (used during auto-init).
     */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(getServerJdbcUrl(), getUsername(), getPassword());
    }

    /**
     * Tests database connectivity and returns null if healthy, or an error description otherwise.
     */
    public static String testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && conn.isValid(3)) {
                return null;
            }
            return "Database connection validation failed.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
