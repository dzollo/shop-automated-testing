package com.juiceshop.config;

import java.util.Properties;

/** Application under test settings. System properties (-Dapp.*) override the defaults. */
public record TestConfig(String baseUrl, int timeoutMs) {

  public static TestConfig load() {
    Properties props = Props.load();
    return new TestConfig(
        props.getProperty("app.baseUrl", "http://localhost:3000"),
        Integer.parseInt(props.getProperty("app.timeout", "10000")));
  }
}
