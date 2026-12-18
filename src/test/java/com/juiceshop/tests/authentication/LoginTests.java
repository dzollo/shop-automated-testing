package com.juiceshop.tests.authentication;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.LoginPage;
import com.juiceshop.testdata.TestUser;
import com.juiceshop.utils.TestApi;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("authentication")
@Feature("Authentication")
@DisplayName("User account and authentication")
class LoginTests extends BaseTest {

  private static final String WRONG_PASSWORD = "totally-wrong-password";
  private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password.";

  private NavbarComponent navbar;

  @BeforeEach
  void setUp() {
    HomePage home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
    navbar = new NavbarComponent(page());
  }

  @Test
  @Story("Login page")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("AUTH-001 · Open login page")
  void loginPageOpens() {
    LoginPage login = navbar.openLogin();
    assertThat(login.loginButton()).isVisible();
  }

  @Test
  @Story("Successful login")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("AUTH-002 · Log in with valid credentials")
  void validCredentialsLogIn() {
    TestUser user = TestApi.registerUser(page().request());
    new LoginPage(page()).open().login(user.email(), user.password());
    navbar.openAccountMenu();
    assertThat(loggedInMenuItemFor(user.email())).isVisible();
    page().keyboard().press("Escape");
  }

  @Test
  @Story("Invalid credentials")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("AUTH-003 · Reject invalid credentials")
  void invalidCredentialsAreRejected() {
    LoginPage login = navbar.openLogin();
    login.login("user@juice-sh.op", WRONG_PASSWORD);
    assertThat(login.error()).hasText(INVALID_CREDENTIALS_MESSAGE);
  }

  @Test
  @Story("Required field validation")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("AUTH-004 · Validate required login fields")
  void requiredLoginFieldsAreEnforced() {
    LoginPage login = navbar.openLogin();
    assertThat(login.loginButton()).isDisabled();
    login.emailInput().click();
    page().locator("#password").click();
    assertThat(login.matError("Please provide an email address.")).isVisible();
  }

  @Test
  @Story("Logout")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("AUTH-005 · Log out successfully")
  void logoutEndsTheSession() {
    TestUser user = TestApi.registerUser(page().request());
    new LoginPage(page()).open().login(user.email(), user.password());
    navbar.logout();
    navbar.openAccountMenu();
    assertThat(page().locator("#navbarLoginButton")).isVisible();
    page().keyboard().press("Escape");
  }

  @Test
  @Story("Session persistence")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("AUTH-006 · Preserve authenticated state after refresh")
  void sessionSurvivesARefresh() {
    TestUser user = TestApi.registerUser(page().request());
    new LoginPage(page()).open().login(user.email(), user.password());
    page().reload();
    navbar.openAccountMenu();
    // After a refresh, the navbar shows the logged-in menu (Logout) instead of
    // Login.
    assertThat(page().locator("#navbarLogoutButton")).isVisible();
    assertThat(page().locator("#navbarLoginButton")).isHidden();
    page().keyboard().press("Escape");
  }

  private com.microsoft.playwright.Locator loggedInMenuItemFor(String email) {
    return page()
        .locator("button[aria-label='Go to user profile']")
        .filter(new com.microsoft.playwright.Locator.FilterOptions().setHasText(email));
  }
}
