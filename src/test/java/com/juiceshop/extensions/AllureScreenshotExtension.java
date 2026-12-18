package com.juiceshop.extensions;

import com.juiceshop.core.PlaywrightManager;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Attaches diagnostic information to Allure whenever a test fails. */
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

    Page page = manager.pageOrNull();

    attachScreenshot(page);
    attachPageSource(page);
  }

  private void attachScreenshot(Page page) {
    try {
      byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));

      Allure.attachment("image.png", new ByteArrayInputStream(screenshot));
    } catch (RuntimeException e) {
      attachDiagnosticError("Screenshot attachment failed", e);
    }
  }

  private void attachPageSource(Page page) {
    try {
      Allure.attachment("Failure page source", "text/html", page.content());
    } catch (RuntimeException e) {
      attachDiagnosticError("Page source attachment failed", e);
    }
  }

  private void attachDiagnosticError(String name, RuntimeException exception) {
    try {
      Allure.attachment(name, exception.toString());
    } catch (RuntimeException ignored) {
      // Diagnostic attachment failures must not hide the original test failure.
    }
  }
}
