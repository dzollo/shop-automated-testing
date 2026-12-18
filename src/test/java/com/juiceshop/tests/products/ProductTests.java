package com.juiceshop.tests.products;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.ProductPage;
import com.juiceshop.pages.SearchPage;
import com.juiceshop.testdata.ProductData;
import com.juiceshop.utils.TestApi;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("products")
@Feature("Product Catalog")
@DisplayName("Product catalog")
class ProductTests extends BaseTest {

  private HomePage home;

  @BeforeEach
  void setUp() {
    home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
  }

  @Test
  @Story("Catalog display")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("PRD-001 · Display product catalog")
  void catalogDisplaysProducts() {
    assertThat(home.grid()).isVisible();
    assertTrue(home.productNames().size() >= 10, "catalog should list at least 10 products");
  }

  @Test
  @Story("Product details")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("PRD-002 · Open product details")
  void productDetailsOpen() {
    ProductPage product = home.openProduct(ProductData.APPLE_JUICE);
    assertThat(product.dialog()).isVisible();
    assertEquals(ProductData.APPLE_JUICE, product.productName());
    assertFalse(product.description().isBlank(), "details must contain a description");
  }

  @Test
  @Story("Product pricing")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("PRD-003 · Verify product name and price")
  void productPriceMatchesTheCatalogApi() {
    ProductPage product = home.openProduct(ProductData.APPLE_JUICE);
    assertEquals(ProductData.APPLE_JUICE, product.productName());
    double apiPrice = TestApi.productPrice(page().request(), ProductData.APPLE_JUICE);
    assertEquals(apiPrice, product.price(), 0.001, "UI price must match the catalog API");
  }

  @Test
  @Story("Category filtering")
  @Severity(SeverityLevel.MINOR)
  @Disabled(
      "No category filter control exists in the Juice Shop v20 catalog UI (verified against"
          + " markup); scenario kept pending a UI that provides it.")
  @DisplayName("PRD-004 · Filter products by category")
  void filterByCategory() {}

  @Test
  @Story("Product sorting")
  @Severity(SeverityLevel.MINOR)
  @Disabled(
      "No product sort control exists in the Juice Shop v20 catalog UI (verified against markup);"
          + " scenario kept pending a UI that provides it.")
  @DisplayName("PRD-005 · Sort products")
  void sortProducts() {}

  @Test
  @Story("Empty search results")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("PRD-006 · Handle empty catalog results")
  void emptyCatalogShowsAnEmptyState() {
    SearchPage results = new SearchPage(page()).openQuery("zzz-no-such-product");
    assertThat(results.emptyState()).isVisible();
  }
}
