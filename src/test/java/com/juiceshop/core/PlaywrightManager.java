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
  private boolean closed;

  private PlaywrightManager() {
    Playwright createdPlaywright = BrowserFactory.playwright();
    Browser createdBrowser;

    try {
      createdBrowser = BrowserFactory.launch(createdPlaywright, browserConfig);
    } catch (RuntimeException | Error e) {
      try {
        createdPlaywright.close();
      } catch (RuntimeException cleanupException) {
        e.addSuppressed(cleanupException);
      }
      throw e;
    }

    playwright = createdPlaywright;
    browser = createdBrowser;
  }

  public static void start() {
    if (CURRENT.get() != null) {
      throw new IllegalStateException("Playwright manager is already initialized on this thread.");
    }

    CURRENT.set(new PlaywrightManager());
  }

  /**
   * @return the manager of the current thread, or null outside a Playwright test.
   */
  public static PlaywrightManager current() {
    return CURRENT.get();
  }

  public Page page() {
    if (closed) {
      throw new IllegalStateException("Playwright manager is already closed.");
    }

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
    if (closed) {
      return;
    }

    closed = true;
    RuntimeException failure = null;

    try {
      if (page != null) {
        page.context().close();
      }
    } catch (RuntimeException e) {
      failure = e;
    }

    try {
      browser.close();
    } catch (RuntimeException e) {
      if (failure == null) {
        failure = e;
      } else {
        failure.addSuppressed(e);
      }
    }

    try {
      playwright.close();
    } catch (RuntimeException e) {
      if (failure == null) {
        failure = e;
      } else {
        failure.addSuppressed(e);
      }
    } finally {
      if (CURRENT.get() == this) {
        CURRENT.remove();
      }
    }

    if (failure != null) {
      throw failure;
    }
  }
}
