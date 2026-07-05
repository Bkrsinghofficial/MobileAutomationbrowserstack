package com.company.project.pages.android;

import com.company.project.pages.BasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * AndroidMenuPage - Android-specific hamburger menu page.
 *
 * <p>Use this page when the menu UI/behavior differs between Android and iOS.
 * For shared behaviour, extend the common pages instead.</p>
 *
 * @author Senior Automation Engineer
 */
public class AndroidMenuPage extends BasePage {

    @AndroidFindBy(accessibility = "test-MENU")
    private WebElement menuButton;

    @AndroidFindBy(accessibility = "test-LOGOUT")
    private WebElement logoutOption;

    @AndroidFindBy(accessibility = "test-RESET APP STATE")
    private WebElement resetAppOption;

    public AndroidMenuPage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    /**
     * Resets the app state (clears cart, resets app to initial state).
     */
    public void resetAppState() {
        click(menuButton);
        click(resetAppOption);
        log.info("App state reset via Android menu");
    }

    /**
     * Checks if the menu is open.
     */
    public boolean isMenuOpen() {
        return isDisplayed(logoutOption);
    }
}
