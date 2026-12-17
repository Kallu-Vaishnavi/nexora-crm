package com.nexora.crm.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database and application configuration from classpath db.properties,
 * with optional override from -Dnexora.config=<path> or environment variables.
 */
public final class ConfigManager {

    private static final String DEFAULT_PROPERTIES = "/db.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        load();
    }

    private ConfigManager() {
    }

    private static synchronized void load() {
        try (InputStream is = ConfigManager.class.getResourceAsStream(DEFAULT_PROPERTIES)) {
            if (is != null) {
                PROPERTIES.load(is);
            }
        } catch (IOException e) {
            System.err.println("[NEXORA CRM] Failed to load classpath db.properties: " + e.getMessage());
        }

        String externalPath = System.getProperty("nexora.config");
        if (externalPath != null && !externalPath.isBlank()) {
            try (InputStream fis = new FileInputStream(externalPath.trim())) {
                PROPERTIES.load(fis);
            } catch (IOException e) {
                System.err.println("[NEXORA CRM] Failed to load external config '" + externalPath + "': " + e.getMessage());
            }
        }
    }

    public static String get(String key, String defaultValue) {
        String envKey = "NEXORA_" + key.toUpperCase().replace('.', '_');
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty("nexora." + key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = PROPERTIES.getProperty(key);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key, null);
        if (val == null) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(val) || "1".equals(val) || "yes".equalsIgnoreCase(val);
    }
}
