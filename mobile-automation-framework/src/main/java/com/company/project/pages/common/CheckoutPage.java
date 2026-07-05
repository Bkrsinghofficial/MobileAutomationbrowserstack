package com.company.project.pages.common;

import com.company.project.helpers.Gestures;
import com.company.project.pages.BasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * CheckoutPage - Page Object for the Checkout flow.
 *
 * <p>Covers: Checkout Step 1 (Info) → Step 2 (Overview) → Confirmation.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class CheckoutPage extends BasePage {

    // =========================================================================
    // Locators - Step 1: Customer Information
    // =========================================================================

    @AndroidFindBy(accessibility = "test-First Name")
    @iOSXCUITFindBy(accessibility = "test-First Name")
    private WebElement firstNameField;

    @AndroidFindBy(accessibility = "test-Last Name")
    @iOSXCUITFindBy(accessibility = "test-Last Name")
    private WebElement lastNameField;

    @AndroidFindBy(accessibility = "test-Zip/Postal Code")
    @iOSXCUITFindBy(accessibility = "test-Zip/Postal Code")
    private WebElement zipCodeField;

    @AndroidFindBy(accessibility = "test-CONTINUE")
    @iOSXCUITFindBy(accessibility = "test-CONTINUE")
    private WebElement continueButton;

    @AndroidFindBy(accessibility = "test-CANCEL")
    @iOSXCUITFindBy(accessibility = "test-CANCEL")
    private WebElement cancelButton;

    // =========================================================================
    // Locators - Step 2: Order Overview
    // =========================================================================

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Price Total']/android.widget.TextView[2]")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeOther[@name='test-Price Total']/XCUIElementTypeStaticText[2]")
    private WebElement itemTotal;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Price Total']/android.widget.TextView[3]")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeOther[@name='test-Price Total']/XCUIElementTypeStaticText[3]")
    private WebElement taxAmount;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Price Total']/android.widget.TextView[4]")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeOther[@name='test-Price Total']/XCUIElementTypeStaticText[4]")
    private WebElement totalAmount;

    @AndroidFindBy(accessibility = "test-FINISH")
    @iOSXCUITFindBy(accessibility = "test-FINISH")
    private WebElement finishButton;

    // =========================================================================
    // Locators - Confirmation
    // =========================================================================

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='THANK YOU FOR YOU ORDER']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='THANK YOU FOR YOU ORDER']")
    private WebElement confirmationHeader;

    @AndroidFindBy(accessibility = "test-BACK HOME")
    @iOSXCUITFindBy(accessibility = "test-BACK HOME")
    private WebElement backHomeButton;

    private static final By CHECKOUT_HEADER = By.xpath(
            "//android.widget.TextView[@content-desc='test-CHECKOUT: INFORMATION'] | " +
            "//XCUIElementTypeStaticText[@name='CHECKOUT: INFORMATION']");

    private static final By OVERVIEW_HEADER = By.xpath(
            "//android.widget.TextView[@content-desc='test-CHECKOUT: OVERVIEW'] | " +
            "//XCUIElementTypeStaticText[@name='CHECKOUT: OVERVIEW']");

    private static final By CONFIRMATION_HEADER = By.xpath(
            "//android.widget.TextView[@text='THANK YOU FOR YOU ORDER'] | " +
            "//XCUIElementTypeStaticText[@name='THANK YOU FOR YOU ORDER']");

    // =========================================================================
    // Constructor
    // =========================================================================

    public CheckoutPage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        waitForPageToLoad(CHECKOUT_HEADER);
        log.info("CheckoutPage (Step 1 - Information) loaded successfully");
    }

    // =========================================================================
    // Step 1: Fill Customer Information
    // =========================================================================

    /**
     * Enters shipping information and proceeds to the order overview.
     *
     * @param firstName customer first name
     * @param lastName  customer last name
     * @param zipCode   postal/zip code
     * @return this CheckoutPage now showing Overview (Step 2)
     */
    @Step("Fill checkout info: {firstName} {lastName}, Zip: {zipCode}")
    public CheckoutPage fillShippingInfo(String firstName, String lastName, String zipCode) {
        log.info("Filling checkout information for: {} {}", firstName, lastName);
        sendKeys(firstNameField, firstName);
        sendKeys(lastNameField, lastName);
        sendKeys(zipCodeField, zipCode);
        Gestures.hideKeyboard();
        click(continueButton);
        waitForPageToLoad(OVERVIEW_HEADER);
        log.info("Checkout Step 2 (Overview) loaded");
        return this;
    }

    // =========================================================================
    // Step 2: Order Overview
    // =========================================================================

    /**
     * Returns the item total displayed in the overview.
     */
    public String getItemTotal() {
        return getText(itemTotal);
    }

    /**
     * Returns the tax amount.
     */
    public String getTaxAmount() {
        return getText(taxAmount);
    }

    /**
     * Returns the order total.
     */
    public String getOrderTotal() {
        return getText(totalAmount);
    }

    /**
     * Completes the order by clicking FINISH.
     *
     * @return this CheckoutPage now showing confirmation
     */
    @Step("Complete order (click Finish)")
    public CheckoutPage placeOrder() {
        log.info("Placing order by clicking Finish");
        // Scroll down to make the Finish button visible
        Gestures.swipe(Gestures.Direction.UP, 0.3);
        click(finishButton);
        waitForPageToLoad(CONFIRMATION_HEADER);
        log.info("Order placed successfully - Confirmation page loaded");
        return this;
    }

    // =========================================================================
    // Confirmation
    // =========================================================================

    /**
     * Returns true if the order confirmation is displayed.
     */
    public boolean isOrderConfirmed() {
        boolean confirmed = isVisible(CONFIRMATION_HEADER);
        log.info("Order confirmed: {}", confirmed);
        return confirmed;
    }

    /**
     * Returns the confirmation header text.
     */
    public String getConfirmationText() {
        return getText(confirmationHeader);
    }

    /**
     * Returns to the home page after confirmation.
     */
    @Step("Navigate back to Home after order")
    public void backToHome() {
        click(backHomeButton);
        log.info("Navigated back to Home page after order");
    }
}
