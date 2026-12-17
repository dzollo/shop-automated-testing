package com.juiceshop.config;

import java.util.Properties;

/** Browser settings. System properties (-Dbrowser.*) override the defaults. */
public record BrowserConfig(String name, boolean headless, int width, int height) {

  public static BrowserConfig load() {
    Properties props = Props.load();
    return new BrowserConfig(
        props.getProperty("browser.name", "chromium"),
        Boolean.parseBoolean(props.getProperty("browser.headless", "true")),
        Integer.parseInt(props.getProperty("browser.width", "1920")),
        Integer.parseInt(props.getProperty("browser.height", "1080")));
  }
}
