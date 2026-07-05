package com.company.project.pages.common;

import com.company.project.helpers.Gestures;
import com.company.project.helpers.WaitUtils;
import com.company.project.pages.BasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * CartPage - Page Object for the Sauce Demo Shopping Cart Screen.
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class CartPage extends BasePage {

    // =========================================================================
    // Locators
    // =========================================================================

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-YOUR CART']")
    @iOSXCUITFindBy(accessibility = "test-YOUR CART")
    private WebElement cartHeader;

    @AndroidFindBy(accessibility = "test-Item")
    @iOSXCUITFindBy(accessibility = "test-Item")
    private List<WebElement> cartItems;

    @AndroidFindBy(accessibility = "test-CHECKOUT")
    @iOSXCUITFindBy(accessibility = "test-CHECKOUT")
    private WebElement checkoutButton;

    @AndroidFindBy(accessibility = "test-CONTINUE SHOPPING")
    @iOSXCUITFindBy(accessibility = "test-CONTINUE SHOPPING")
    private WebElement continueShoppingButton;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Item title']")
    @iOSXCUITFindBy(accessibility = "test-Item title")
    private List<WebElement> itemTitles;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Price']")
    @iOSXCUITFindBy(accessibility = "test-Price")
    private List<WebElement> itemPrices;

    @AndroidFindBy(accessibility = "test-REMOVE")
    @iOSXCUITFindBy(accessibility = "test-REMOVE")
    private List<WebElement> removeButtons;

    private static final By CART_HEADER_LOCATOR = By.xpath(
            "//android.widget.TextView[@content-desc='test-YOUR CART'] | //XCUIElementTypeStaticText[@name='YOUR CART']");

    // =========================================================================
    // Constructor
    // =========================================================================

    public CartPage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        waitForPageToLoad(CART_HEADER_LOCATOR);
        log.info("CartPage loaded successfully");
    }

    // =========================================================================
    // Page Actions
    // =========================================================================

    /**
     * Navigates to checkout.
     *
     * @return CheckoutPage
     */
    @Step("Proceed to Checkout")
    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(checkoutButton);
        return new CheckoutPage();
    }

    /**
     * Removes an item from the cart by index (0-based).
     *
     * @param index 0-based index of the item to remove
     * @return this CartPage for chaining
     */
    @Step("Remove cart item at index {index}")
    public CartPage removeItem(int index) {
        log.info("Removing cart item at index: {}", index);
        WaitUtils.waitForAllVisible(CART_HEADER_LOCATOR);
        if (index < removeButtons.size()) {
            click(removeButtons.get(index));
        } else {
            throw new IndexOutOfBoundsException("Cart item index out of range: " + index);
        }
        return this;
    }

    /**
     * Goes back to shopping.
     */
    @Step("Continue Shopping")
    public void continueShopping() {
        log.info("Continuing shopping");
        click(continueShoppingButton);
    }

    // =========================================================================
    // Validations
    // =========================================================================

    /**
     * Returns number of items in the cart.
     */
    public int getCartItemCount() {
        int count = cartItems.size();
        log.info("Cart item count: {}", count);
        return count;
    }

    /**
     * Returns list of item names in the cart.
     */
    public List<String> getCartItemNames() {
        return itemTitles.stream().map(WebElement::getText).toList();
    }

    /**
     * Returns true if the cart is empty.
     */
    public boolean isCartEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Returns true if the cart page is displayed.
     */
    public boolean isCartPageDisplayed() {
        return isDisplayed(cartHeader);
    }
}
