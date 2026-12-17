package com.juiceshop.extensions;

import com.juiceshop.core.PlaywrightManager;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Attaches a screenshot and the page source to Allure whenever a test fails. */
public class AllureScreenshotExtension implements AfterEachCallback {

  @Override
  public void afterEach(ExtensionContext context) {
    if (context.getExecutionException().isEmpty()) {
      return;
    }
    PlaywrightManager manager = PlaywrightManager.current();
    if (manager == null || manager.pageOrNull() == null) {
      return;
    }
    try {
      attach(manager.pageOrNull());
    } catch (RuntimeException e) {
      Allure.attachment("Attachment failure", String.valueOf(e.getMessage()));
    }
  }

  private void attach(Page page) {
    Allure.attachment(
        "Failure screenshot",
        "image/png",
        new ByteArrayInputStream(page.screenshot(new Page.ScreenshotOptions().setFullPage(true))),
        AttachmentOptions.withFileExtension("png"));
    Allure.attachment("Page source", "text/html", page.content());
  }
}
