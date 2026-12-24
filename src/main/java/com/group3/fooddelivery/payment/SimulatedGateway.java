package com.group3.fooddelivery.payment;

public class SimulatedGateway implements PaymentGateway {
    @Override public boolean charge(int amount) { return true; }
    @Override public boolean refund(int amount) { return true; }
}
