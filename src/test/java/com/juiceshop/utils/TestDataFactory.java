package com.juiceshop.utils;

import com.juiceshop.testdata.AddressData;
import com.juiceshop.testdata.CardData;
import java.util.UUID;

/** Generates random-but-valid values for forms and API payloads. */
public final class TestDataFactory {

  private TestDataFactory() {}

  public static AddressData randomAddress() {
    String id = UUID.randomUUID().toString().substring(0, 6);
    return new AddressData(
        "Norway",
        "QA Bot " + id,
        "47123456",
        "0150",
        "Karl Johans gate " + (1 + (int) (Math.random() * 100)),
        "Oslo",
        "Oslo");
  }

  public static CardData randomCard() {
    return new CardData(
        "QA Bot " + UUID.randomUUID().toString().substring(0, 6), "4111111111111111", 12, 2085);
  }

  public static String randomText() {
    return "answer-" + UUID.randomUUID().toString().substring(0, 8);
  }
}
