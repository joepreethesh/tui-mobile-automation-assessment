package com.ui.automation.utils;

import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigReader {

    private static final Logger LOGGER = LogManager.getLogger(ConfigReader.class);
    private static final Properties PROPERTIES = new Properties();

    static {
        LOGGER.info("Loading framework configuration");
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config/config.properties")) {
            if (in == null) throw new IllegalStateException("Missing config/config.properties");
            PROPERTIES.load(in);
        } catch (Exception e) {
            LOGGER.error("Failed to load framework configuration", e);
            throw new ExceptionInInitializerError(e);
        }
    }

    public static String get(String key) {
        String override = System.getProperty(key);
        if (override != null && !override.isBlank()) {
            LOGGER.debug("Using system property override for key: {}", key);
            return override.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            LOGGER.error("Missing configuration key: {}", key);
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        LOGGER.debug("Using configuration file property for key: {}", key);
        return value.trim();
    }

    public static boolean getBoolean(String key) {
        String value = get(key);
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Invalid boolean value for configuration key: " + key);
    }

    public static int getInt(String key) {
        String value = get(key);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid integer value for configuration key: " + key, e);
        }
    }
}
