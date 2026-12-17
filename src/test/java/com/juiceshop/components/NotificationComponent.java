package com.juiceshop.components;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Toast notifications (Angular Material snack bar). */
public final class NotificationComponent {

  private final Page page;

  public NotificationComponent(Page page) {
    this.page = page;
  }

  public void expectMessage(String fragment) {
    Locator toast =
        page.locator("simple-snack-bar").filter(new Locator.FilterOptions().setHasText(fragment));
    assertThat(toast).isVisible();
  }
}
