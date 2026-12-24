package com.group3.fooddelivery.payment;

import com.group3.fooddelivery.domain.*;

public class CashOnDeliveryPayment implements PaymentStrategy {
    public static final int LIMIT = 5000;   // BR-08

    @Override public Payment pay(int amount) {
        if (amount > LIMIT)
            throw new OrderException("Cash on delivery is allowed up to Rs. " + LIMIT);
        return new Payment(amount, PaymentMethod.CASH_ON_DELIVERY, PaymentStatus.PENDING);
    }
    @Override public void refund(Payment payment) {
        // nothing was collected yet, so there is nothing to return
    }
}
