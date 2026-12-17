package com.juiceshop.tests.search;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.components.SearchComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.SearchPage;
import com.juiceshop.testdata.ProductData;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("search")
@DisplayName("Search")
class SearchTests extends BaseTest {

  @BeforeEach
  void setUp() {
    HomePage home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
  }

  @Test
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("SRC-001 · Open search field")
  void searchFieldOpens() {
    SearchComponent search = new NavbarComponent(page()).openSearch();
    assertThat(search.input()).isVisible();
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("SRC-002 · Search for an existing product")
  void searchFindsAnExistingProduct() {
    SearchPage results =
        new NavbarComponent(page()).openSearch().type(ProductData.APPLE_JUICE).submit();
    assertThat(results.exactProduct(ProductData.APPLE_JUICE)).isVisible();
  }

  @Test
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("SRC-003 · Search for a nonexistent product")
  void searchHandlesUnknownProducts() {
    SearchPage results =
        new NavbarComponent(page()).openSearch().type("zzz-no-such-product").submit();
    assertThat(results.emptyState()).isVisible();
  }

  @Test
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("SRC-004 · Search using partial product name")
  void partialSearchFindsMatchingProducts() {
    SearchPage results = new NavbarComponent(page()).openSearch().type("Rasp").submit();
    assertThat(results.productCard(ProductData.RASPBERRY_JUICE)).isVisible();
  }

  @Test
  @Severity(SeverityLevel.MINOR)
  @DisplayName("SRC-005 · Close search field")
  void searchFieldCloses() {
    SearchComponent search = new NavbarComponent(page()).openSearch();
    assertThat(search.input()).isVisible();
    search.close();
    assertThat(page().locator(".search-container--visible")).hasCount(0);
  }

  @Test
  @Severity(SeverityLevel.MINOR)
  @DisplayName("SRC-006 · Verify search results after page refresh")
  void searchResultsSurviveARefresh() {
    SearchPage results = new NavbarComponent(page()).openSearch().type("apple").submit();
    page().reload();
    assertThat(results.queryHeading()).isVisible();
    assertThat(results.exactProduct(ProductData.APPLE_JUICE)).isVisible();
  }
}
