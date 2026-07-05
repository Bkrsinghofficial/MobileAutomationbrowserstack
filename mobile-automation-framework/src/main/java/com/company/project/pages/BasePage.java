package com.company.project.pages;

import com.company.project.drivers.DriverFactory;
import com.company.project.helpers.WaitUtils;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * BasePage - Abstract base class for all Page Objects.
 *
 * <p>Provides common mobile interactions: click, sendKeys, getText,
 * isDisplayed, and screenshot capture. All Page Objects should extend this.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final AppiumDriver driver;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        PageFactory.initElements(driver, this);
    }

    // =========================================================================
    // Core Element Interactions
    // =========================================================================

    /**
     * Clicks on the element identified by the locator.
     * Waits for clickability before clicking.
     */
    @Step("Click on element: {locator}")
    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        try {
            WaitUtils.waitForClickable(locator).click();
        } catch (StaleElementReferenceException e) {
            log.warn("StaleElementReferenceException - retrying click on: {}", locator);
            driver.findElement(locator).click();
        }
    }

    /**
     * Clicks directly on a WebElement.
     */
    @Step("Click on element")
    protected void click(WebElement element) {
        log.debug("Clicking element");
        WaitUtils.waitForClickable(element).click();
    }

    /**
     * Clears existing text and types new text into the element.
     */
    @Step("Type '{text}' in element: {locator}")
    protected void sendKeys(By locator, String text) {
        log.debug("Sending keys '{}' to: {}", text, locator);
        WebElement element = WaitUtils.waitForClickable(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Sends keys to a WebElement.
     */
    @Step("Type '{text}' in element")
    protected void sendKeys(WebElement element, String text) {
        log.debug("Sending keys '{}'", text);
        WaitUtils.waitForClickable(element).clear();
        element.sendKeys(text);
    }

    /**
     * Returns the visible text of an element.
     */
    protected String getText(By locator) {
        String text = WaitUtils.waitForVisibility(locator).getText();
        log.debug("Got text '{}' from: {}", text, locator);
        return text;
    }

    /**
     * Returns the visible text of a WebElement.
     */
    protected String getText(WebElement element) {
        String text = WaitUtils.waitForVisibility(element).getText();
        log.debug("Got text: '{}'", text);
        return text;
    }

    /**
     * Returns the value of a DOM attribute of the element.
     * Uses {@link org.openqa.selenium.WebElement#getDomAttribute(String)} which is
     * the modern replacement for the deprecated {@code getAttribute(String)}.
     */
    protected String getDomAttribute(By locator, String attributeName) {
        return WaitUtils.waitForPresence(locator).getDomAttribute(attributeName);
    }

    /**
     * Checks if the element is displayed on screen.
     */
    protected boolean isDisplayed(By locator) {
        return WaitUtils.isDisplayed(locator);
    }

    /**
     * Checks if a WebElement is displayed.
     */
    protected boolean isDisplayed(WebElement element) {
        return WaitUtils.isDisplayed(element);
    }

    /**
     * Waits for the element to be visible, then checks isDisplayed.
     */
    protected boolean isVisible(By locator) {
        try {
            return WaitUtils.waitForVisibility(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Captures a screenshot and returns as Base64 encoded string.
     */
    public String takeScreenshot() {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to take screenshot: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Captures a screenshot as bytes array (for Allure attachment).
     */
    public byte[] takeScreenshotAsBytes() {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to take screenshot as bytes: {}", e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Waits for a specific page/activity to load by checking a key element.
     *
     * @param locator  a unique locator for the expected screen's signature element
     */
    protected void waitForPageToLoad(By locator) {
        log.debug("Waiting for page to load, checking: {}", locator);
        WaitUtils.waitForVisibility(locator);
    }

    /**
     * Returns the platform type (android / ios).
     */
    protected String getPlatform() {
        return driver.getCapabilities().getCapabilityNames().contains("platformName")
                ? driver.getCapabilities().getCapability("platformName").toString().toLowerCase()
                : "android";
    }
}
