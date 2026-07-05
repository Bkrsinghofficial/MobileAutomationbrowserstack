package com.company.project.tests;

import com.company.project.base.BaseTest;
import com.company.project.pages.HomePage;
import com.company.project.pages.common.CartPage;
import com.company.project.pages.common.CheckoutPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * CheckoutTests - End-to-end checkout flow test scenarios.
 *
 * <p>Test Scenarios:
 * <ul>
 *   <li>TC-CHK-001: Add product to cart and verify cart count</li>
 *   <li>TC-CHK-002: Remove item from cart</li>
 *   <li>TC-CHK-003: Complete end-to-end checkout</li>
 *   <li>TC-CHK-004: Add multiple products and verify cart</li>
 *   <li>TC-CHK-005: Sort products by price and add cheapest</li>
 *   <li>TC-CHK-006: Verify checkout with empty info (validation)</li>
 * </ul>
 * </p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
@Epic("SauceDemo Mobile App")
@Feature("Shopping & Checkout")
public class CheckoutTests extends BaseTest {

    // =========================================================================
    // Test Data
    // =========================================================================

    private static final String STANDARD_USER  = "standard_user";
    private static final String VALID_PASSWORD = "secret_sauce";
    private static final String FIRST_NAME     = "John";
    private static final String LAST_NAME      = "Doe";
    private static final String ZIP_CODE       = "10001";
    private static final String PRODUCT_1      = "Sauce Labs Backpack";
    private static final String PRODUCT_2      = "Sauce Labs Bike Light";

    // =========================================================================
    // Test Cases
    // =========================================================================

