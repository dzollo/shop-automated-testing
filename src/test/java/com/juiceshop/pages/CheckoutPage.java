package com.juiceshop.pages;

import com.juiceshop.core.BasePage;
import com.juiceshop.testdata.AddressData;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The checkout steps: address select/create, delivery method, payment, confirmation. */
public final class CheckoutPage extends BasePage {

  public CheckoutPage(Page page) {
    super(page);
  }

  public Locator heading() {
    return page.locator("h1").filter(new Locator.FilterOptions().setHasText("Select an address"));
  }

  public void selectAddress(String fullName) {
    addressRow(fullName).locator("mat-radio-button").click();
    page.locator("button.btn-next").click();
    page.waitForURL("**/delivery-method");
  }

  public void addNewAddress(AddressData address) {
    page.locator("button.btn-new-address").click();
    page.waitForURL("**/address/create");
    field("Name").fill(address.fullName());
    field("Country").fill(address.country());
    field("Mobile Number").fill(address.mobileNumber());
    field("ZIP Code").fill(address.zipCode());
    page.locator("#address").fill(address.streetAddress());
    field("City").fill(address.city());
    field("State").fill(address.state());
    page.locator("#submitButton").click();
    page.waitForURL("**/address/select");
  }

  public Locator addressRow(String fullName) {
    return page.locator("tr[mat-row]").filter(new Locator.FilterOptions().setHasText(fullName));
  }

  public void chooseDelivery(String methodName) {
    page.locator("mat-row")
        .filter(new Locator.FilterOptions().setHasText(methodName))
        .locator("mat-radio-button")
        .click();
    page.locator("button.nextButton").click();
    page.waitForURL("**/payment/**");
  }

  public void selectCard(String lastDigits) {
    page.locator("mat-row")
        .filter(new Locator.FilterOptions().setHasText(lastDigits))
        .locator("mat-radio-button")
        .click();
    page.locator("button.nextButton").click();
    page.waitForURL("**/order-summary");
  }

  public void placeOrder() {
    page.locator("#checkoutButton").click();
    page.waitForURL("**/order-completion/**");
  }

  public String confirmationHeading() {
    return page.locator("h1.confirmation").innerText();
  }

  public Locator orderRows() {
    return page.locator("mat-row, tr.mat-row");
  }

  public Locator orderRow(String productName) {
    return page.locator("mat-row, tr.mat-row")
        .filter(new Locator.FilterOptions().setHasText(productName));
  }

  private Locator field(String label) {
    return page.locator("mat-form-field:has(mat-label:text-is(\"" + label + "\")) input");
  }
}
