package com.juiceshop.core;

import com.juiceshop.config.TestConfig;
import com.microsoft.playwright.Page;

/** Shared navigation for page objects. */
public abstract class BasePage {

  protected final Page page;

  protected BasePage(Page page) {
    this.page = page;
  }

  public void open(String path) {
    page.navigate(TestConfig.load().baseUrl() + path);
  }
}
