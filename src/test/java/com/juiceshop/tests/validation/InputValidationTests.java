package com.juiceshop.tests.validation;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.components.SearchComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.RegistrationPage;
import com.juiceshop.pages.SearchPage;
import com.juiceshop.testdata.ProductData;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Improper Input Validation checks from the OWASP Juice Shop vulnerability classification. */
@Tag("validation")
@Feature("Input Validation")
@DisplayName("Security · Improper Input Validation")
class InputValidationTests extends BaseTest {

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
  @Story("Registration Form Validation")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("VAL-001 · Reject malformed input in application forms")
  void registrationFormRejectsMalformedInput() {
    RegistrationPage registration = new RegistrationPage(page()).open();

    registration.email("not-an-email");
    page().locator("#passwordControl").click();
    assertThat(registration.matError("Email address is not valid.")).isVisible();
    assertThat(registration.registerButton()).isDisabled();

    String email = "qa-" + UUID.randomUUID().toString().substring(0, 8) + "@juice-sh.op";
    registration.email(email).password("abcde").repeatPassword("abcdefgh");
    page().locator("#securityAnswerControl").click();
    assertThat(registration.matError("Passwords do not match")).isVisible();
    assertThat(registration.registerButton()).isDisabled();
  }

  @Test
  @Story("Search Input Security")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("VAL-002 · Handle unexpected search input safely")
  void hostileSearchInputCannotExecuteScripts() {
    List<String> dialogs = new ArrayList<>();
    page()
        .onDialog(
            dialog -> {
              dialogs.add(dialog.message());
              dialog.dismiss();
            });

    SearchComponent search = navbar.openSearch();
    search.type("\"><img src=x onerror=alert(1)>").submit();
    assertTrue(dialogs.isEmpty(), "no JavaScript dialog may be triggered by search input");

    // the search bar stays open after submitting, so it can be reused right away
    search.type(ProductData.APPLE_JUICE).submit();
    assertThat(new SearchPage(page()).exactProduct(ProductData.APPLE_JUICE)).isVisible();
  }
}
