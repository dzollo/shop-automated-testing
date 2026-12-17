package com.juiceshop.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.juiceshop.config.TestConfig;
import com.juiceshop.testdata.AddressData;
import com.juiceshop.testdata.CardData;
import com.juiceshop.testdata.TestUser;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import java.util.Map;

/** Registers users and seeds address/card data through the Juice Shop REST API. */
public final class TestApi {

  private TestApi() {}

  public static TestUser registerUser(APIRequestContext api) {
    TestUser user = TestUser.unique();
    Map<String, Object> body =
        Map.of(
            "email", user.email(),
            "password", user.password(),
            "passwordRepeat", user.password(),
            "securityQuestion", Map.of("id", 1),
            "answer", TestDataFactory.randomText());
    APIResponse response = post(api, "/api/Users", body, null);
    if (!response.ok()) {
      throw new IllegalStateException(
          "Registration failed: " + response.status() + " " + response.text());
    }
    return user;
  }

  public static String loginToken(APIRequestContext api, TestUser user) {
    APIResponse response =
        api.post(
            TestConfig.load().baseUrl() + "/rest/user/login",
            RequestOptions.create()
                .setData(Map.of("email", user.email(), "password", user.password())));
    if (!response.ok()) {
      throw new IllegalStateException("Login failed: " + response.status() + " " + response.text());
    }
    return JsonParser.parseString(response.text())
        .getAsJsonObject()
        .getAsJsonObject("authentication")
        .get("token")
        .getAsString();
  }

  public static void createAddress(APIRequestContext api, String token, AddressData address) {
    Map<String, Object> body =
        Map.of(
            "country", address.country(),
            "fullName", address.fullName(),
            "mobileNum", address.mobileNumber(),
            "zipCode", address.zipCode(),
            "streetAddress", address.streetAddress(),
            "city", address.city(),
            "state", address.state());
    APIResponse response = post(api, "/api/Addresss", body, token);
    if (!response.ok()) {
      throw new IllegalStateException(
          "Address creation failed: " + response.status() + " " + response.text());
    }
  }

  public static void createCard(APIRequestContext api, String token, CardData card) {
    Map<String, Object> body =
        Map.of(
            "name", card.holder(),
            "cardNum", Long.parseLong(card.cardNumber()),
            "expMonth", card.expiryMonth(),
            "expYear", card.expiryYear());
    APIResponse response = post(api, "/api/Cards", body, token);
    if (!response.ok()) {
      throw new IllegalStateException(
          "Card creation failed: " + response.status() + " " + response.text());
    }
  }

  public static double productPrice(APIRequestContext api, String productName) {
    APIResponse response = api.get(TestConfig.load().baseUrl() + "/api/Products");
    com.google.gson.JsonElement root = JsonParser.parseString(response.text());
    JsonArray products =
        root.isJsonArray() ? root.getAsJsonArray() : root.getAsJsonObject().getAsJsonArray("data");
    return products.asList().stream()
        .filter(product -> product.getAsJsonObject().get("name").getAsString().equals(productName))
        .findFirst()
        .map(product -> product.getAsJsonObject().get("price").getAsDouble())
        .orElseThrow(() -> new IllegalStateException("Unknown product: " + productName));
  }

  private static APIResponse post(
      APIRequestContext api, String path, Map<String, Object> body, String token) {
    RequestOptions options = RequestOptions.create().setData(body);
    if (token != null) {
      options.setHeader("Authorization", "Bearer " + token);
    }
    return api.post(TestConfig.load().baseUrl() + path, options);
  }
}
