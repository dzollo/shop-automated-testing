package com.juiceshop.tests.compliance;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Lightweight compliance observations for the Russian Federation edition. These are automated
 * observations, not legal certification, and are excluded from the business quality score.
 */
@Tag("ru-compliance")
@Feature("Regulatory Compliance")
@Story("Russian Federation edition")
@DisplayName("RU compliance · Russian Federation edition")
class RussianFederationComplianceTests extends BaseTest {

  private HomePage home;
  private NavbarComponent navbar;

  @BeforeEach
  void setUp() {
    home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    navbar = new NavbarComponent(page());
  }

  @Test
  @Severity(SeverityLevel.TRIVIAL)
  @DisplayName("RU-001 · Verify availability of Russian language")
  void russianLanguageIsAvailable() {
    navbar.openLanguageMenu();
    assertThat(page().getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("усский")))
        .isVisible();
  }

  @Test
  @Severity(SeverityLevel.TRIVIAL)
  @DisplayName("RU-002 · Verify personal data processing policy availability")
  void privacyPolicyIsAccessibleToUsers() {
    home.open("/#/privacy-security/privacy-policy");
    assertThat(page().locator(".privacy-policy h1")).hasText("Privacy Policy");
    assertThat(page().getByText("Tracking & Cookies Data")).isVisible();
  }

  @Test
  @Severity(SeverityLevel.TRIVIAL)
  @DisplayName("RU-003 · Verify cookie consent can be dismissed without accepting")
  void cookieConsentCanBeDismissedWithoutAccepting() {
    home.open("/");
    CookieConsentComponent consent = new CookieConsentComponent(page());
    assertThat(consent.dismissButton()).isVisible();
    assertThat(consent.declineLink()).isVisible();
    consent.dismiss();
    assertThat(consent.banner()).isHidden();
  }
}
