package com.juiceshop.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.juiceshop.core.BasePage;
import com.juiceshop.utils.Money;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The basket view (/basket) with quantity controls and the checkout entry point. */
public final class BasketPage extends BasePage {

  public BasketPage(Page page) {
    super(page);
  }

  public BasketPage open() {
    open("/#/basket");
    return this;
  }

  public Locator heading() {
    return page.locator("h1").filter(new Locator.FilterOptions().setHasText("Your Basket"));
  }

  public Locator row(String productName) {
    return page.locator("mat-row").filter(new Locator.FilterOptions().setHasText(productName));
  }

  public Locator checkoutButton() {
    return page.locator("#checkoutButton");
  }

  public void increaseQuantity(String productName) {
    row(productName).locator("button:has(.fa-plus-square)").click();
  }

  public void decreaseQuantity(String productName) {
    row(productName).locator("button:has(.fa-minus-square)").click();
  }

  public void removeItem(String productName) {
    row(productName).locator("button:has(.fa-trash-alt)").click();
  }

  public double totalPrice() {
    return Money.parse(page.locator("#price").innerText());
  }

  /** Retries until the basket footer shows the expected total. */
  public void expectTotal(double amount) {
    assertThat(page.locator("#price"))
        .hasText("Total Price: " + String.format("%.2f", amount) + "¤");
  }

  public CheckoutPage checkout() {
    checkoutButton().click();
    return new CheckoutPage(page);
  }
}
