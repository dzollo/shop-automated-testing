package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.juiceshop.utils.Money;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The product details modal opened from a catalog card. */
public final class ProductPage extends BasePage {

  public ProductPage(Page page) {
    super(page);
  }

  public Locator dialog() {
    return page.locator("mat-dialog-container");
  }

  public String productName() {
    return dialog().locator("h1").innerText();
  }

  public String description() {
    return dialog().locator("h1 + div").innerText();
  }

  public double price() {
    return Money.parse(dialog().locator(".item-price").innerText());
  }

  public void close() {
    page.keyboard().press("Escape");
  }
}
