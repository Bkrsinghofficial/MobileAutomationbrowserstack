package com.company.project.listeners;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.*;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * TestListener - TestNG ITestListener for real-time test event handling.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Console/log output for each test lifecycle event</li>
 *   <li>Allure screenshot attachment on failure</li>
 *   <li>BrowserStack session name annotation via JavaScript executor</li>
 *   <li>Suite-level summary at the end</li>
 * </ul>
 * </p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static final DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // =========================================================================
    // ITestListener Implementation
    // =========================================================================

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getFullTestName(result);
        log.info("▶ TEST STARTED  | {} | {}", testName, currentTimestamp());
        Allure.description("Test started at: " + currentTimestamp());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getFullTestName(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        log.info("✅ TEST PASSED   | {} | Duration: {}ms | {}", testName, duration, currentTimestamp());

        // Mark BrowserStack session as passed
        markBrowserStackSession(result, "passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getFullTestName(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        log.error("❌ TEST FAILED   | {} | Duration: {}ms | {}", testName, duration, currentTimestamp());
        log.error("   Cause: {}", result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown");

        // Attach screenshot to Allure
        attachScreenshot(result, "Failure Screenshot");

        // Mark BrowserStack session as failed with reason
        markBrowserStackSession(result, "failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = getFullTestName(result);
        log.warn("⚠️ TEST SKIPPED  | {} | {}", testName, currentTimestamp());
        if (result.getThrowable() != null) {
            log.warn("   Skip reason: {}", result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠️ TEST FAILED WITHIN SUCCESS % | {}", getFullTestName(result));
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("═══════════════════════════════════════════");
        log.info("  SUITE STARTED: {}", context.getName());
        log.info("  Start time: {}", currentTimestamp());
        log.info("═══════════════════════════════════════════");
    }

    @Override
    public void onFinish(ITestContext context) {
        int passed  = context.getPassedTests().size();
        int failed  = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        int total   = passed + failed + skipped;

        log.info("═══════════════════════════════════════════");
        log.info("  SUITE FINISHED: {}", context.getName());
        log.info("  Total:   {}", total);
        log.info("  Passed:  {} ✅", passed);
        log.info("  Failed:  {} ❌", failed);
        log.info("  Skipped: {} ⚠️", skipped);
        log.info("  Pass Rate: {}%", total > 0 ? String.format("%.1f", (passed * 100.0) / total) : "N/A");
        log.info("  End time: {}", currentTimestamp());
        log.info("═══════════════════════════════════════════");
    }

    // =========================================================================
    // ISuiteListener Implementation
    // =========================================================================

    @Override
    public void onStart(ISuite suite) {
        log.info("══════════════════════════════════════════════");
        log.info("  🚀 AUTOMATION SUITE STARTED: {}", suite.getName());
        log.info("══════════════════════════════════════════════");
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("══════════════════════════════════════════════");
        log.info("  🏁 AUTOMATION SUITE COMPLETED: {}", suite.getName());
        log.info("══════════════════════════════════════════════");
    }

    // =========================================================================
    // Private Helpers
    // =========================================================================

    /**
     * Attaches a screenshot to the Allure report.
     */
    private void attachScreenshot(ITestResult result, String label) {
        try {
            // Try to get driver from test class
            Object testInstance = result.getInstance();
            java.lang.reflect.Field driverField = findDriverField(testInstance.getClass());

            if (driverField != null) {
                driverField.setAccessible(true);
                Object driverObj = driverField.get(testInstance);
                if (driverObj instanceof TakesScreenshot screenshotDriver) {
                    byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                    Allure.addAttachment(
                            label + " - " + getFullTestName(result),
                            "image/png",
                            new ByteArrayInputStream(screenshot),
                            ".png"
                    );
                    log.info("Screenshot attached to Allure for: {}", getFullTestName(result));
                }
            }
        } catch (Exception e) {
            log.warn("Could not capture screenshot via listener: {}", e.getMessage());
        }
    }

    /**
     * Reflectively finds the 'driver' field in the test class hierarchy.
     */
    private java.lang.reflect.Field findDriverField(Class<?> clazz) {
        while (clazz != null) {
            try {
                return clazz.getDeclaredField("driver");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Marks the BrowserStack test session with the given status.
     * Uses JavascriptExecutor to push status via the BrowserStack Appium extension.
     */
    private void markBrowserStackSession(ITestResult result, String status) {
        try {
            Object testInstance = result.getInstance();
            java.lang.reflect.Field driverField = findDriverField(testInstance.getClass());
            if (driverField != null) {
                driverField.setAccessible(true);
                Object driverObj = driverField.get(testInstance);
                if (driverObj instanceof org.openqa.selenium.JavascriptExecutor jsDriver) {
                    String reason = status.equals("failed") && result.getThrowable() != null
                            ? result.getThrowable().getMessage()
                            : "";
                    String script = String.format(
                            "browserstack_executor: {\"action\": \"setSessionStatus\", " +
                            "\"arguments\": {\"status\": \"%s\", \"reason\": \"%s\"}}",
                            status, reason != null ? reason.replace("\"", "'").replace("\n", " ") : ""
                    );
                    jsDriver.executeScript(script);
                    log.debug("BrowserStack session marked as: {}", status);
                }
            }
        } catch (Exception e) {
            log.warn("Could not mark BrowserStack session: {}", e.getMessage());
        }
    }

    private String getFullTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName() + "#" + result.getMethod().getMethodName();
    }

    private String currentTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FMT);
    }
}
