package com.juiceshop.tests.checkout;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.juiceshop.components.CookieConsentComponent;
import com.juiceshop.components.NavbarComponent;
import com.juiceshop.core.BaseTest;
import com.juiceshop.pages.BasketPage;
import com.juiceshop.pages.CheckoutPage;
import com.juiceshop.pages.HomePage;
import com.juiceshop.pages.LoginPage;
import com.juiceshop.testdata.AddressData;
import com.juiceshop.testdata.CardData;
import com.juiceshop.testdata.ProductData;
import com.juiceshop.testdata.TestUser;
import com.juiceshop.utils.TestApi;
import com.juiceshop.utils.TestDataFactory;
import com.microsoft.playwright.APIRequestContext;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("checkout")
@Feature("Checkout")
@DisplayName("Checkout")
class CheckoutTests extends BaseTest {

  private static final String DELIVERY_METHOD = "Standard Delivery";
  private static final String THANK_YOU = "Thank you for your purchase!";

  private HomePage home;
  private NavbarComponent navbar;

  /** A user session with address and payment card already prepared through the API. */
  private record Session(TestUser user, AddressData address, CardData card) {}

  @BeforeEach
  void setUp() {
    home = new HomePage(page());
    home.open("/");
    home.dismissWelcomeBanner();
    new CookieConsentComponent(page()).dismiss();
    navbar = new NavbarComponent(page());
  }

  @Test
  @Story("Checkout initiation")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("CHK-001 · Start checkout with populated basket")
  void checkoutStartsFromTheBasket() {
    prepareSession();
    home.addToBasket(ProductData.APPLE_JUICE);

    CheckoutPage checkout = navbar.openBasket().checkout();

    assertThat(page()).hasURL(Pattern.compile(".*/#/address/select$"));
    assertThat(checkout.heading()).isVisible();
  }

  @Test
  @Story("Checkout initiation")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("CHK-002 · Prevent checkout with empty basket")
  void emptyBasketCannotBeCheckedOut() {
    BasketPage basket = navbar.openBasket();
    assertThat(basket.checkoutButton()).isDisabled();
  }

  @Test
  @Story("Delivery address")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("CHK-003 · Select delivery address")
  void deliveryAddressCanBeSelected() {
    Session session = prepareSession();
    home.addToBasket(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(1);
    CheckoutPage checkout = navbar.openBasket().checkout();
    checkout.selectAddress(session.address().fullName());
    assertTrue(page().url().endsWith("#/delivery-method"));
  }

  @Test
  @Story("Delivery method")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("CHK-004 · Select delivery method")
  void deliveryMethodCanBeSelected() {
    Session session = prepareSession();
    home.addToBasket(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(1);
    CheckoutPage checkout = navbar.openBasket().checkout();
    checkout.selectAddress(session.address().fullName());
    checkout.chooseDelivery(DELIVERY_METHOD);
    assertTrue(page().url().contains("/payment"));
  }

  @Test
  @Story("Purchase completion")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("CHK-005 · Complete purchase")
  void purchaseCanBeCompleted() {
    CheckoutPage checkout = completePurchase();
    assertEquals(THANK_YOU, checkout.confirmationHeading());
  }

  @Test
  @Story("Order confirmation")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("CHK-006 · Verify order confirmation")
  void confirmationListsThePurchasedProductsAndEmptiesTheBasket() {
    CheckoutPage checkout = completePurchase();
    assertEquals(THANK_YOU, checkout.confirmationHeading());
    assertThat(checkout.orderRow(ProductData.APPLE_JUICE)).isVisible();

    navbar.openBasket();
    BasketPage basket = new BasketPage(page());
    navbar.expectBasketCount(0);
    assertEquals(0, basket.row(ProductData.APPLE_JUICE).count());
  }

  private CheckoutPage completePurchase() {
    Session session = prepareSession();
    home.addToBasket(ProductData.APPLE_JUICE);
    navbar.expectBasketCount(1);
    CheckoutPage checkout = navbar.openBasket().checkout();
    checkout.selectAddress(session.address().fullName());
    checkout.chooseDelivery(DELIVERY_METHOD);
    checkout.selectCard(session.card().cardNumber().substring(12));
    checkout.placeOrder();
    return checkout;
  }

  private Session prepareSession() {
    APIRequestContext api = page().request();
    TestUser user = TestApi.registerUser(api);
    String token = TestApi.loginToken(api, user);
    AddressData address = TestDataFactory.randomAddress();
    CardData card = TestDataFactory.randomCard();
    TestApi.createAddress(api, token, address);
    TestApi.createCard(api, token, card);
    new LoginPage(page()).open().login(user.email(), user.password());
    return new Session(user, address, card);
  }
}
