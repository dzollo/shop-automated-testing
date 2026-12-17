package com.juiceshop.components;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.juiceshop.pages.BasketPage;
import com.juiceshop.pages.LoginPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.regex.Pattern;

/** Header controls shared by every view: search, basket, account menu and side navigation. */
public final class NavbarComponent {

  private final Page page;

  public NavbarComponent(Page page) {
    this.page = page;
  }

  public SearchComponent openSearch() {
    page.locator("button[aria-label='Open search']").click();
    return new SearchComponent(page);
  }

  public BasketPage openBasket() {
    page.locator("button[aria-label='Show the shopping cart']").click();
    return new BasketPage(page);
  }

  public SideMenuComponent openSideMenu() {
    page.locator("button[aria-label='Open Sidenav']").click();
    return new SideMenuComponent(page);
  }

  public LoginPage openLogin() {
    openAccountMenu();
    page.locator("#navbarLoginButton").click();
    return new LoginPage(page);
  }

  public void openAccountMenu() {
    page.locator("#navbarAccount").click();
  }

  public void logout() {
    openAccountMenu();
    page.locator("#navbarLogoutButton").click();
  }

  public void openLanguageMenu() {
    page.locator("#navbarLanguageButton").click();
  }

  /** Retries until the cart badge shows exactly the expected item total. */
  public void expectBasketCount(int count) {
    Locator badge = page.locator("button[aria-label='Show the shopping cart'] .fa-layers-counter");
    assertThat(badge).hasText(Pattern.compile("^" + count + "$"));
  }
}
