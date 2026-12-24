package com.group3.fooddelivery.domain;

/** Thrown when a business rule is broken. */
public class OrderException extends RuntimeException {
    public OrderException(String message) { super(message); }
}
