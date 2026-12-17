package com.juiceshop.extensions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.setDefaultAssertionTimeout;

import com.juiceshop.config.TestConfig;
import com.juiceshop.core.PlaywrightManager;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Gives every test its own browser instance and closes it afterwards. */
public class PlaywrightExtension implements BeforeEachCallback, AfterEachCallback {

  @Override
  public void beforeEach(ExtensionContext context) {
    setDefaultAssertionTimeout(TestConfig.load().timeoutMs());
    PlaywrightManager.start();
  }

  @Override
  public void afterEach(ExtensionContext context) {
    PlaywrightManager manager = PlaywrightManager.current();
    if (manager != null) {
      manager.close();
    }
  }
}
