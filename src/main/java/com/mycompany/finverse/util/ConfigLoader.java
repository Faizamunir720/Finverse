package com.mycompany.finverse.util;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads finverse.properties and exposes the fig-inspired UI palette.
 */
public final class ConfigLoader {
    private static final Logger log = LoggerFactory.getLogger(ConfigLoader.class);
    private static final Properties PROPS = new Properties();

    // Fig palette (from project mood board)
    public static final Color MOSS = Color.decode("#7f8330");
    public static final Color MOSS_DARK = Color.decode("#5f6324");
    public static final Color BLOOD = Color.decode("#5e1104");
    public static final Color CHAMPAGNE = Color.decode("#f3d8ce");
    public static final Color TAN = Color.decode("#d1c791");
    public static final Color CREAM = Color.decode("#faf6f0");
    public static final Color SEED_BROWN = Color.decode("#3a1a0c");
    public static final Color LIME = Color.decode("#a8b84a");
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = Color.decode("#2a1f14");

    static {
        try (InputStream in = ConfigLoader.class.getClassLoader()
                .getResourceAsStream("finverse.properties")) {
            if (in != null) {
                PROPS.load(in);
            } else {
                log.warn("finverse.properties not found — using defaults");
            }
        } catch (IOException e) {
            log.error("Failed to load config", e);
        }
    }

    private ConfigLoader() {}

    public static String get(String key, String defaultValue) {
        return PROPS.getProperty(key, defaultValue);
    }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(PROPS.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static String dbUrl() {
        return get("db.url", "jdbc:h2:./data/finverse;AUTO_SERVER=TRUE");
    }

    public static String dbUser() {
        return get("db.user", "sa");
    }

    public static String dbPassword() {
        return get("db.password", "");
    }

    public static String appTitle() {
        return get("app.title", "Finverse — Paper Trading Lab");
    }

    public static String ollamaUrl() {
        return get("ollama.url", "http://localhost:11434/api/generate");
    }

    public static String ollamaModel() {
        return get("ollama.model", "llama3.2:3b");
    }

    public static String yahooBase() {
        return get("market.yahoo.base", "https://query1.finance.yahoo.com/v8/finance/chart/");
    }

    public static int marketPollSeconds() {
        return getInt("market.poll.seconds", 5);
    }

    public static String defaultMarketMode() {
        return get("market.default.mode", "SIMULATED");
    }
}
