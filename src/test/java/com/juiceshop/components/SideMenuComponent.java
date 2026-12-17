package com.juiceshop.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The side navigation drawer. */
public final class SideMenuComponent {

  private final Page page;

  public SideMenuComponent(Page page) {
    this.page = page;
  }

  public Locator self() {
    return page.locator("mat-sidenav");
  }

  public void goTo(String item) {
    page.locator("mat-sidenav a").filter(new Locator.FilterOptions().setHasText(item)).click();
  }

  public void close() {
    page.locator(".mat-drawer-backdrop").click();
  }
}
