package com.juiceshop.tests.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.juiceshop.config.BrowserConfig;
import com.juiceshop.config.TestConfig;
import com.juiceshop.testdata.AddressData;
import com.juiceshop.testdata.CardData;
import com.juiceshop.testdata.TestUser;
import com.juiceshop.utils.Money;
import com.juiceshop.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Fast framework checks that need no running Juice Shop instance. */
@Tag("unit")
@Feature("Test Framework")
@DisplayName("Framework unit checks")
class FrameworkUnitTests {

  @Test
  @Story("Configuration Management")
  @Severity(SeverityLevel.MINOR)
  @DisplayName("Configuration · defaults are loadable")
  void configurationDefaultsAreLoadable() {
    assertNotNull(TestConfig.load().baseUrl());
    assertTrue(TestConfig.load().timeoutMs() > 0);
    assertFalse(BrowserConfig.load().name().isBlank());
    assertTrue(BrowserConfig.load().width() > 0);
  }

  @Test
  @Story("Test Data Generation")
  @Severity(SeverityLevel.MINOR)
  @DisplayName("Test data · generated users are unique and valid")
  void generatedUsersAreUniqueAndValid() {
    TestUser first = TestUser.unique();
    TestUser second = TestUser.unique();
    assertTrue(first.email().matches("qa-[0-9a-f]{8}@.+"));
    assertNotEquals(first.email(), second.email(), "emails must not collide");
    assertTrue(first.password().length() >= 5, "Juice Shop requires 5-40 character passwords");
  }

  @Test
  @Story("Test Data Generation")
  @Severity(SeverityLevel.MINOR)
  @DisplayName("Test data · generated checkout data satisfies Juice Shop validators")
  void generatedCheckoutDataSatisfiesValidators() {
    AddressData address = TestDataFactory.randomAddress();
    assertFalse(address.fullName().isBlank());
    assertTrue(address.mobileNumber().matches("\\d{8}"));

    CardData card = TestDataFactory.randomCard();
    assertTrue(card.cardNumber().matches("\\d{16}"), "card number must have 16 digits");
    assertTrue(card.expiryYear() >= 2080 && card.expiryYear() <= 2099);
  }

  @Test
  @Story("Test Data Generation")
  @Severity(SeverityLevel.MINOR)
  @DisplayName("Money · parses displayed currency strings")
  void moneyParsingHandlesDisplayFormats() {
    assertEquals(6.97, Money.parse("6.97¤"), 1e-9);
    assertEquals(1.99, Money.parse("$1.99"), 1e-9);
  }
}
