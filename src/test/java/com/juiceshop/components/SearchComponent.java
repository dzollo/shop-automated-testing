package com.juiceshop.components;

import com.juiceshop.pages.SearchPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The inline search bar in the navbar (open, type, submit, close). */
public final class SearchComponent {

  private final Page page;

  public SearchComponent(Page page) {
    this.page = page;
  }

  public Locator input() {
    return page.locator("#searchQuery input");
  }

  public SearchComponent type(String query) {
    input().fill(query);
    return this;
  }

  public SearchPage submit() {
    input().press("Enter");
    return new SearchPage(page);
  }

  public void close() {
    page.locator("button[aria-label='Close search']").click();
  }
}
