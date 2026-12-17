package com.juiceshop.utils;

/** Parses displayed money values like "6.97¤" or "$6.97" into doubles. */
public final class Money {

  private Money() {}

  public static double parse(String display) {
    return Double.parseDouble(display.replaceAll("[^0-9.]", ""));
  }
}
