package com.juiceshop.core;

import com.juiceshop.config.BrowserConfig;
import com.juiceshop.config.TestConfig;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/** One browser per test thread; created and torn down by PlaywrightExtension. */
public final class PlaywrightManager implements AutoCloseable {

  private static final ThreadLocal<PlaywrightManager> CURRENT = new ThreadLocal<>();

  private final BrowserConfig browserConfig = BrowserConfig.load();
  private final Playwright playwright;
  private final Browser browser;
  private Page page;

  private PlaywrightManager() {
    playwright = BrowserFactory.playwright();
    browser = BrowserFactory.launch(playwright, browserConfig);
  }

  public static void start() {
    CURRENT.set(new PlaywrightManager());
  }

  /**
   * @return the manager of the current thread, or null outside a Playwright test.
   */
  public static PlaywrightManager current() {
    return CURRENT.get();
  }

  public Page page() {
    if (page == null) {
      page = BrowserFactory.context(browser, browserConfig).newPage();
      page.setDefaultTimeout(TestConfig.load().timeoutMs());
    }
    return page;
  }

  /**
   * @return the page if one was already opened, without creating a new one.
   */
  public Page pageOrNull() {
    return page;
  }

  @Override
  public void close() {
    if (page != null) {
      page.context().close();
    }
    browser.close();
    playwright.close();
    CURRENT.remove();
  }
}