    @Test(priority = 1, groups = {"regression"}, description = "Verify adding a product updates the cart badge count")
    @Story("Add to Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Adding a product should increment the cart badge count to 1.")
    public void TC_CHK_001_addProductToCart_verifiesBadgeCount() {
        log.info("TC-CHK-001: Add product and verify cart badge");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        Assert.assertTrue(homePage.isHomePageDisplayed(), "Home page should be displayed");

        homePage.addFirstProductToCart();
        String badgeCount = homePage.getCartBadgeCount();

        Assert.assertEquals(badgeCount, "1",
                "Cart badge should show 1 after adding one product, but was: " + badgeCount);

        log.info("TC-CHK-001: PASSED - Cart badge count: {}", badgeCount);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Verify navigating to cart shows the added product")
    @Story("Cart Management")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Product added to cart should appear in the cart screen.")
    public void TC_CHK_002_addProductToCart_verifiesCartContents() {
        log.info("TC-CHK-002: Add product and verify cart contents");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        homePage.addProductToCart(PRODUCT_1);

        CartPage cartPage = homePage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");
        Assert.assertTrue(cartPage.getCartItemNames().contains(PRODUCT_1),
                "Cart should contain product: " + PRODUCT_1);

        log.info("TC-CHK-002: PASSED - Cart contains: {}", cartPage.getCartItemNames());
    }

    @Test(priority = 3, groups = {"regression"}, description = "Verify removing an item from the cart")
    @Story("Cart Management")
    @Severity(SeverityLevel.NORMAL)
    @Description("Removing an item from cart should leave the cart empty.")
    public void TC_CHK_003_removeItemFromCart_cartBecomesEmpty() {
        log.info("TC-CHK-003: Remove item from cart");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        homePage.addFirstProductToCart();

        CartPage cartPage = homePage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item before removal");

        cartPage.removeItem(0);
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be empty after removing the only item");

        log.info("TC-CHK-003: PASSED - Cart is empty after removal");
    }

    @Test(priority = 4, groups = {"smoke", "regression"}, description = "Complete end-to-end checkout flow")
    @Story("Checkout Flow")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Full E2E: login → add product → checkout → fill info → finish → confirm order.")
    public void TC_CHK_004_endToEndCheckout_orderConfirmed() {
        log.info("TC-CHK-004: End-to-end checkout flow");

        // Step 1: Login
        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        Assert.assertTrue(homePage.isHomePageDisplayed(), "Should be on home page");

        // Step 2: Add product
        homePage.addProductToCart(PRODUCT_1);
        Assert.assertEquals(homePage.getCartBadgeCount(), "1", "Cart badge should show 1");

        // Step 3: Go to cart
        CartPage cartPage = homePage.goToCart();
        Assert.assertFalse(cartPage.isCartEmpty(), "Cart should not be empty");

        // Step 4: Proceed to checkout
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        // Step 5: Fill shipping info
        checkoutPage.fillShippingInfo(FIRST_NAME, LAST_NAME, ZIP_CODE);

        // Step 6: Verify order total is present
        String orderTotal = checkoutPage.getOrderTotal();
        Assert.assertNotNull(orderTotal, "Order total should be displayed");
        Assert.assertFalse(orderTotal.isBlank(), "Order total should not be blank");
        log.info("Order Total: {}", orderTotal);

        // Step 7: Place order
        checkoutPage.placeOrder();
        Assert.assertTrue(checkoutPage.isOrderConfirmed(), "Order confirmation should be displayed");
        Assert.assertTrue(checkoutPage.getConfirmationText().contains("THANK YOU"),
                "Confirmation text should say THANK YOU");

        log.info("TC-CHK-004: PASSED - Order confirmed. Confirmation: {}", checkoutPage.getConfirmationText());
    }

    @Test(priority = 5, groups = {"regression"}, description = "Add multiple products and verify cart item count")
    @Story("Add to Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Adding two products should show cart count of 2.")
    public void TC_CHK_005_addMultipleProducts_verifyCartCount() {
        log.info("TC-CHK-005: Add multiple products to cart");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        homePage.addProductToCart(PRODUCT_1)
                .addProductToCart(PRODUCT_2);

        String badgeCount = homePage.getCartBadgeCount();
        Assert.assertEquals(badgeCount, "2",
                "Cart badge should show 2 after adding two products, but was: " + badgeCount);

        CartPage cartPage = homePage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Cart should have exactly 2 items");

        log.info("TC-CHK-005: PASSED - Cart has {} items", cartPage.getCartItemCount());
    }

    @Test(priority = 6, groups = {"regression"}, description = "Sort products by price low-to-high and add cheapest product")
    @Story("Product Sorting")
    @Severity(SeverityLevel.NORMAL)
    @Description("Sort products by price ascending, add the first (cheapest) product, verify in cart.")
    public void TC_CHK_006_sortByPriceLowToHigh_addCheapestProduct() {
        log.info("TC-CHK-006: Sort by price and add cheapest product");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        homePage.sortByPriceLowToHigh();

        // Titles are now sorted low-to-high; add the first displayed product
        homePage.addFirstProductToCart();
        Assert.assertEquals(homePage.getCartBadgeCount(), "1",
                "Cart should show 1 after adding cheapest product");

        CartPage cartPage = homePage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");
        Assert.assertFalse(cartPage.getCartItemNames().isEmpty(), "Cart should show the product name");

        log.info("TC-CHK-006: PASSED - Cheapest product added: {}", cartPage.getCartItemNames());
    }

    @Test(priority = 7, groups = {"regression"}, description = "Open product detail page and add to cart from detail view")
    @Story("Product Detail")
    @Severity(SeverityLevel.NORMAL)
    @Description("Open a product's detail page and add it to cart from there.")
    public void TC_CHK_007_addToCartFromProductDetailPage() {
        log.info("TC-CHK-007: Add to cart from product detail page");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);

        // Open product detail
        var detailPage = homePage.openProduct(PRODUCT_1);
        Assert.assertNotNull(detailPage.getProductDescription(), "Product description should be visible");
        Assert.assertNotNull(detailPage.getProductPrice(), "Product price should be visible");
        log.info("Product price from detail: {}", detailPage.getProductPrice());

        // Add from detail page
        detailPage.addToCart();
        detailPage.goBackToProducts();

        // Verify cart badge
        Assert.assertEquals(homePage.getCartBadgeCount(), "1",
                "Cart badge should show 1 after adding from detail page");

        log.info("TC-CHK-007: PASSED - Product added from detail page");
    }
}
