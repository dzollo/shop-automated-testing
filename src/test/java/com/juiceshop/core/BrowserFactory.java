package com.juiceshop.core;

import com.juiceshop.config.BrowserConfig;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/** Maps BrowserConfig onto Playwright primitives; stateless creation helpers. */
public final class BrowserFactory {

  private BrowserFactory() {}

  public static Playwright playwright() {
    return Playwright.create();
  }

  public static Browser launch(Playwright playwright, BrowserConfig config) {
    BrowserType type =
        switch (config.name()) {
          case "firefox" -> playwright.firefox();
          case "webkit" -> playwright.webkit();
          default -> playwright.chromium();
        };
    return type.launch(new BrowserType.LaunchOptions().setHeadless(config.headless()));
  }

  public static BrowserContext context(Browser browser, BrowserConfig config) {
    return browser.newContext(
        new Browser.NewContextOptions()
            .setViewportSize(config.width(), config.height())
            .setLocale("en-US"));
  }
}
