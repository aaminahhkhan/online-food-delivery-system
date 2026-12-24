package com.group3.fooddelivery.payment;

import com.group3.fooddelivery.domain.Payment;

/** Strategy pattern: one class per way of paying. */
public interface PaymentStrategy {
    Payment pay(int amount);
    void refund(Payment payment);
}
