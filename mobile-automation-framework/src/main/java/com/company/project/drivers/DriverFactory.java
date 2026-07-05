package com.company.project.drivers;

import com.company.project.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * DriverFactory - Thread-safe Appium Driver initialization for BrowserStack.
 *
 * <p>Supports Android (UiAutomator2) and iOS (XCUITest) platforms.
 * Uses ThreadLocal to ensure parallel test isolation.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // Thread-local driver to support parallel execution
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();

    private static final String BROWSERSTACK_HUB_URL;

    static {
        String username   = ConfigReader.get("browserstack.username");
        String accessKey  = ConfigReader.get("browserstack.accesskey");
        BROWSERSTACK_HUB_URL = String.format("https://%s:%s@hub-cloud.browserstack.com/wd/hub",
                username, accessKey);
    }

    private DriverFactory() {
        // Utility class - prevent instantiation
    }

    // =========================================================================
    // Public API
    // =========================================================================

    /**
     * Initialises the AppiumDriver for the given platform and stores it in ThreadLocal.
     *
     * @param platform "android" or "ios" (case-insensitive)
     * @return initialised AppiumDriver instance
     */
    public static AppiumDriver initDriver(String platform) {
        log.info("Initialising driver for platform: {}", platform);
        AppiumDriver driver;

        try {
            URL remoteUrl = new URL(BROWSERSTACK_HUB_URL);
            driver = switch (platform.toLowerCase()) {
                case "android" -> createAndroidDriver(remoteUrl);
                case "ios"     -> createIOSDriver(remoteUrl);
                default        -> throw new IllegalArgumentException(
                        "Unsupported platform: " + platform + ". Expected 'android' or 'ios'.");
            };

            driverThreadLocal.set(driver);
            log.info("Driver successfully initialised for platform: {} | Session ID: {}",
                    platform, driver.getSessionId());

        } catch (MalformedURLException e) {
            log.error("Invalid BrowserStack Hub URL: {}", BROWSERSTACK_HUB_URL, e);
            throw new RuntimeException("Failed to initialise driver - malformed hub URL", e);
        }

        return driver;
    }

    /**
     * Returns the AppiumDriver bound to the current thread.
     *
     * @return AppiumDriver for current thread
     * @throws IllegalStateException if driver has not been initialised
     */
    public static AppiumDriver getDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Driver not initialised for thread: " + Thread.currentThread().getName() +
                    ". Call DriverFactory.initDriver(platform) first.");
        }
        return driver;
    }

    /**
     * Quits the driver and removes it from ThreadLocal to prevent memory leaks.
     */
    public static void quitDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                log.info("Quitting driver session: {}", driver.getSessionId());
                driver.quit();
            } catch (Exception e) {
                log.warn("Exception while quitting driver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    // =========================================================================
    // Private Factory Methods
    // =========================================================================

    private static AndroidDriver createAndroidDriver(URL remoteUrl) {
        UiAutomator2Options options = new UiAutomator2Options();

        // Core capabilities
        options.setPlatformName("Android");
        options.setDeviceName(ConfigReader.get("android.deviceName"));
        options.setCapability("os_version",       ConfigReader.get("android.os_version"));
        options.setAutomationName(ConfigReader.get("android.automationName"));
        options.setApp(ConfigReader.get("android.app"));

        // BrowserStack specific
        options.setCapability("browserstack.networkLogs", ConfigReader.getBool("network.logs", true));
        options.setCapability("browserstack.deviceLogs",  true);
        options.setCapability("browserstack.video",       ConfigReader.getBool("video.recording", true));
        options.setCapability("browserstack.debug",       true);
        options.setCapability("browserstack.appiumLogs",  true);
        options.setCapability("project",     "SauceDemo Mobile Tests");
        options.setCapability("build",       "Android-Regression-Build");
        options.setCapability("name",        Thread.currentThread().getName());

        // Timeouts
        options.setNewCommandTimeout(Duration.ofSeconds(ConfigReader.getInt("explicit.wait", 30)));
        options.setCapability("appium:noReset", false);
        options.setCapability("appium:fullReset", false);

        log.debug("Android capabilities configured: {}", options.toJson());
        return new AndroidDriver(remoteUrl, options);
    }

    private static IOSDriver createIOSDriver(URL remoteUrl) {
        XCUITestOptions options = new XCUITestOptions();

        // Core capabilities
        options.setPlatformName("iOS");
        options.setDeviceName(ConfigReader.get("ios.deviceName"));
        options.setCapability("os_version",    ConfigReader.get("ios.platformVersion"));
        options.setCapability("platformVersion", ConfigReader.get("ios.platformVersion"));
        options.setAutomationName(ConfigReader.get("ios.automationName"));
        options.setApp(ConfigReader.get("ios.app"));

        // BrowserStack specific
        options.setCapability("browserstack.networkLogs", ConfigReader.getBool("network.logs", true));
        options.setCapability("browserstack.deviceLogs",  true);
        options.setCapability("browserstack.video",       ConfigReader.getBool("video.recording", true));
        options.setCapability("browserstack.debug",       true);
        options.setCapability("browserstack.appiumLogs",  true);
        options.setCapability("project",     "SauceDemo Mobile Tests");
        options.setCapability("build",       "iOS-Regression-Build");
        options.setCapability("name",        Thread.currentThread().getName());

        // Timeouts
        options.setNewCommandTimeout(Duration.ofSeconds(ConfigReader.getInt("explicit.wait", 30)));
        options.setCapability("appium:noReset", false);
        options.setCapability("appium:fullReset", false);

        log.debug("iOS capabilities configured: {}", options.toJson());
        return new IOSDriver(remoteUrl, options);
    }
}
