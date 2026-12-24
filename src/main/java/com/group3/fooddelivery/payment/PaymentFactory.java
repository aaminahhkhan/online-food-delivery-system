package com.group3.fooddelivery.payment;

import com.group3.fooddelivery.domain.PaymentMethod;

/** Factory pattern: the services never create a strategy themselves. */
public class PaymentFactory {
    private final PaymentGateway gateway;

    public PaymentFactory(PaymentGateway gateway) { this.gateway = gateway; }

    public PaymentStrategy create(PaymentMethod method) {
        return switch (method) {
            case CASH_ON_DELIVERY -> new CashOnDeliveryPayment();
            case ONLINE -> new OnlinePayment(gateway);
        };
    }
}
