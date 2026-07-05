package com.company.project.pages.common;

import com.company.project.pages.BasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * ProductDetailPage - Page Object for the Product Detail Screen.
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class ProductDetailPage extends BasePage {

    @AndroidFindBy(accessibility = "test-Description")
    @iOSXCUITFindBy(accessibility = "test-Description")
    private WebElement productDescription;

    @AndroidFindBy(accessibility = "test-Price")
    @iOSXCUITFindBy(accessibility = "test-Price")
    private WebElement productPrice;

    @AndroidFindBy(accessibility = "test-ADD TO CART")
    @iOSXCUITFindBy(accessibility = "test-ADD TO CART")
    private WebElement addToCartButton;

    @AndroidFindBy(accessibility = "test-BACK TO PRODUCTS")
    @iOSXCUITFindBy(accessibility = "test-BACK TO PRODUCTS")
    private WebElement backButton;

    private static final By DESCRIPTION_LOCATOR = By.xpath(
            "//android.view.ViewGroup[@content-desc='test-Description'] | //XCUIElementTypeOther[@name='test-Description']");

    public ProductDetailPage() {
        super();
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        waitForPageToLoad(DESCRIPTION_LOCATOR);
        log.info("ProductDetailPage loaded");
    }

    @Step("Add product to cart from Detail page")
    public ProductDetailPage addToCart() {
        click(addToCartButton);
        log.info("Product added to cart from detail page");
        return this;
    }

    @Step("Go back to Products list")
    public void goBackToProducts() {
        click(backButton);
        log.info("Navigated back to Products list");
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public String getProductPrice() {
        return getText(productPrice);
    }
}
