package com.company.project.base;

import com.company.project.drivers.DriverFactory;
import com.company.project.pages.LoginPage;
import com.company.project.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;

/**
 * BaseTest - Abstract setup/teardown base class for all TestNG test classes.
 *
 * <p>Handles:
 * <ul>
 *   <li>Driver initialisation per test method (thread-safe)</li>
 *   <li>Platform resolution from Maven system property or config</li>
 *   <li>Allure screenshot attachment on failure</li>
 *   <li>Clean driver teardown</li>
 * </ul>
 * </p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected AppiumDriver driver;
    protected LoginPage loginPage;

    // Platform resolved at suite level (overrideable per class)
    protected String platform;

    // =========================================================================
    // Suite-Level Configuration
    // =========================================================================

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        log.info("========================================");
        log.info("  MOBILE AUTOMATION SUITE STARTING");
        log.info("========================================");
    }

    @AfterSuite(alwaysRun = true)
    public void globalTeardown() {
        log.info("========================================");
        log.info("  MOBILE AUTOMATION SUITE COMPLETED");
        log.info("========================================");
    }

    // =========================================================================
    // Class-Level Configuration
    // =========================================================================

    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        // Platform precedence: TestNG parameter > JVM system property > config.properties
        platform = System.getProperty("platform", ConfigReader.getOrDefault("platform", "android"));
        log.info("Test class setup for platform: {}", platform);
        Allure.parameter("Platform", platform);
    }

    // =========================================================================
    // Method-Level Setup & Teardown
    // =========================================================================

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("--------------------------------------------------");
        log.info("Starting test: {} | Platform: {}", method.getName(), platform);
        log.info("--------------------------------------------------");

        // Initialise a fresh driver for each test method (parallel-safe)
        driver = DriverFactory.initDriver(platform);

        // Create login page (starting point for all tests)
        loginPage = new LoginPage();

        // Add Allure metadata
        Allure.parameter("Test Method", method.getName());
        Allure.parameter("Thread", Thread.currentThread().getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String status   = switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASSED ✅";
            case ITestResult.FAILURE -> "FAILED ❌";
            case ITestResult.SKIP    -> "SKIPPED ⚠️";
            default                  -> "UNKNOWN";
        };

        log.info("Test: {} | Status: {}", testName, status);

        // Capture screenshot on failure
        if (result.getStatus() == ITestResult.FAILURE) {
            captureScreenshotOnFailure(testName);
            if (result.getThrowable() != null) {
                log.error("Failure cause: {}", result.getThrowable().getMessage());
            }
        }

        // Always quit driver
        DriverFactory.quitDriver();
        log.info("Driver quit for test: {}", testName);
        log.info("--------------------------------------------------");
    }

    // =========================================================================
    // Helper Methods
    // =========================================================================

    /**
     * Captures a screenshot and attaches it to the Allure report.
     *
     * @param testName name to use in the attachment label
     */
    protected void captureScreenshotOnFailure(String testName) {
        try {
            byte[] screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            Allure.addAttachment(
                    "Screenshot - " + testName,
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    ".png"
            );
            log.info("Screenshot captured and attached to Allure report for: {}", testName);
        } catch (Exception e) {
            log.warn("Failed to capture screenshot: {}", e.getMessage());
        }
    }

    /**
     * Returns the current platform string.
     */
    protected String getPlatform() {
        return platform;
    }
}
