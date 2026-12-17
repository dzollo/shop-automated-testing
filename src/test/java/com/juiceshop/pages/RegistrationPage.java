package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The registration view (/register); used to verify client-side input validation. */
public final class RegistrationPage extends BasePage {

  public RegistrationPage(Page page) {
    super(page);
  }

  public RegistrationPage open() {
    open("/#/register");
    return this;
  }

  public RegistrationPage email(String value) {
    page.locator("#emailControl").fill(value);
    return this;
  }

  public RegistrationPage password(String value) {
    page.locator("#passwordControl").fill(value);
    return this;
  }

  public RegistrationPage repeatPassword(String value) {
    page.locator("#repeatPasswordControl").fill(value);
    return this;
  }

  public Locator registerButton() {
    return page.locator("#registerButton");
  }

  public Locator matError(String message) {
    return page.locator("mat-error").filter(new Locator.FilterOptions().setHasText(message));
  }
}
