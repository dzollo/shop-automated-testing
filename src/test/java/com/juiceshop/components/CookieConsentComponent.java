package com.juiceshop.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The cookie consent popup rendered by the cookieconsent widget. */
public final class CookieConsentComponent {

  private final Page page;

  public CookieConsentComponent(Page page) {
    this.page = page;
  }

  public Locator banner() {
    return page.locator(".cc-window");
  }

  public Locator dismissButton() {
    return page.locator(".cc-dismiss");
  }

  /** The "But me wait!" link: closing the banner must not require accepting cookies. */
  public Locator declineLink() {
    return page.locator(".cc-link");
  }

  public void dismiss() {
    dismissButton().click();
  }
}
