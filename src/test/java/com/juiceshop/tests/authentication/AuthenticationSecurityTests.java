package com.juiceshop.tests.authentication;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.LoginPage;
import com.juiceshop.testdata.TestUser;
import com.juiceshop.utils.TestApi;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Broken Authentication checks from the OWASP Juice Shop vulnerability classification. */
@Tag("security")
@DisplayName("Security · Broken Authentication")
class AuthenticationSecurityTests extends BaseTest {

  private static final String WRONG_PASSWORD = "totally-wrong-password";
  private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password.";
  private static final String UNAUTHORIZED_ACCESS_MESSAGE = "Please login to view this page.";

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
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("AUTH-007 · Prevent unauthenticated access to protected pages")
  void protectedRoutesRejectAnonymousVisitors() {
    HomePage home = new HomePage(page());
    home.open("/#/address/select");
    assertThat(page().getByText("403")).isVisible();
    assertThat(page().getByText(UNAUTHORIZED_ACCESS_MESSAGE)).isVisible();
    assertThat(home.grid()).isHidden();
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("AUTH-008 · Reject invalid login credentials")
  void loginRejectsInvalidCredentialsWithoutUserEnumeration() {
    TestUser user = TestApi.registerUser(page().request());
    LoginPage login = navbar.openLogin();

    login.login(user.email(), WRONG_PASSWORD);
    String wrongPasswordError = login.error().innerText();

    login.login("ghost@juice-sh.op", WRONG_PASSWORD);
    String unknownEmailError = login.error().innerText();

    assertEquals(INVALID_CREDENTIALS_MESSAGE, wrongPasswordError);
    assertEquals(
        wrongPasswordError,
        unknownEmailError,
        "the error must not reveal whether the email exists");
  }
}
