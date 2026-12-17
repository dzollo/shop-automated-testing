package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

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
    page.locator("#loginButton").click();
    // the session token and basket id land in storage before the app navigates away;
    // for rejected logins the error message appears instead
    page.waitForFunction(
        "() => (localStorage.getItem('token') !== null && sessionStorage.getItem('bid') !== null)"
            + " || document.querySelector('p.error') !== null");
    return this;
  }

  public Locator loginButton() {
    return page.locator("#loginButton");
  }

  public Locator emailInput() {
    return page.locator("#email");
  }

  public Locator error() {
    return page.locator("p.error");
  }

  public Locator matError(String message) {
    return page.locator("mat-error").filter(new Locator.FilterOptions().setHasText(message));
  }
}
