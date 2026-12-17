package com.juiceshop.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Loads application.properties and lets system properties override single keys. */
final class Props {

  private Props() {}

  static Properties load() {
    Properties props = new Properties();
    try (InputStream in = Props.class.getResourceAsStream("/application.properties")) {
      if (in != null) {
        props.load(in);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    System.getProperties()
        .forEach(
            (key, value) -> {
              String name = key.toString();
              if (name.startsWith("app.") || name.startsWith("browser.")) {
                props.put(name, value);
              }
            });
    return props;
  }
}
