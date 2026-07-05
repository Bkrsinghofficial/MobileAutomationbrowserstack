package com.company.project.pages;

import com.company.project.helpers.Gestures;
import com.company.project.helpers.WaitUtils;
import com.company.project.pages.common.CartPage;
import com.company.project.pages.common.ProductDetailPage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * HomePage - Page Object for the Sauce Demo Products/Home Screen.
 *
 * <p>Covers product listing, sorting, adding items to cart, and cart navigation.</p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class HomePage extends BasePage {

    // =========================================================================
    // Locators
    // =========================================================================

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-PRODUCTS']")
    @iOSXCUITFindBy(accessibility = "test-PRODUCTS")
    private WebElement productsHeader;

    @AndroidFindBy(xpath = "//android.view.ViewGroup[@content-desc='test-Item']")
    @iOSXCUITFindBy(accessibility = "test-Item")
    private List<WebElement> productItems;

    @AndroidFindBy(accessibility = "test-Cart")
    @iOSXCUITFindBy(accessibility = "test-Cart")
    private WebElement cartIcon;

    @AndroidFindBy(accessibility = "test-MENU")
    @iOSXCUITFindBy(accessibility = "test-MENU")
    private WebElement menuButton;

    @AndroidFindBy(accessibility = "test-Modal Selector Button")
    @iOSXCUITFindBy(accessibility = "test-Modal Selector Button")
    private WebElement sortButton;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Price (low to high)']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='Price (low to high)']")
    private WebElement sortPriceLowToHigh;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Price (high to low)']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='Price (high to low)']")
    private WebElement sortPriceHighToLow;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Name (A to Z)']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='Name (A to Z)']")
    private WebElement sortNameAToZ;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Name (Z to A)']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='Name (Z to A)']")
    private WebElement sortNameZToA;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Item title']")
    @iOSXCUITFindBy(accessibility = "test-Item title")
    private List<WebElement> productTitles;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='test-Price']")
    @iOSXCUITFindBy(accessibility = "test-Price")
    private List<WebElement> productPrices;

    @AndroidFindBy(accessibility = "test-LOGOUT")
    @iOSXCUITFindBy(accessibility = "test-LOGOUT")
    private WebElement logoutButton;

    private static final By PRODUCTS_HEADER = By.xpath(
            "//android.widget.TextView[@content-desc='test-PRODUCTS'] | //XCUIElementTypeStaticText[@name='PRODUCTS']");

    private static final By ADD_TO_CART_BTN = By.xpath(
            "(//android.view.ViewGroup[@content-desc='test-ADD TO CART'])[1] | (//XCUIElementTypeOther[@name='test-ADD TO CART'])[1]");

    // =========================================================================
    // Constructor
    // =========================================================================

    public HomePage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        waitForPageToLoad(PRODUCTS_HEADER);
        log.info("HomePage (Products Screen) loaded successfully");
    }

    // =========================================================================
    // Page Actions
    // =========================================================================

    /**
     * Returns the number of products shown on the home page.
     */
    public int getProductCount() {
        int count = productItems.size();
        log.info("Product count on home page: {}", count);
        return count;
    }

    /**
     * Adds the first product to the cart.
     */
    @Step("Add first product to cart")
    public HomePage addFirstProductToCart() {
        log.info("Adding first product to cart");
        click(ADD_TO_CART_BTN);
        return this;
    }

    /**
     * Adds a product to the cart by product name.
     *
     * @param productName exact product name
     */
    @Step("Add product '{productName}' to cart")
    public HomePage addProductToCart(String productName) {
        log.info("Adding product to cart: {}", productName);
        // Scroll to product if needed
        Gestures.scrollToText(productName);

        // Find the Add to Cart button relative to the product name
        String addBtnXpath = String.format(
                "//android.widget.TextView[@text='%s']/ancestor::android.view.ViewGroup[@content-desc='test-Item']" +
                "//android.view.ViewGroup[@content-desc='test-ADD TO CART'] | " +
                "//XCUIElementTypeStaticText[@name='%s']/ancestor::XCUIElementTypeOther[@name='test-Item']" +
                "//XCUIElementTypeOther[@name='test-ADD TO CART']",
                productName, productName
        );
        click(By.xpath(addBtnXpath));
        log.info("Product '{}' added to cart", productName);
        return this;
    }

    /**
     * Navigates to the Cart screen.
     */
    @Step("Navigate to Cart")
    public CartPage goToCart() {
        log.info("Navigating to cart");
        click(cartIcon);
        return new CartPage();
    }

    /**
     * Opens the sort options modal and sorts by price (low to high).
     */
    @Step("Sort products by Price (Low to High)")
    public HomePage sortByPriceLowToHigh() {
        click(sortButton);
        click(sortPriceLowToHigh);
        log.info("Products sorted by Price: Low to High");
        return this;
    }

    /**
     * Opens the sort options modal and sorts by price (high to low).
     */
    @Step("Sort products by Price (High to Low)")
    public HomePage sortByPriceHighToLow() {
        click(sortButton);
        click(sortPriceHighToLow);
        log.info("Products sorted by Price: High to Low");
        return this;
    }

    /**
     * Opens the sort options modal and sorts alphabetically A→Z.
     */
    @Step("Sort products by Name (A to Z)")
    public HomePage sortByNameAToZ() {
        click(sortButton);
        click(sortNameAToZ);
        log.info("Products sorted by Name: A to Z");
        return this;
    }

    /**
     * Opens the product detail page by clicking the product name.
     *
     * @param productName exact product name
     * @return ProductDetailPage
     */
    @Step("Open product: {productName}")
    public ProductDetailPage openProduct(String productName) {
        log.info("Opening product: {}", productName);
        Gestures.scrollToText(productName);
        click(By.xpath(
                "//android.widget.TextView[@text='" + productName + "'] | " +
                "//XCUIElementTypeStaticText[@name='" + productName + "']"
        ));
        return new ProductDetailPage();
    }

    /**
     * Opens the hamburger menu.
     */
    @Step("Open hamburger menu")
    public HomePage openMenu() {
        click(menuButton);
        log.info("Hamburger menu opened");
        return this;
    }

    /**
     * Logs out via the hamburger menu.
     *
     * @return LoginPage
     */
    @Step("Logout")
    public LoginPage logout() {
        openMenu();
        WaitUtils.waitForClickable(logoutButton);
        click(logoutButton);
        log.info("Logged out successfully");
        return new LoginPage();
    }

    // =========================================================================
    // Validations
    // =========================================================================

    /**
     * Returns true if the Products header is displayed.
     */
    public boolean isHomePageDisplayed() {
        boolean displayed = isDisplayed(productsHeader);
        log.info("Home page displayed: {}", displayed);
        return displayed;
    }

    /**
     * Returns list of all product titles as strings.
     */
    public List<String> getProductTitles() {
        WaitUtils.waitForAllVisible(PRODUCTS_HEADER);
        return productTitles.stream()
                .map(WebElement::getText)
                .toList();
    }

    /**
     * Returns the cart badge count (number on the cart icon).
     */
    public String getCartBadgeCount() {
        try {
            WebElement badge = driver.findElement(By.xpath(
                    "//android.view.ViewGroup[@content-desc='test-Cart']/android.widget.TextView | " +
                    "//XCUIElementTypeOther[@name='test-Cart']//XCUIElementTypeStaticText"
            ));
            return badge.getText();
        } catch (Exception e) {
            return "0";
        }
    }
}
