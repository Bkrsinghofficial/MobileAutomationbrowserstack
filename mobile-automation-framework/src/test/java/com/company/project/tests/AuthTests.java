package com.company.project.tests;

import com.company.project.base.BaseTest;
import com.company.project.pages.HomePage;
import com.company.project.utils.DataProviderUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * AuthTests - TestNG test class covering Login / Authentication scenarios.
 *
 * <p>Test Scenarios:
 * <ul>
 *   <li>TC-AUTH-001: Valid login with standard user</li>
 *   <li>TC-AUTH-002: Invalid login - wrong password</li>
 *   <li>TC-AUTH-003: Invalid login - locked out user</li>
 *   <li>TC-AUTH-004: Invalid login - empty credentials</li>
 *   <li>TC-AUTH-005: Valid login with performance glitch user</li>
 *   <li>TC-AUTH-006: Login with multiple users via DataProvider</li>
 *   <li>TC-AUTH-007: Logout after successful login</li>
 * </ul>
 * </p>
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
@Epic("SauceDemo Mobile App")
@Feature("Authentication")
public class AuthTests extends BaseTest {

    // =========================================================================
    // Test Data
    // =========================================================================

    private static final String STANDARD_USER       = "standard_user";
    private static final String LOCKED_OUT_USER     = "locked_out_user";
    private static final String PERF_GLITCH_USER    = "performance_glitch_user";
    private static final String VALID_PASSWORD      = "secret_sauce";
    private static final String WRONG_PASSWORD      = "wrong_password_123";
    private static final String ERROR_LOCKED        = "Sorry, this user has been locked out.";
    private static final String ERROR_WRONG_CREDS   = "Username and password do not match any user in this service.";
    private static final String ERROR_EMPTY_USER    = "Username is required";
    private static final String ERROR_EMPTY_PASS    = "Password is required";

    // =========================================================================
    // Test Cases
    // =========================================================================

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Verify successful login with standard user credentials")
    @Story("User Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Standard user should be able to log in and land on the Products screen.")
    public void TC_AUTH_001_validLogin_standardUser() {
        log.info("TC-AUTH-001: Valid login - standard user");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);

        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should be displayed after successful login");
        Assert.assertTrue(homePage.getProductCount() > 0,
                "At least one product should be visible on the home page");

        log.info("TC-AUTH-001: PASSED - Standard user logged in. Product count: {}", homePage.getProductCount());
    }

    @Test(priority = 2, groups = {"regression"}, description = "Verify error message with incorrect password")
    @Story("User Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Login with wrong password should show an error message without navigating away.")
    public void TC_AUTH_002_invalidLogin_wrongPassword() {
        log.info("TC-AUTH-002: Invalid login - wrong password");

        loginPage.loginExpectingError(STANDARD_USER, WRONG_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains(ERROR_WRONG_CREDS),
                "Error should mention credentials mismatch");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Should remain on login page after failed login");

        log.info("TC-AUTH-002: PASSED - Correct error shown for wrong password");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Verify locked-out user receives appropriate error")
    @Story("User Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Locked out user should see a specific error message.")
    public void TC_AUTH_003_invalidLogin_lockedOutUser() {
        log.info("TC-AUTH-003: Locked out user login");

        loginPage.loginExpectingError(LOCKED_OUT_USER, VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for locked-out user");
        Assert.assertTrue(loginPage.getErrorMessage().contains(ERROR_LOCKED),
                "Error should mention account is locked: " + loginPage.getErrorMessage());

        log.info("TC-AUTH-003: PASSED - Locked out user error verified");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Verify error when submitting empty username")
    @Story("Input Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Submitting login with no username should display 'Username is required' error.")
    public void TC_AUTH_004_invalidLogin_emptyUsername() {
        log.info("TC-AUTH-004: Empty username validation");

        loginPage.loginExpectingError("", VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should be shown for empty username");
        Assert.assertTrue(loginPage.getErrorMessage().contains(ERROR_EMPTY_USER),
                "Error should mention username is required");

        log.info("TC-AUTH-004: PASSED - Empty username error verified");
    }

    @Test(priority = 5, groups = {"regression"}, description = "Verify error when submitting empty password")
    @Story("Input Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Submitting login with no password should display 'Password is required' error.")
    public void TC_AUTH_005_invalidLogin_emptyPassword() {
        log.info("TC-AUTH-005: Empty password validation");

        loginPage.loginExpectingError(STANDARD_USER, "");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should be shown for empty password");
        Assert.assertTrue(loginPage.getErrorMessage().contains(ERROR_EMPTY_PASS),
                "Error should mention password is required");

        log.info("TC-AUTH-005: PASSED - Empty password error verified");
    }

    @Test(priority = 6, groups = {"regression"}, description = "Verify successful login with performance_glitch_user")
    @Story("User Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Performance glitch user logs in with added delay - verify login still succeeds.")
    public void TC_AUTH_006_validLogin_performanceGlitchUser() {
        log.info("TC-AUTH-006: Performance glitch user login");

        HomePage homePage = loginPage.login(PERF_GLITCH_USER, VALID_PASSWORD);

        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should be displayed even for performance glitch user");

        log.info("TC-AUTH-006: PASSED - Performance glitch user logged in successfully");
    }

    @Test(priority = 7,
          groups = {"regression"},
          description = "Verify logout navigates back to the login page",
          dependsOnMethods = "TC_AUTH_001_validLogin_standardUser")
    @Story("User Logout")
    @Severity(SeverityLevel.CRITICAL)
    @Description("After logging in, user should be able to logout and be redirected to login page.")
    public void TC_AUTH_007_logout_redirectsToLogin() {
        log.info("TC-AUTH-007: Logout test");

        HomePage homePage = loginPage.login(STANDARD_USER, VALID_PASSWORD);
        Assert.assertTrue(homePage.isHomePageDisplayed(), "Should be on home page after login");

        loginPage = homePage.logout();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page should be displayed after logout");

        log.info("TC-AUTH-007: PASSED - Logout redirected to login page");
    }

    @Test(priority = 8,
          groups = {"regression"},
          description = "Data-driven login test using JSON test data",
          dataProvider = "loginDataProvider",
          dataProviderClass = DataProviderUtil.class)
    @Story("User Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates login for multiple users from external JSON data source.")
    public void TC_AUTH_008_dataDrivenLogin(String username, String password, boolean expectSuccess) {
        log.info("TC-AUTH-008: Data-driven login | user={} | expectSuccess={}", username, expectSuccess);

        if (expectSuccess) {
            HomePage homePage = loginPage.login(username, password);
            Assert.assertTrue(homePage.isHomePageDisplayed(),
                    "Home page should be shown for valid user: " + username);
        } else {
            loginPage.loginExpectingError(username, password);
            Assert.assertTrue(loginPage.isErrorDisplayed(),
                    "Error should be shown for invalid user: " + username);
        }

        log.info("TC-AUTH-008: PASSED for user: {}", username);
    }
}
