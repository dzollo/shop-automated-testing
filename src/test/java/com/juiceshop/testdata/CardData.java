package com.juiceshop.testdata;

/** Payment card values; the number has 16 digits and the expiry year lies in 2080-2099. */
public record CardData(String holder, String cardNumber, int expiryMonth, int expiryYear) {}
