package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The product catalog shown at the application root (SearchResultComponent). */
public final class HomePage extends BasePage {

  private static final String CARD_INFO =
      "[aria-label='Click for more information about the product']";

  public HomePage(Page page) {
    super(page);
  }

  public Locator grid() {
    return page.locator(".products-grid");
  }

  public java.util.List<String> productNames() {
    return page.locator(".products-grid app-product .name").allInnerTexts();
  }

  public void addToBasket(String productName) {
    card(productName).locator("button.btn-basket").click();
  }

  public ProductPage openProduct(String productName) {
    card(productName).locator(CARD_INFO).click();
    return new ProductPage(page);
  }

  public void dismissWelcomeBanner() {
    page.locator("button[aria-label='Close Welcome Banner']").click();
  }

  private Locator card(String productName) {
    return page.locator("app-product").filter(new Locator.FilterOptions().setHasText(productName));
  }
}
