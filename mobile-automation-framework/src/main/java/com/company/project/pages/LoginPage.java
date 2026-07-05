package com.company.project.pages;

import com.company.project.helpers.Gestures;
import com.company.project.helpers.WaitUtils;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * LoginPage - Page Object for the Sauce Demo Login Screen.
 *
 * <p>Maps login UI elements for both Android and iOS platforms.
 * Uses @AndroidFindBy and @iOSXCUITFindBy dual-annotation for cross-platform support.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class LoginPage extends BasePage {

    // =========================================================================
    // Locators (cross-platform dual annotations)
    // =========================================================================

    @AndroidFindBy(accessibility = "test-Username")
    @iOSXCUITFindBy(accessibility = "test-Username")
    private WebElement usernameField;

    @AndroidFindBy(accessibility = "test-Password")
    @iOSXCUITFindBy(accessibility = "test-Password")
    private WebElement passwordField;

    @AndroidFindBy(accessibility = "test-LOGIN")
    @iOSXCUITFindBy(accessibility = "test-LOGIN")
    private WebElement loginButton;

    @AndroidFindBy(xpath = "//android.view.ViewGroup[@content-desc='test-Error message']/android.widget.TextView")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeOther[@name='test-Error message']/XCUIElementTypeStaticText")
    private WebElement errorMessage;

    // Locator constants (for BasePage methods where WebElement-annotation isn't available)
    private static final By LOGO_LOCATOR = By.xpath(
            "//android.widget.ScrollView//android.widget.ImageView | //XCUIElementTypeImage");

    // =========================================================================
    // Constructor
    // =========================================================================

    public LoginPage() {
        super();
        // Re-decorate with AppiumFieldDecorator for dual-platform locator support
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        waitForPageToLoad(LOGO_LOCATOR);
        log.info("LoginPage loaded successfully");
    }

    // =========================================================================
    // Page Actions
    // =========================================================================

    /**
     * Enters username into the username field.
     *
     * @param username the login username
     * @return this LoginPage for method chaining
     */
    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        sendKeys(usernameField, username);
        Gestures.hideKeyboard();
        return this;
    }

    /**
     * Enters password into the password field.
     *
     * @param password the login password
     * @return this LoginPage for method chaining
     */
    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        sendKeys(passwordField, password);
        Gestures.hideKeyboard();
        return this;
    }

    /**
     * Clicks the Login button and returns a HomePage instance.
     *
     * @return HomePage on successful navigation
     */
    @Step("Click Login button")
    public HomePage clickLogin() {
        log.info("Clicking login button");
        click(loginButton);
        return new HomePage();
    }

    /**
     * Performs a full login: username + password + submit.
     *
     * @param username login username
     * @param password login password
     * @return HomePage on successful login
     */
    @Step("Login with username: {username}")
    public HomePage login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }

    /**
     * Attempts login and expects an error (invalid credentials).
     *
     * @param username login username
     * @param password login password
     * @return this LoginPage for further assertions
     */
    @Step("Attempt login (expect failure) with username: {username}")
    public LoginPage loginExpectingError(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        click(loginButton);
        WaitUtils.waitForVisibility(errorMessage);
        return this;
    }

    // =========================================================================
    // Page Validations
    // =========================================================================

    /**
     * Checks if the login page is displayed by verifying the login button.
     *
     * @return true if login page is visible
     */
    public boolean isLoginPageDisplayed() {
        boolean displayed = isDisplayed(loginButton);
        log.info("Login page displayed: {}", displayed);
        return displayed;
    }

    /**
     * Returns the error message text shown after a failed login.
     *
     * @return error message string
     */
    public String getErrorMessage() {
        String error = getText(errorMessage);
        log.info("Login error message: '{}'", error);
        return error;
    }

    /**
     * Returns true if the error message element is visible.
     */
    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }
}
