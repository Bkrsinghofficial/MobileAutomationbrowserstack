package com.company.project.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Singleton utility for reading config.properties.
 *
 * <p>Properties can be overridden by JVM system properties
 * (e.g., -Dplatform=ios) allowing Maven profile injection.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "config.properties";

    static {
        loadProperties();
    }

    private ConfigReader() {
        // Utility class - prevent instantiation
    }

    private static void loadProperties() {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new RuntimeException("Configuration file not found in classpath: " + CONFIG_FILE);
            }
            properties.load(input);
            log.info("Configuration loaded from: {}", CONFIG_FILE);
        } catch (IOException e) {
            log.error("Failed to load configuration: {}", CONFIG_FILE, e);
            throw new RuntimeException("Cannot load configuration file: " + CONFIG_FILE, e);
        }
    }

    /**
     * Returns the property value. JVM system properties take precedence over file values.
     *
     * @param key property key
     * @return property value
     * @throws RuntimeException if key is not found in file or system properties
     */
    public static String get(String key) {
        // System properties (Maven -D flags) take precedence
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            log.debug("System property override for '{}': {}", key, systemValue);
            return systemValue;
        }
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Property not found: '" + key + "' in " + CONFIG_FILE);
        }
        return value.trim();
    }

    /**
     * Returns the property value with a fallback default.
     *
     * @param key          property key
     * @param defaultValue default to return if key is missing
     * @return property value or defaultValue
     */
    public static String getOrDefault(String key, String defaultValue) {
        try {
            return get(key);
        } catch (RuntimeException e) {
            log.debug("Property '{}' not found, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Convenience method - parses property as int.
     */
    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Convenience method - parses property as long.
     */
    public static long getLong(String key, long defaultValue) {
        try {
            return Long.parseLong(get(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Convenience method - parses property as boolean.
     */
    public static boolean getBool(String key, boolean defaultValue) {
        try {
            return Boolean.parseBoolean(get(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
