package com.juiceshop.testdata;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;
import java.util.UUID;

/** Credentials of a test user; unique() creates a brand-new identity per call. */
public record TestUser(String email, String password) {

  private static final String RESOURCE = "/testdata/test-users.properties";

  public static TestUser unique() {
    Properties props = new Properties();
    try (InputStream in = TestUser.class.getResourceAsStream(RESOURCE)) {
      if (in != null) {
        props.load(in);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    String id = UUID.randomUUID().toString().substring(0, 8);
    return new TestUser(
        "qa-" + id + "@" + props.getProperty("test.user.emailDomain", "juice-sh.op"),
        props.getProperty("test.user.password", "Str0ngP@ss!42"));
  }
}
