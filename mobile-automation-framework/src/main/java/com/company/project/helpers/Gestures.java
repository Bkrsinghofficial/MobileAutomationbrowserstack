package com.company.project.helpers;

import com.company.project.drivers.DriverFactory;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Arrays;

/**
 * Gestures - Reusable mobile gesture utilities.
 *
 * <p>Provides platform-agnostic and platform-specific gesture helpers
 * including swipe, scroll, tap, long press, pinch, zoom, and drag-drop.
 * Uses the W3C Actions API for maximum compatibility.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class Gestures {

    private static final Logger log = LogManager.getLogger(Gestures.class);

    // Swipe direction constants
    public enum Direction { UP, DOWN, LEFT, RIGHT }

    private Gestures() { /* utility class */ }

    // =========================================================================
    // Core Gestures
    // =========================================================================

    /**
     * Swipes across the screen in the specified direction.
     *
     * @param direction  UP | DOWN | LEFT | RIGHT
     * @param percentage percentage of screen to swipe (0.0 - 1.0)
     */
    public static void swipe(Direction direction, double percentage) {
        AppiumDriver driver = DriverFactory.getDriver();
        Dimension size = driver.manage().window().getSize();

        int startX, startY, endX, endY;
        int centerX = size.width / 2;
        int centerY = size.height / 2;

        switch (direction) {
            case UP -> {
                startX = centerX; startY = (int) (size.height * 0.8);
                endX   = centerX; endY   = (int) (size.height * (0.8 - percentage));
            }
            case DOWN -> {
                startX = centerX; startY = (int) (size.height * 0.2);
                endX   = centerX; endY   = (int) (size.height * (0.2 + percentage));
            }
            case LEFT -> {
                startX = (int) (size.width * 0.9); startY = centerY;
                endX   = (int) (size.width * (0.9 - percentage)); endY = centerY;
            }
            case RIGHT -> {
                startX = (int) (size.width * 0.1); startY = centerY;
                endX   = (int) (size.width * (0.1 + percentage)); endY = centerY;
            }
            default -> throw new IllegalArgumentException("Unknown direction: " + direction);
        }

        swipeByCoordinates(startX, startY, endX, endY);
        log.debug("Swipe {} executed. Start: ({},{}) → End: ({},{})", direction, startX, startY, endX, endY);
    }

    /**
     * Swipes by absolute coordinates using W3C PointerInput.
     */
    public static void swipeByCoordinates(int startX, int startY, int endX, int endY) {
        AppiumDriver driver = DriverFactory.getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(200)))
                .addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), endX, endY))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(swipe));
    }

    /**
     * Scrolls until the target element is visible.
     *
     * @param driver        AppiumDriver
     * @param targetText    text to scroll to (Android UiScrollable)
     */
    public static void scrollToText(String targetText) {
        AppiumDriver driver = DriverFactory.getDriver();
        if (driver instanceof AndroidDriver) {
            String uiScrollable = "new UiScrollable(new UiSelector().scrollable(true))" +
                    ".scrollIntoView(new UiSelector().text(\"" + targetText + "\"))";
            driver.findElement(AppiumBy.androidUIAutomator(uiScrollable));
            log.debug("Scrolled to text: '{}'", targetText);
        } else {
            // iOS: use swipe-and-search approach
            scrollIntoViewIOS(targetText);
        }
    }

    /**
     * iOS-specific scroll using mobile:scroll command.
     */
    public static void scrollIntoViewIOS(String predicateString) {
        AppiumDriver driver = DriverFactory.getDriver();
        if (driver instanceof IOSDriver iosDriver) {
            java.util.Map<String, Object> args = java.util.Map.of(
                    "direction", "down",
                    "predicateString", "label == '" + predicateString + "'"
            );
            iosDriver.executeScript("mobile:scroll", args);
            log.debug("iOS scroll to predicate: '{}'", predicateString);
        }
    }

    /**
     * Performs a single tap at the given coordinates.
     */
    public static void tapByCoordinates(int x, int y) {
        AppiumDriver driver = DriverFactory.getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(100)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(tap));
        log.debug("Tapped at coordinates: ({}, {})", x, y);
    }

    /**
     * Performs a long press on a WebElement.
     *
     * @param element    target element
     * @param durationMs duration in milliseconds
     */
    public static void longPress(WebElement element, long durationMs) {
        AppiumDriver driver = DriverFactory.getDriver();
        Point location = element.getLocation();
        Dimension size  = element.getSize();
        int centerX = location.getX() + size.width / 2;
        int centerY = location.getY() + size.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(durationMs)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(longPress));
        log.debug("Long press on element for {}ms", durationMs);
    }

    /**
     * Performs a double-tap on a WebElement.
     */
    public static void doubleTap(WebElement element) {
        AppiumDriver driver = DriverFactory.getDriver();
        Point location = element.getLocation();
        Dimension size  = element.getSize();
        int centerX = location.getX() + size.width / 2;
        int centerY = location.getY() + size.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence doubleTap = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(80)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(150)))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(80)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(doubleTap));
        log.debug("Double tap on element performed");
    }

    /**
     * Pinch-to-zoom (zoom in) on the screen centre.
     *
     * @param percent   zoom level as percentage increase (0.0 - 1.0)
     */
    public static void pinchZoomIn(double percent) {
        AppiumDriver driver = DriverFactory.getDriver();
        Dimension size  = driver.manage().window().getSize();
        int centerX     = size.width / 2;
        int centerY     = size.height / 2;
        int offset      = (int) (Math.min(size.width, size.height) * percent / 2);

        PointerInput finger1 = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
        PointerInput finger2 = new PointerInput(PointerInput.Kind.TOUCH, "finger2");

        Sequence seq1 = new Sequence(finger1, 0)
                .addAction(finger1.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY))
                .addAction(finger1.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger1.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), centerX - offset, centerY))
                .addAction(finger1.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        Sequence seq2 = new Sequence(finger2, 0)
                .addAction(finger2.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY))
                .addAction(finger2.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger2.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), centerX + offset, centerY))
                .addAction(finger2.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(seq1, seq2));
        log.debug("Pinch zoom in performed by {}%", (int)(percent * 100));
    }

    /**
     * Drag-and-drop an element to a target position.
     */
    public static void dragAndDrop(WebElement source, WebElement target) {
        AppiumDriver driver = DriverFactory.getDriver();
        Point srcLoc  = source.getLocation();
        Dimension srcSize = source.getSize();
        Point tgtLoc  = target.getLocation();
        Dimension tgtSize = target.getSize();

        int srcX = srcLoc.getX() + srcSize.width / 2;
        int srcY = srcLoc.getY() + srcSize.height / 2;
        int tgtX = tgtLoc.getX() + tgtSize.width / 2;
        int tgtY = tgtLoc.getY() + tgtSize.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), srcX, srcY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(800)))
                .addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), tgtX, tgtY))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(drag));
        log.debug("Drag & Drop performed from ({},{}) to ({},{})", srcX, srcY, tgtX, tgtY);
    }

    /**
     * Hides the soft keyboard (Android & iOS).
     */
    public static void hideKeyboard() {
        AppiumDriver driver = DriverFactory.getDriver();
        try {
            if (driver instanceof AndroidDriver androidDriver) {
                androidDriver.hideKeyboard();
            } else if (driver instanceof IOSDriver iosDriver) {
                iosDriver.hideKeyboard();
            }
            log.debug("Keyboard hidden");
        } catch (Exception e) {
            log.warn("Could not hide keyboard: {}", e.getMessage());
        }
    }
}
