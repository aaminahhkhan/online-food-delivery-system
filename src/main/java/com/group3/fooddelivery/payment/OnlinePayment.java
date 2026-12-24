package com.group3.fooddelivery.payment;

import com.group3.fooddelivery.domain.*;

public class OnlinePayment implements PaymentStrategy {
    private final PaymentGateway gateway;

    public OnlinePayment(PaymentGateway gateway) { this.gateway = gateway; }

    @Override public Payment pay(int amount) {
        if (!gateway.charge(amount)) throw new OrderException("Payment failed");   // NFR-04
        return new Payment(amount, PaymentMethod.ONLINE, PaymentStatus.PAID);
    }
    @Override public void refund(Payment payment) {                                // BR-06
        payment.setStatus(gateway.refund(payment.getAmount())
                ? PaymentStatus.REFUNDED : PaymentStatus.REFUND_PENDING);
    }
}
