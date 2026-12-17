package com.juiceshop.core;

import com.juiceshop.extensions.AllureScreenshotExtension;
import com.juiceshop.extensions.PlaywrightExtension;
import com.microsoft.playwright.Page;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/** Base for all UI tests; browser lifecycle and failure reporting live in extensions. */
@Tag("ui")
@Epic("OWASP Juice Shop")
@ExtendWith({PlaywrightExtension.class, AllureScreenshotExtension.class})
public abstract class BaseTest {

  protected Page page() {
    return PlaywrightManager.current().page();
  }
}
