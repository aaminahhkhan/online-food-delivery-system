package com.group3.fooddelivery.payment;

/** External system. A simulated version is used in this project. */
public interface PaymentGateway {
    boolean charge(int amount);
    boolean refund(int amount);
}
