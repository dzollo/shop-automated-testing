package com.juiceshop.tests.navigation;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.components.SideMenuComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.BasketPage;
import com.juiceshop.pages.HomePage;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("navigation")
@Feature("Navigation")
@DisplayName("Navigation")
class NavigationTests extends BaseTest {

  private HomePage home;

  @BeforeEach
  void setUp() {
    home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
  }

  @Test
  @Story("Catalog navigation")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("NAV-001 · Navigate to home page")
  void homePageDisplaysTheCatalog() {
    assertThat(home.grid()).isVisible();
    assertTrue(home.productNames().size() >= 10, "catalog should list at least 10 products");
    assertTrue(
        home.productNames().stream().allMatch(name -> !name.isBlank()),
        "every product must have a name");
  }

  @Test
  @Story("Side menu")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("NAV-002 · Open and close side navigation")
  void sideNavigationOpensAndCloses() {
    SideMenuComponent menu = new NavbarComponent(page()).openSideMenu();
    assertThat(menu.self()).isVisible();
    menu.close();
    assertThat(menu.self()).isHidden();
  }

  @Test
  @Story("Side menu")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("NAV-003 · Navigate to pages through side navigation")
  void sideNavigationReachesTheAboutPage() {
    SideMenuComponent menu = new NavbarComponent(page()).openSideMenu();
    menu.goTo("About Us");
    page().waitForURL("**/about");
    assertTrue(page().url().endsWith("/about"), "expected /about but was " + page().url());
  }

  @Test
  @Story("Browser history")
  @Severity(SeverityLevel.MINOR)
  @DisplayName("NAV-004 · Verify browser back/forward navigation")
  void browserHistoryMovesBetweenRoutes() {
    new NavbarComponent(page()).openBasket();
    page().waitForURL("**/basket");
    page().goBack();
    page().waitForURL(url -> !url.endsWith("#/basket"));
    page().goForward();
    page().waitForURL("**/basket");
    assertTrue(page().url().endsWith("#/basket"));
  }

  @Test
  @Story("Route persistence")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("NAV-005 · Verify navigation on page refresh")
  void refreshKeepsTheCurrentRoute() {
    BasketPage basket = new BasketPage(page()).open();
    page().reload();
    assertTrue(page().url().endsWith("#/basket"));
    assertThat(basket.heading()).isVisible();
  }
}
