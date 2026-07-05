package com.company.project.helpers;

import com.company.project.drivers.DriverFactory;
import com.company.project.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * WaitUtils - Comprehensive wait strategy utilities for mobile automation.
 *
 * <p>Provides explicit waits, fluent waits, and custom condition helpers
 * tailored for mobile app testing on BrowserStack.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    private static final int EXPLICIT_WAIT_SEC  = ConfigReader.getInt("explicit.wait", 30);
    private static final int FLUENT_WAIT_SEC    = ConfigReader.getInt("fluent.wait", 20);
    private static final int FLUENT_POLL_MS     = ConfigReader.getInt("fluent.poll.interval", 500);

    private WaitUtils() { /* utility class */ }

    // =========================================================================
    // WebDriverWait (Explicit Wait) Helpers
    // =========================================================================

    /**
     * Waits for the element to be visible on screen.
     *
     * @param locator  By locator
     * @return visible WebElement
     */
    public static WebElement waitForVisibility(By locator) {
        log.debug("Waiting for visibility of: {}", locator);
        return getExplicitWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for the given WebElement to be visible.
     */
    public static WebElement waitForVisibility(WebElement element) {
        log.debug("Waiting for visibility of element");
        return getExplicitWait().until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits for the element to be clickable (visible + enabled).
     *
     * @param locator  By locator
     * @return clickable WebElement
     */
    public static WebElement waitForClickable(By locator) {
        log.debug("Waiting for element to be clickable: {}", locator);
        return getExplicitWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for the given WebElement to be clickable.
     */
    public static WebElement waitForClickable(WebElement element) {
        log.debug("Waiting for element to be clickable");
        return getExplicitWait().until(ExpectedConditions.elementToBeClickable(element));
    }

    /**
     * Waits for the element to be present in DOM (may not be visible).
     */
    public static WebElement waitForPresence(By locator) {
        log.debug("Waiting for presence of: {}", locator);
        return getExplicitWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Waits for all elements to be visible.
     */
    public static List<WebElement> waitForAllVisible(By locator) {
        log.debug("Waiting for all elements to be visible: {}", locator);
        return getExplicitWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /**
     * Waits for element to be invisible / absent.
     */
    public static boolean waitForInvisibility(By locator) {
        log.debug("Waiting for invisibility of: {}", locator);
        return getExplicitWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for element text to contain a specific value.
     */
    public static boolean waitForTextToBe(By locator, String text) {
        log.debug("Waiting for text '{}' in element: {}", text, locator);
        return getExplicitWait().until(ExpectedConditions.textToBe(locator, text));
    }

    /**
     * Waits for element text to match a regex pattern.
     */
    public static boolean waitForTextToMatch(By locator, String pattern) {
        log.debug("Waiting for text matching '{}' in element: {}", pattern, locator);
        return getExplicitWait().until(ExpectedConditions.textMatches(locator,
                java.util.regex.Pattern.compile(pattern)));
    }

    /**
     * Waits for element attribute to equal expected value.
     */
    public static boolean waitForAttributeToBe(WebElement element, String attribute, String value) {
        log.debug("Waiting for attribute '{}' = '{}'", attribute, value);
        return getExplicitWait().until(ExpectedConditions.attributeToBe(element, attribute, value));
    }

    /**
     * Waits for a custom ExpectedCondition.
     */
    public static <V> V waitForCondition(ExpectedCondition<V> condition) {
        log.debug("Waiting for custom condition: {}", condition);
        return getExplicitWait().until(condition);
    }

    // =========================================================================
    // FluentWait Helpers
    // =========================================================================

    /**
     * Fluent wait for element with custom polling. Ignores NoSuchElementException.
     *
     * @param locator          By locator
     * @param timeoutSeconds   max wait time in seconds
     * @param pollMillis       poll interval in milliseconds
     * @return WebElement when found
     */
    public static WebElement fluentWaitForElement(By locator, int timeoutSeconds, int pollMillis) {
        log.debug("Fluent wait for element: {} | timeout={}s | poll={}ms", locator, timeoutSeconds, pollMillis);
        return getFluentWait(timeoutSeconds, pollMillis)
                .until(driver -> driver.findElement(locator));
    }

    /**
     * Fluent wait with defaults from config.properties.
     */
    public static WebElement fluentWaitForElement(By locator) {
        return fluentWaitForElement(locator, FLUENT_WAIT_SEC, FLUENT_POLL_MS);
    }

    /**
     * Generic fluent wait for a custom function.
     *
     * @param condition  function returning non-null/truthy value when condition met
     * @return result of the function
     */
    public static <V> V fluentWaitForCondition(Function<AppiumDriver, V> condition,
                                                int timeoutSeconds, int pollMillis) {
        log.debug("Fluent wait for custom condition | timeout={}s | poll={}ms", timeoutSeconds, pollMillis);
        return getFluentWait(timeoutSeconds, pollMillis).until(condition);
    }

    // =========================================================================
    // Utility Sleeps
    // =========================================================================

    /**
     * Hard pause - use sparingly; prefer explicit waits.
     *
     * @param milliseconds time to wait in milliseconds
     */
    public static void hardWait(long milliseconds) {
        log.warn("Hard wait invoked for {}ms - consider replacing with explicit wait", milliseconds);
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted during hard wait", e);
        }
    }

    // =========================================================================
    // Element Condition Checks (non-blocking)
    // =========================================================================

    /**
     * Checks if element is currently displayed without waiting.
     */
    public static boolean isDisplayed(By locator) {
        try {
            return DriverFactory.getDriver().findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Checks if element is currently displayed without waiting.
     */
    public static boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // =========================================================================
    // Private Factory Methods
    // =========================================================================

    private static WebDriverWait getExplicitWait() {
        return new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(EXPLICIT_WAIT_SEC));
    }

    private static FluentWait<AppiumDriver> getFluentWait(int timeoutSeconds, int pollMillis) {
        return new FluentWait<>(DriverFactory.getDriver())
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }
}
