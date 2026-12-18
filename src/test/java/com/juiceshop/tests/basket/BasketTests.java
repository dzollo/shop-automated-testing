package com.juiceshop.tests.basket;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.components.NotificationComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.BasketPage;
import com.juiceshop.pages.HomePage;
import com.juiceshop.testdata.ProductData;
import com.juiceshop.utils.TestApi;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("basket")
@Feature("Basket")
@DisplayName("Basket")
class BasketTests extends BaseTest {

  private HomePage home;
  private NavbarComponent navbar;
  private NotificationComponent notification;

  @BeforeEach
  void setUp() {
    home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
    navbar = new NavbarComponent(page());
    notification = new NotificationComponent(page());
  }

  private void add(String product) {
    home.addToBasket(product);
  }

  @Test
  @Story("Basket navigation")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-001 · Open basket")
  void basketOpens() {
    BasketPage basket = navbar.openBasket();
    assertThat(basket.heading()).isVisible();
  }

  @Test
  @Story("Adding products")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BSK-002 · Add product to basket")
  void productCanBeAdded() {
    add(ProductData.APPLE_JUICE);
    notification.expectMessage("Placed " + ProductData.APPLE_JUICE + " into basket.");
    navbar.expectBasketCount(1);
  }

  @Test
  @Story("Basket item count")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-003 · Verify basket item count")
  void itemCountCountsEveryUnit() {
    add(ProductData.APPLE_JUICE);
    add(ProductData.BANANA_JUICE);
    navbar.expectBasketCount(2);
  }

  @Test
  @Story("Item quantity")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-004 · Increase product quantity")
  void quantityCanBeIncreased() {
    add(ProductData.APPLE_JUICE);
    BasketPage basket = navbar.openBasket();
    basket.increaseQuantity(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(2);
    assertThat(basket.row(ProductData.APPLE_JUICE)).isVisible();
  }

  @Test
  @Story("Item quantity")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-005 · Decrease product quantity")
  void quantityCanBeDecreased() {
    add(ProductData.APPLE_JUICE);
    BasketPage basket = navbar.openBasket();
    basket.increaseQuantity(ProductData.APPLE_JUICE);
    basket.decreaseQuantity(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(1);
  }

  @Test
  @Story("Removing products")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-006 · Remove product from basket")
  void productCanBeRemoved() {
    add(ProductData.APPLE_JUICE);
    BasketPage basket = navbar.openBasket();
    basket.removeItem(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(0);
    assertEquals(0, basket.row(ProductData.APPLE_JUICE).count());
  }

  @Test
  @Story("Basket total")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BSK-007 · Verify basket total")
  void totalMatchesUnitPricesTimesQuantities() {
    add(ProductData.APPLE_JUICE);
    add(ProductData.APPLE_JUICE);
    add(ProductData.BANANA_JUICE);
    double expected =
        2 * TestApi.productPrice(page().request(), ProductData.APPLE_JUICE)
            + TestApi.productPrice(page().request(), ProductData.BANANA_JUICE);
    BasketPage basket = navbar.openBasket();
    basket.expectTotal(expected);
  }

  @Test
  @Story("Basket persistence")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BSK-008 · Verify basket persistence after refresh")
  void basketSurvivesARefresh() {
    add(ProductData.APPLE_JUICE);
    BasketPage basket = navbar.openBasket();
    page().reload();
    assertThat(basket.row(ProductData.APPLE_JUICE)).isVisible();
  }
}
