package com.orangehrm.automation.configuration;

import com.orangehrm.automation.constants.FrameworkConstants;
import com.orangehrm.automation.enums.Browser;
import com.orangehrm.automation.enums.EnvironmentType;
import com.orangehrm.automation.exceptions.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Single source of truth for framework configuration. No other class should
 * read a {@code .properties} file or call {@code System.getProperty} directly
 * for a config value — everything routes through {@link #getInstance()}.
 *
 * <p><b>Precedence (highest to lowest):</b>
 * <ol>
 *     <li>A {@code -Dkey=value} JVM system property, always wins — this is what
 *         lets a CI job override a single value (e.g. {@code -Dbrowser=firefox})
 *         without editing any file.</li>
 *     <li>{@code config-<env>.properties} — environment-specific overrides.</li>
 *     <li>{@code config.properties} — shared defaults across every environment.</li>
 * </ol>
 *
 * <p><b>Why Singleton:</b> the properties files are read from disk/classpath
 * once and cached; without a single shared instance, every page object or
 * utility that needed a config value would re-parse the files itself, wasting
 * I/O and risking the layers being merged inconsistently.
 *
 * <p><b>Why the holder idiom instead of {@code synchronized}
 * double-checked locking:</b> the JVM guarantees a class's static initializer
 * runs exactly once, and only when the class is first referenced — so
 * {@code Holder.INSTANCE} is created lazily (only when {@link #getInstance()}
 * is first called) and is thread-safe with zero synchronization overhead,
 * unlike a {@code synchronized} getter which pays a lock-acquisition cost on
 * every call.
 */
public final class ConfigManager {

    private static final Logger logger = LogManager.getLogger(ConfigManager.class);

    private final Properties properties = new Properties();
    private final EnvironmentType environment;

    private ConfigManager() {
        String rawEnv = System.getProperty("env", "dev");
        this.environment = EnvironmentType.fromString(rawEnv);

        loadPropertiesFile(FrameworkConstants.DEFAULT_CONFIG_FILE);
        loadPropertiesFile(FrameworkConstants.CONFIG_CLASSPATH_DIR + "config-" + environment.toProfileId() + ".properties");

        logger.info("ConfigManager initialized for environment [{}]", environment);
    }

    private static final class Holder {
        private static final ConfigManager INSTANCE = new ConfigManager();
    }

    public static ConfigManager getInstance() {
        return Holder.INSTANCE;
    }

    private void loadPropertiesFile(String classpathLocation) {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(classpathLocation)) {
            if (inputStream == null) {
                throw new ConfigurationException("Configuration file not found on classpath: " + classpathLocation);
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new ConfigurationException("Failed to read configuration file: " + classpathLocation, e);
        }
    }

    // ── Generic accessors ──────────────────────────────────────────────────

    /**
     * Returns the value for {@code key}, honoring the system-property override.
     *
     * @throws ConfigurationException if the key is not defined anywhere
     */
    public String get(String key) {
        String value = resolve(key);
        if (value == null) {
            throw new ConfigurationException("Missing required configuration key: " + key);
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        String value = resolve(key);
        return value != null ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = resolve(key);
        return value != null ? Integer.parseInt(value.trim()) : defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = resolve(key);
        return value != null ? Boolean.parseBoolean(value.trim()) : defaultValue;
    }

    private String resolve(String key) {
        String systemOverride = System.getProperty(key);
        if (systemOverride != null && !systemOverride.isBlank()) {
            return systemOverride;
        }
        return properties.getProperty(key);
    }

    // ── Typed, intention-revealing convenience accessors ───────────────────

    public EnvironmentType getEnvironment() {
        return environment;
    }

    public Browser getBrowser() {
        return Browser.fromString(get("browser", "chrome"));
    }

    public boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public boolean isIncognito() {
        return getBoolean("incognito", true);
    }

    public boolean shouldMaximizeWindow() {
        return getBoolean("maximize.window", true);
    }

    public String getAppUrl() {
        return get("app.url");
    }

    public String getApiBaseUrl() {
        return get("api.base.url");
    }

    public String getAdminUsername() {
        return get("admin.username");
    }

    public String getAdminPassword() {
        return get("admin.password");
    }

    public int getImplicitWaitSeconds() {
        return getInt("implicit.wait", FrameworkConstants.DEFAULT_IMPLICIT_WAIT_SECONDS);
    }

    public int getExplicitWaitSeconds() {
        return getInt("explicit.wait", FrameworkConstants.DEFAULT_EXPLICIT_WAIT_SECONDS);
    }

    public int getPageLoadTimeoutSeconds() {
        return getInt("page.load.timeout", FrameworkConstants.DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS);
    }

    public int getFluentWaitTimeoutSeconds() {
        return getInt("fluent.wait.timeout", 15);
    }

    public int getFluentWaitPollingSeconds() {
        return getInt("fluent.wait.polling", 2);
    }

    public int getRetryCount() {
        return getInt("retry.count", FrameworkConstants.DEFAULT_RETRY_COUNT);
    }

    public int getThreadCount() {
        return getInt("thread.count", 3);
    }

    public String getDownloadDir() {
        return get("download.dir", FrameworkConstants.DOWNLOAD_DIR);
    }

    public String getDbUrl() {
        return get("db.url");
    }

    public String getDbUsername() {
        return get("db.username");
    }

    public String getDbPassword() {
        return get("db.password");
    }

    public String getDbDriver() {
        return get("db.driver");
    }
}
