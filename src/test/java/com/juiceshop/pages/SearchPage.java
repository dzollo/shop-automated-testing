package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** The catalog and search result page (/search?q=...). */
public final class SearchPage extends BasePage {

  public SearchPage(Page page) {
    super(page);
  }

  public SearchPage openQuery(String query) {
    open("/#/search?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8));
    return this;
  }

  public List<String> productNames() {
    return page.locator(".products-grid app-product .name").allInnerTexts();
  }

  public Locator productCard(String productName) {
    return page.locator(".products-grid app-product")
        .filter(new Locator.FilterOptions().setHasText(productName));
  }

  /** Matches the product whose name is exactly the given one, e.g. excluding "Pineapple Juice". */
  public Locator exactProduct(String productName) {
    String escaped = productName.replaceAll("([\\\\.\\[\\]{}()*+?^$|])", "\\\\$1");
    return page.locator(".products-grid app-product .name")
        .filter(
            new Locator.FilterOptions()
                .setHasText(java.util.regex.Pattern.compile("^" + escaped + "$")));
  }

  public Locator emptyState() {
    return page.locator(".emptyState");
  }

  public Locator queryHeading() {
    return page.locator("#searchValue");
  }
}
