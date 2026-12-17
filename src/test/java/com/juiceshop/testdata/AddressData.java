package com.juiceshop.testdata;

/** Delivery address values; matches the field names of the Juice Shop address model. */
public record AddressData(
    String country,
    String fullName,
    String mobileNumber,
    String zipCode,
    String streetAddress,
    String city,
    String state) {}
