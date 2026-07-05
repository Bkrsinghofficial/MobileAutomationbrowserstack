package com.company.project.pages.ios;

import com.company.project.pages.BasePage;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * IOSMenuPage - iOS-specific hamburger menu page.
 *
 * <p>Use this page when the menu UI/behavior differs between iOS and Android.
 * iOS-specific locators and behaviors are isolated here.</p>
 *
 * @author Senior Automation Engineer
 */
public class IOSMenuPage extends BasePage {

    @iOSXCUITFindBy(accessibility = "test-MENU")
    private WebElement menuButton;

    @iOSXCUITFindBy(accessibility = "test-LOGOUT")
    private WebElement logoutOption;

    @iOSXCUITFindBy(accessibility = "test-RESET APP STATE")
    private WebElement resetAppOption;

    public IOSMenuPage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    /**
     * Resets the app state (iOS).
     */
    public void resetAppState() {
        click(menuButton);
        click(resetAppOption);
        log.info("App state reset via iOS menu");
    }

    /**
     * Checks if the menu is open.
     */
    public boolean isMenuOpen() {
        return isDisplayed(logoutOption);
    }
}
