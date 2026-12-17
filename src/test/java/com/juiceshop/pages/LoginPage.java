package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;

/** The login view (/login). */
public final class LoginPage extends BasePage {

  public LoginPage(Page page) {
    super(page);
  }

  public LoginPage open() {
    open("/#/login");
    return this;
  }

  public LoginPage login(String email, String password) {
    page.locator("#email").fill(email);
    page.locator("#password").fill(password);
    Response response =
        page.waitForResponse(
            r -> r.url().endsWith("/rest/user/login"), () -> page.locator("#loginButton").click());
    if (response.ok()) {
      page.waitForFunction(
          "() => localStorage.getItem('token') !== null"
              + " && sessionStorage.getItem('bid') !== null");
    }
    return this;
  }

  public Locator loginButton() {
    return page.locator("#loginButton");
  }

  public Locator emailInput() {
    return page.locator("#email");
  }

  public Locator error() {
    return page.locator(".error");
  }

  public Locator matError(String message) {
    return page.locator("mat-error").filter(new Locator.FilterOptions().setHasText(message));
  }
}
